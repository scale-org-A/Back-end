package com.nsnn.andante.post.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class PostResponseDTO {
    private Long postId;
    private Integer likes;
    private Long commentsCount;
    private String posterUrl;
}
