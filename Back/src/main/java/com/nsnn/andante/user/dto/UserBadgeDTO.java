package com.nsnn.andante.user.dto;

import com.nsnn.andante.badge.type.BadgeType;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserBadgeDTO {
    private Long id;
    private Long userId;
    private String title;
    private String createdAt;
}
