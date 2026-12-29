package com.nsnn.andante.authentication.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class NaverTokenResponseDTO extends TokenResponseDTO {
    private String error;
    private String error_description;
}
