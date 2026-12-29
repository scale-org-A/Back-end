package com.nsnn.andante.authentication.dto;

import lombok.Data;

@Data
public class TokenResponseDTO {
    private String access_token;
    private String refresh_token;
    private String token_type;
    private String expires_in;
    private Integer refresh_token_expires_in;
}
