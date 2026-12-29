package com.nsnn.andante.challenge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MaxSimilarityDTO {
    private Integer challengeId;
    private Float maxSimilarity;
}
