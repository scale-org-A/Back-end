package com.nsnn.andante.upload.dto;

import lombok.Data;

@Data
public class PresignedUrlResponseDTO {
    private String presignedUrl;
    private String fileUrl;
}
