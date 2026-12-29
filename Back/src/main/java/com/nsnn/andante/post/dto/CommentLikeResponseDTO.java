package com.nsnn.andante.post.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CommentLikeResponseDTO {

    private Long commentId;
    private Boolean isLiked;
    private Integer likes;

}
