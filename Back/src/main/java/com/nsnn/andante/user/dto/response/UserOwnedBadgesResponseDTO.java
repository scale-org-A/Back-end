package com.nsnn.andante.user.dto.response;

import com.nsnn.andante.user.dto.MyBadgeDTO;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserOwnedBadgesResponseDTO {
    private List<MyBadgeDTO> myBadgeDTO;
}
