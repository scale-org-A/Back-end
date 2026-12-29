package com.nsnn.andante.user.dto.response;

import com.nsnn.andante.user.dto.UserBadgeDTO;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserRewardsBadgeResponseDTO {
    private List<UserBadgeDTO> badges;
}
