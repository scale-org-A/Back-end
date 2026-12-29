package com.nsnn.andante.badge.event;

import lombok.Getter;

@Getter
public class ChallengeRankEvent extends BadgeEvent {
    private final Integer challengeId;
    private final Integer rank;

    public ChallengeRankEvent(Long userId, Integer challengeId, Integer rank) {
        super(userId);
        this.challengeId = challengeId;
        this.rank = rank;
    }
}