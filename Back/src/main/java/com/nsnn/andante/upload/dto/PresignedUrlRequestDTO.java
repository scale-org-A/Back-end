package com.nsnn.andante.upload.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PresignedUrlRequestDTO {

    @NotBlank(message = "contentType은 비워둘 수 없습니다.") // ✅ 공백 방지
    @Pattern(regexp = "^(image|video)/[a-zA-Z0-9.+-]+$")
    private String contentType;

    @Max(524288000)
    private Long contentLength;
}
