package com.nsnn.andante.badge.event;

import lombok.Getter;

@Getter
public class LoginStreakEvent extends BadgeEvent {
    private final Integer streakDays;  // 연속 접속 일수

    public LoginStreakEvent(Long userId, Integer streakDays) {
        super(userId);
        this.streakDays = streakDays;
    }
}