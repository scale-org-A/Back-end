package com.nsnn.andante.post.util;

import com.nsnn.andante.post.dto.CommentDTO;
import com.nsnn.andante.post.dto.CommentDetailDTO;
import com.nsnn.andante.post.dto.CommentResponseDTO;
import com.nsnn.andante.post.entity.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class CommentMapper {

    public CommentDTO toCommentDTO(Comment comment, int likeCount, boolean isLiked) {

        return CommentDTO.builder()
                .commentId(comment.getId())
                .userId(comment.getUser().getId())
                .nickname(comment.getUser().getNickname())
                .profileImage(comment.getUser().getImgUrl())
                .content(comment.getContent())
                .likeCount(likeCount)
                .isLiked(isLiked)
                .createdAt(comment.getCreatedAt())
                .build();

    }

    public Comment toCommentEntity(PostUser user, Post post, String content) {

        return Comment.builder()
                .user(user)
                .post(post)
                .content(content)
                .createdAt(LocalDateTime.now())
                .build();

    }

    public CommentDetailDTO toCommentDetailDTO(Post post, List<CommentDTO> comments, PostUser currentUser) {

        return CommentDetailDTO.builder()
                .postUserid(post.getUser().getId())
                .postUserProfileImage(post.getUser().getImgUrl())
                .postUserNickname(post.getUser().getNickname())
                .postContent(post.getContent())
                .postCreatedAt(post.getCreatedAt())
                .commentCount(comments.size())
                .comments(comments)
                .currentUserId(currentUser != null ? currentUser.getId() : null)
                .currentUserProfileImage(currentUser != null ? currentUser.getImgUrl() : null)
                .currentUserNickname(currentUser != null ? currentUser.getNickname() : null)
                .build();

    }

    public CommentResponseDTO toCommentResponseDTO(Comment comment) {

        return CommentResponseDTO.builder()
                .commentId(comment.getId())
                .userId(comment.getUser().getId())
                .nickname(comment.getUser().getNickname())
                .profileImage(comment.getUser().getImgUrl())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();

    }

    public UserCommentLike toUserCommentLike(UserCommentLikeId id, Comment comment, PostUser user) {
        UserCommentLike userCommentLike = new UserCommentLike();
        userCommentLike.setId(id);
        userCommentLike.setComment(comment);
        userCommentLike.setUser(user);
        return userCommentLike;
    }
}
