package com.nsnn.andante.badge.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BadgeDetailResponseDTO {
    private Integer badgeId;
    private String title;
    private String description;
    private Integer exp;
    private LocalDateTime createdAt;
}
