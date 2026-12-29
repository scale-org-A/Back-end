package com.nsnn.andante.post.service;

import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.post.dto.CommentCreateRequestDTO;
import com.nsnn.andante.post.dto.CommentDTO;
import com.nsnn.andante.post.dto.CommentDetailDTO;
import com.nsnn.andante.post.dto.CommentResponseDTO;
import com.nsnn.andante.post.entity.Comment;
import com.nsnn.andante.post.entity.Post;
import com.nsnn.andante.post.exception.PostErrorCode;
import com.nsnn.andante.post.repository.CommentRepository;
import com.nsnn.andante.post.repository.PostRepository;
import com.nsnn.andante.post.repository.UserCommentLikeRepository;
import com.nsnn.andante.post.util.CommentMapper;
import com.nsnn.andante.post.entity.PostUser;
import com.nsnn.andante.user.exception.UserErrorCode;
import com.nsnn.andante.post.repository.PostUserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final PostUserRepository postUserRepository;
    private final UserCommentLikeRepository userCommentLikeRepository;
    private final CommentMapper commentMapper;


    @Transactional
    public CommentResponseDTO createComment(Long postId, Long userId, CommentCreateRequestDTO requestDTO) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CustomException(PostErrorCode.POST_NOT_FOUND));
        PostUser user = postUserRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        try {
            if (requestDTO.getContent().isEmpty()) {
                throw new CustomException(PostErrorCode.INVALID_COMMENT_DATA);
            }
            Comment comment = commentMapper.toCommentEntity(user, post, requestDTO.getContent());
            Comment savedComment = commentRepository.save(comment);

            return commentMapper.toCommentResponseDTO(savedComment);
        } catch (NullPointerException e) {
            throw new CustomException(PostErrorCode.INVALID_COMMENT_DATA);
        }

    }


    public void deleteComment(Long commentId, Long userId) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CustomException(PostErrorCode.COMMENT_NOT_FOUND));
        if (!comment.getUser().getId().equals(userId)) {
            throw new CustomException(UserErrorCode.USER_UNAUTHORIZED);
        }

        commentRepository.delete(comment);
    }


    public CommentDetailDTO getAllComments(Long postId, Long userId) {

        boolean isGuest = (userId == null);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CustomException(PostErrorCode.POST_NOT_FOUND));

        PostUser currentUser = null;
        if (!isGuest) {
            currentUser = postUserRepository.findById(userId)
                    .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));
        }

        List<Comment> commentList = commentRepository.findByPostId(postId);
        List<CommentDTO> commentDTOList = new ArrayList<>();

        for (Comment comment : commentList) {
            int likeCount = userCommentLikeRepository.countByCommentIdAndIsLikedTrue(comment.getId());
            boolean isLiked = (!isGuest) && userCommentLikeRepository.existsByUserIdAndCommentIdAndIsLikedTrue(userId, comment.getId());

            CommentDTO commentDTO = commentMapper.toCommentDTO(comment, likeCount, isLiked);
            commentDTOList.add(commentDTO);
        }

        return commentMapper.toCommentDetailDTO(post, commentDTOList, currentUser);
    }

}

