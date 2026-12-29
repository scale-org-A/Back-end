package com.nsnn.andante.post.service;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import com.nsnn.andante.badge.event.LikeEvent;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.post.dto.CommentLikeResponseDTO;
import com.nsnn.andante.post.dto.PostLikeResponseDTO;
import com.nsnn.andante.post.entity.*;
import com.nsnn.andante.post.exception.PostErrorCode;
import com.nsnn.andante.post.repository.*;
import com.nsnn.andante.post.util.CommentMapper;
import com.nsnn.andante.post.util.PostMapper;
import com.nsnn.andante.user.exception.UserErrorCode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostUserRepository postUserRepository;
    private final UserPostLikeRepository userPostLikeRepository;
    private final UserCommentLikeRepository userCommentLikeRepository;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public PostLikeResponseDTO likePost(Long userId, Long postId) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CustomException(PostErrorCode.POST_NOT_FOUND));
        PostUser user = postUserRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        UserPostLikeId id = new UserPostLikeId(userId, postId);

        UserPostLike userPostLike = userPostLikeRepository.findById(id)
                .orElseGet(() -> postMapper.toUserPostLike(id, post, user));

        System.out.println(userPostLike.toString());

        List<BadgeDetailResponseDTO> acquiredBadges = new ArrayList<>();

        boolean isLikedNow;
        if (Boolean.TRUE.equals(userPostLike.getIsLiked())) {
            userPostLike.setIsLiked(false);
            post.decrementLikes();
            isLikedNow = false;
        } else {
            userPostLike.setIsLiked(true);
            post.incrementLikes();
            isLikedNow = true;
// 좋아요를 누른 사용자의 총 좋아요 수 조회
            int userGivenLikes = userPostLikeRepository.countByUserIdAndIsLikedTrue(userId);

            // 좋아요를 받은 게시글 작성자의 총 받은 좋아요 수 조회
            Long postAuthorId = post.getUser().getId();
            int authorReceivedLikes = postRepository.countTotalLikesByUserId(postAuthorId);

            // 좋아요를 누른 사용자에 대한 이벤트 발행
            LikeEvent giverEvent = new LikeEvent(
                    userId,
                    LikeEvent.GIVE,
                    userGivenLikes
            );
            eventPublisher.publishEvent(giverEvent);
            // 획득한 뱃지가 있다면 추가
            if (!giverEvent.getAcquiredBadges().isEmpty()) {
                acquiredBadges.addAll(giverEvent.getAcquiredBadges());
            }

            // 자신의 게시글이 아닐 경우에만 받는 사람 이벤트 발행
            if (!userId.equals(postAuthorId)) {
                LikeEvent receiverEvent = new LikeEvent(
                        postAuthorId,
                        LikeEvent.RECEIVE,
                        authorReceivedLikes
                );
                eventPublisher.publishEvent(receiverEvent);
            }
        }

        userPostLikeRepository.save(userPostLike);
        postRepository.save(post);

        return PostLikeResponseDTO.builder()
                .postId(postId)
                .isLiked(isLikedNow)
                .likes(post.getLikes())
                .badges(acquiredBadges)
                .build();
    }

    @Transactional
    public CommentLikeResponseDTO likeComment(Long userId, Long commentId) {

        PostUser user = postUserRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CustomException(PostErrorCode.COMMENT_NOT_FOUND));

        UserCommentLikeId id = new UserCommentLikeId(userId, commentId);

        UserCommentLike userCommentLike = userCommentLikeRepository.findById(id)
                .orElseGet(() -> commentMapper.toUserCommentLike(id, comment, user));

        boolean isLikedNow;
        if (Boolean.TRUE.equals(userCommentLike.getIsLiked())) {
            userCommentLike.setIsLiked(false);
            isLikedNow = false;
        } else {
            userCommentLike.setIsLiked(true);
            isLikedNow = true;
        }

        userCommentLikeRepository.save(userCommentLike);
        int totalLikes = userCommentLikeRepository.countByCommentIdAndIsLikedTrue(commentId);

        return new CommentLikeResponseDTO(commentId, isLikedNow, totalLikes);
    }
}
