package com.nsnn.andante.challenge.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PopularChallengeResponseDTO {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<PopularChallengeDTO> challenges;
}
