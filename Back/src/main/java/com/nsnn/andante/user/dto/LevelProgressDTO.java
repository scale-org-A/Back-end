package com.nsnn.andante.user.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LevelProgressDTO {
    private final Integer level;
    private final Integer currentExp;
    private final Integer maxExp;
}
