package com.nsnn.andante.badge.dto;

import lombok.*;

import java.util.List;

@Data
@Builder
public class BadgesResponseDTO {
    List<BadgeDTO> badges;
}