package com.nsnn.andante.user.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LikedPostDTO {
    private Long postId;
    private String posterUrl;
    private Integer likes;
    private Long commentsCount;
}
