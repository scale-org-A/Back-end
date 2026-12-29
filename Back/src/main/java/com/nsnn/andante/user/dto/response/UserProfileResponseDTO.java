package com.nsnn.andante.user.dto.response;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import com.nsnn.andante.user.dto.MyBadgeDTO;
import com.nsnn.andante.user.dto.StreakSummaryDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileResponseDTO {
    private Long userId;
    private String email;
    private String nickname;
    private String img_Url;
    private Integer level;
    private Integer nowLevelExp;
    private Integer nowLevelMaxExp;
    private Boolean isFollowing;
    private Integer followings;
    private Integer followees;
    private Integer total_Likes;
    private List<StreakSummaryDTO> streaksSummaryDTO;
    private List<BadgeDetailResponseDTO> myBadgeDTO;
}
