package com.nsnn.andante.badge.event;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class BadgeEvent {
    private final Long userId;
    private final LocalDateTime occurredAt;
    private final List<BadgeDetailResponseDTO> acquiredBadges = new ArrayList<>();

    protected BadgeEvent(Long userId) {
        this.userId = userId;
        this.occurredAt = LocalDateTime.now();
    }

    public void addAcquiredBadge(BadgeDetailResponseDTO badge) {
        this.acquiredBadges.add(badge);
    }
}