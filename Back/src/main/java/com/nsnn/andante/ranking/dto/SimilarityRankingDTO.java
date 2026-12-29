package com.nsnn.andante.ranking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SimilarityRankingDTO {
    private Long rank;
    private Float similarity;
//    private float pitch_similarity;
//    private float tempo_similarity;
    private UserInfoDTO user;
}
