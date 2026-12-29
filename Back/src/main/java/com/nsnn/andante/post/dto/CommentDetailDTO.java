package com.nsnn.andante.post.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class CommentDetailDTO {

    private Long postUserid;
    private String postUserProfileImage;
    private String postUserNickname;
    private String postContent;
    private LocalDateTime postCreatedAt;

    private int commentCount;
    private List<CommentDTO> comments;

    private Long currentUserId;
    private String currentUserProfileImage;
    private String currentUserNickname;
}
