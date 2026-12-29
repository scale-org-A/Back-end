package com.nsnn.andante.challenge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ChallengeRecordChartDTO {
    private Long recordId;
    private Float similarity;
    private LocalDateTime createdAt;
}
