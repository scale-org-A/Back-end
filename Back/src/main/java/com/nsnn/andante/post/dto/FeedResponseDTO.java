package com.nsnn.andante.post.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class FeedResponseDTO {

    private Long followCursor;
    private List<PostDTO> followPosts;
    private List<PostDTO> recommendedPosts;

}