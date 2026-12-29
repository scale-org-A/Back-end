package com.nsnn.andante.post.dto;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@Builder
public class PostLikeResponseDTO {

    private Long postId;
    private Boolean isLiked;
    private Integer likes;
    private List<BadgeDetailResponseDTO> badges;

}
