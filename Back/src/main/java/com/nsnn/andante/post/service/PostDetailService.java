package com.nsnn.andante.post.service;

import com.nsnn.andante.challenge.dto.MaxSimilarityDTO;
import com.nsnn.andante.challenge.entity.Challenge;
import com.nsnn.andante.challenge.repository.ChallengeRepository;
import com.nsnn.andante.challenge.repository.RecordRepository;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.post.dto.PostDetailResponseDTO;
import com.nsnn.andante.post.entity.Post;
import com.nsnn.andante.post.entity.PostUser;
import com.nsnn.andante.post.exception.PostErrorCode;
import com.nsnn.andante.post.repository.CommentRepository;
import com.nsnn.andante.post.repository.PostRepository;
import com.nsnn.andante.post.repository.PostUserRepository;
import com.nsnn.andante.post.repository.UserPostLikeRepository;
import com.nsnn.andante.post.util.PostMapper;
import com.nsnn.andante.user.exception.UserErrorCode;
import com.nsnn.andante.user.repository.FollowersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PostDetailService {

    private final PostRepository postRepository;
    private final RecordRepository recordRepository;
    private final PostUserRepository postUserRepository;
    private final FollowersRepository followersRepository;
    private final UserPostLikeRepository userPostLikeRepository;
    private final ChallengeRepository challengeRepository;
    private final CommentRepository commentRepository;
    private final PostMapper postMapper;


    public PostDetailResponseDTO getPostDetail(Long postId, Long userId) {

        Post post = postRepository.findPostWithDetails(postId)
                .orElseThrow(() -> new CustomException(PostErrorCode.POST_NOT_FOUND));

        boolean isGuest = (userId == null);

        if (!post.isVisibility() && (isGuest ||!post.getUser().getId().equals(userId))) {
            throw new CustomException(PostErrorCode.POST_FORBIDDEN_ACCESS);
        }

        PostUser currentUser  = null;
        if (!isGuest) {
            currentUser  = postUserRepository.findById(userId)
                    .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));
        }

        boolean isLiked = !isGuest && userPostLikeRepository.existsByUserIdAndPostIdAndIsLikedTrue(userId, postId);
        boolean isFollowing = !isGuest && followersRepository.existsByFollowerIdAndFolloweeIdAndIsActiveTrue(userId, post.getUser().getId());

        Float mySimilarity = null;
        if (!isGuest && post.getRecord() != null && post.getRecord().getChallenge() != null) {
            Integer challengeId = post.getRecord().getChallenge().getId();

            List<Integer> challengeIdList = new ArrayList<>();
            challengeIdList.add(challengeId);

            Set<MaxSimilarityDTO> maxSimSet = recordRepository.findMaxSimilarityByUserId(userId, challengeIdList);
            if (maxSimSet != null && !maxSimSet.isEmpty()) {
                for (MaxSimilarityDTO dto : maxSimSet) {
                    mySimilarity = dto.getMaxSimilarity();
                    break;
                }
            }
        }

        int commentsCount = commentRepository.countByPostId(postId);

        String title = (post.getSong() != null) ? post.getSong().getTitle() : null;
        String composer = (post.getSong() != null) ? post.getSong().getComposer().getName() : null;

        String imageUrl = null;

        if (post.getSong() != null) {
            Integer songId = post.getSong().getId();
            imageUrl = challengeRepository.findFirstBySongId(songId)
                    .map(Challenge::getImgUrl)
                    .orElse(null);
        }

        return postMapper.toPostDetailResponseDTO(post, isLiked, isFollowing, mySimilarity,commentsCount, title, composer, imageUrl, currentUser);
    }

}
