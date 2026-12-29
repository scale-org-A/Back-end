package com.nsnn.andante.badge.event;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ChallengeUploadEvent extends BadgeEvent {
    private final Integer challengeId;
    private final Integer composerId;
    private final Integer level;
    private final Float similarity;

    public ChallengeUploadEvent(
            Long userId,
            Integer challengeId,
            Integer composerId,
            Integer level,
            Float similarity) {
        super(userId);
        this.challengeId = challengeId;
        this.composerId = composerId;
        this.level = level;
        this.similarity = similarity;
    }
}