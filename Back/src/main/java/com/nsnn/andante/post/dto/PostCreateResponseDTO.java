package com.nsnn.andante.post.dto;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
public class PostCreateResponseDTO {

    private Long postId;
    private Integer exp;
    private List<Integer> badges;

}
