package com.nsnn.andante.challenge.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ChallengeRecordStatisticDTO {
    private int recordId;
    private String description;
    private String score;
}

