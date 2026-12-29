package com.nsnn.andante.user.event;

import lombok.Getter;

@Getter
public class LevelUpEvent {
    private final Long userId;
    private final Integer previousLevel;
    private final Integer nextLevel;
    private final Integer currentExp;

    public LevelUpEvent(Long userId, Integer previousLevel, Integer nextLevel, Integer currentExp) {
        this.userId = userId;
        this.previousLevel = previousLevel;
        this.nextLevel = nextLevel;
        this.currentExp = currentExp;
    }
}