package com.nsnn.andante.challenge.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ChallengeRecordStatCaluateDTO {
    private LocalDateTime firstChallengeDate;
    private int totalParticipationDays;
    private int totalAttempts;
    private Double averageSimilarity;
    private Float maxSimilarity;
}
