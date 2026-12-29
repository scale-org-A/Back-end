package com.nsnn.andante.badge.event;

import lombok.Getter;

//TODO: 현재 팔로우 기능을 처리하는 로직이 없음.
@Getter
public class FollowEvent extends BadgeEvent {
    private final String eventType;  // "FOLLOWING" or "FOLLOWER"
    private final Integer followCount;  // 현재 팔로워/팔로잉 수

    public FollowEvent(Long userId, String eventType, Integer followCount) {
        super(userId);
        this.eventType = eventType;
        this.followCount = followCount;
    }

    public static final String FOLLOWING = "FOLLOWING";
    public static final String FOLLOWER = "FOLLOWER";
}
