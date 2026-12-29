package com.nsnn.andante.notification.dto;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import com.nsnn.andante.user.dto.LevelProgressDTO;
import lombok.Builder;
import lombok.Getter;
import java.util.List;

@Getter
@Builder
public class NotificationDTO {
    private String type;  // "LEVEL_UP", "BADGE", "COMBINED"
    private LevelProgressDTO levelProgress;
    private List<BadgeDetailResponseDTO> badges;
    
    public static NotificationDTO ofLevelUp(LevelProgressDTO levelProgress) {
        return NotificationDTO.builder()
                .type("level_up")
                .levelProgress(levelProgress)
                .build();
    }
    
    public static NotificationDTO ofBadge(BadgeDetailResponseDTO badge) {
        return NotificationDTO.builder()
                .type("badge")
                .badges(List.of(badge))
                .build();
    }
    
    public static NotificationDTO ofCombined(LevelProgressDTO levelProgress, List<BadgeDetailResponseDTO> badges) {
        return NotificationDTO.builder()
                .type("combined")
                .levelProgress(levelProgress)
                .badges(badges)
                .build();
    }
} 