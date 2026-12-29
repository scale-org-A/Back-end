package com.nsnn.andante.challenge.dto;

import lombok.Data;

import java.util.List;

@Data
public class PaginatedChallengeResponseDTO {
    private Integer maxId;
    private List<ChallengeResponseDTO> challenges;
    private Boolean hasMore;
    private Long totalCount;
}
