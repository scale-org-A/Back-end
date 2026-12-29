package com.nsnn.andante.post.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
@Builder
@AllArgsConstructor
public class CommentDTO {

    private Long commentId;
    private Long userId;
    private String nickname;
    private String profileImage;
    private String content;
    private Integer likeCount;
    private boolean isLiked;
    private LocalDateTime createdAt;

}
