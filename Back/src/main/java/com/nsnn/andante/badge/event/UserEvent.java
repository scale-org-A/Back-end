package com.nsnn.andante.badge.event;

import lombok.Getter;

@Getter
public class UserEvent extends BadgeEvent {
    private final String eventType;  // "JOIN", "LOGIN"

    public UserEvent(Long userId, String eventType) {
        super(userId);
        this.eventType = eventType;
    }

    public static final String JOIN = "JOIN";
    public static final String LOGIN = "LOGIN";
}