package com.nsnn.andante.challenge.dto;

import lombok.Data;

import java.util.List;

@Data
public class RecommendChallengeResponseDTO {
    List<ChallengeResponseDTO> recommendedChallenges;
    List<ChallengeResponseDTO> todayChallenges;
    PopularChallengeResponseDTO popularChallenges;
}
