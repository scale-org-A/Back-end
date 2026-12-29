package com.nsnn.andante.upload.controller;

import com.nsnn.andante.upload.dto.PresignedUrlRequestDTO;
import com.nsnn.andante.upload.dto.PresignedUrlResponseDTO;
import com.nsnn.andante.upload.service.S3Service;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private final S3Service s3Service;

    public UploadController(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    @PostMapping("/presigned-url")
    public ResponseEntity<PresignedUrlResponseDTO> presignedUrl(@RequestBody PresignedUrlRequestDTO presignedUrlRequestDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String contentType = presignedUrlRequestDTO.getContentType();
        Long contentLength = presignedUrlRequestDTO.getContentLength();
        PresignedUrlResponseDTO presignedUrlResponseDTO = s3Service.generatePresignedPutUrl(userId, contentType, contentLength);
        return ResponseEntity.ok(presignedUrlResponseDTO);
    }
}
