package com.nsnn.andante.user.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class StreakSummaryDTO {
    private String createdAt; // yyyy-MM-dd
    private Long count; // 해당 날짜 streak 개수
}