package com.nsnn.andante.badge.event;

import lombok.Getter;

@Getter
public class LikeEvent extends BadgeEvent {
    private final String eventType;  // "GIVE" or "RECEIVE"
    private final Integer likeCount;  // 현재까지의 좋아요 수

    public LikeEvent(Long userId, String eventType, Integer likeCount) {
        super(userId);
        this.eventType = eventType;
        this.likeCount = likeCount;
    }

    public static final String GIVE = "GIVE";
    public static final String RECEIVE = "RECEIVE";
}