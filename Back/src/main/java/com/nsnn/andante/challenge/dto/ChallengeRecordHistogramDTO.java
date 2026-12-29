package com.nsnn.andante.challenge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChallengeRecordHistogramDTO {
    private Long userId;
    private Float similarity;
}
