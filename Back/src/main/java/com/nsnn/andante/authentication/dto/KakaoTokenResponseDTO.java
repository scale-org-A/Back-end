package com.nsnn.andante.authentication.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class KakaoTokenResponseDTO extends TokenResponseDTO {
    private String scope;
    private String error;
    private String error_description;
}
