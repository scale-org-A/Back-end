package com.nsnn.andante.authentication.dto;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import lombok.Data;

import java.util.List;

@Data
public class LoginResponseDTO {
    String jwtToken;
    String tokenType;
    int expiresIn;
    boolean newUser;
    List<BadgeDetailResponseDTO> badges;

}
