package com.nsnn.andante.user.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LevelUpNotificationDTO {
    private Integer previousLevel;
    private Integer nextLevel;
    private Integer currentExp;
    private Integer maxExp;
    private String message;
}