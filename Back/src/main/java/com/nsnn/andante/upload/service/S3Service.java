package com.nsnn.andante.upload.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;

import org.jcodec.api.FrameGrab;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.model.Picture;
import org.jcodec.scale.AWTUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.upload.dto.PresignedUrlResponseDTO;
import com.nsnn.andante.upload.exception.UploadErrorCode;
import com.nsnn.andante.upload.util.MimeTypeMapper;
import lombok.RequiredArgsConstructor;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.model.Picture;
import org.jcodec.scale.AWTUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Utilities;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetUrlRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import org.jcodec.api.FrameGrab;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class S3Service {

    @Value("${aws.bucket-name}")
    private String bucketName;

    @Value("${aws.s3-durationMinutes}")
    private int durationMinutes;

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    public PresignedUrlResponseDTO generatePresignedPutUrl(Long userId, String contentType, Long contentLength) {
        validateContentType(contentType);

        String extension = MimeTypeMapper.getExtension(contentType);
        if (extension.isEmpty()) {
            throw new CustomException(UploadErrorCode.CONTENT_TYPE_NOT_SUPPORTED);
        }

        if(contentLength == null || contentLength >= 524288000) {
            throw new CustomException(UploadErrorCode.TOO_LARGE_CONTENT);
        }

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String fileName = UUID.randomUUID().toString() + "." + extension;
        String objectKey = "user/" + userId + "/video/" + today + "/" + fileName;

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentLength(contentLength)
                    .contentType(contentType)
                    .build();

            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .putObjectRequest(putObjectRequest)
                    .signatureDuration(Duration.ofMinutes(durationMinutes))
                    .build();

            PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);
            String fileUrl = "https://" + bucketName + ".s3.amazonaws.com/" + objectKey;

            PresignedUrlResponseDTO presignedUrlResponseDTO = new PresignedUrlResponseDTO();
            presignedUrlResponseDTO.setPresignedUrl(presignedRequest.url().toString());
            presignedUrlResponseDTO.setFileUrl(fileUrl);

            return presignedUrlResponseDTO;

        } catch (AwsServiceException | SdkClientException e) {
            System.out.println(e.getMessage());
            throw new CustomException(UploadErrorCode.AWS_SERVICE_EXCEPTION);
        }
    }

    public String generatePresignedGetUrl(String key) {
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .getObjectRequest(b -> b.bucket(bucketName).key(key))
                .signatureDuration(Duration.ofMinutes(durationMinutes))
                .build();

        PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
        return presignedRequest.url().toString();
    }

    private void validateContentType(String contentType) {
        // 이미지 파일 검증
        if (contentType.startsWith("image/")) {
            if (!isValidImageType(contentType)) {
                throw new CustomException(UploadErrorCode.INVALID_IMAGE_TYPE);
            }
        } else if (contentType.startsWith("video/") || contentType.startsWith("audio/")) {
            if (!isValidVideoType(contentType)) {
                throw new CustomException(UploadErrorCode.INVALID_VIDEO_TYPE);
            }
        } else {
            throw new CustomException(UploadErrorCode.CONTENT_TYPE_NOT_SUPPORTED);
        }
    }

    private boolean isValidImageType(String contentType) {
        return contentType.equals("image/jpeg") ||
                contentType.equals("image/jpg") ||
                contentType.equals("image/png");
    }

    private boolean isValidVideoType(String contentType) {
        return contentType.startsWith("video/") ||
                contentType.equals("audio/mpeg") ||
                contentType.equals("audio/wav");
    }

    public String extractAndUploadPoster(String videoUrl) {
        try {
            URL url = new URL(videoUrl);
            String path = url.getPath();
            String videoKey = path.startsWith("/") ? path.substring(1) : path;
            log.error("Starting poster extraction for video: {}", videoKey);

            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(videoKey)
                    .build();

            File tempVideoFile = File.createTempFile("video", ".mp4");
            File tempImageFile = File.createTempFile("poster", ".jpeg");
            tempVideoFile.deleteOnExit();
            tempImageFile.deleteOnExit();

            try (ResponseInputStream<?> s3ObjectStream = s3Client.getObject(getObjectRequest)) {
                Files.copy(s3ObjectStream, tempVideoFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                log.error("Video downloaded successfully. File size: {} bytes", tempVideoFile.length());
            }

            // FFmpeg 최적화된 명령어
            log.error("Attempting to extract first frame...");
            ProcessBuilder pb = new ProcessBuilder(
                "ffmpeg",
                "-y",                    // 기존 파일 덮어쓰기
                "-ss", "0",             // 시작 지점
                "-i", tempVideoFile.getPath(),
                "-frames:v", "1",        // 첫 프레임만
                "-an",                   // 오디오 제외
                "-vf", "scale=480:270",  // 고정된 크기로 리사이즈
                "-preset", "ultrafast",  // 최대 속도
                "-f", "image2",          // 이미지 출력 포맷
                "-update", "1",          // 빠른 업데이트
                tempImageFile.getPath()
            );

            pb.redirectErrorStream(true); // 에러 스트림 리다이렉트

            Process process = pb.start();
            if (!process.waitFor(10, TimeUnit.SECONDS)) { // 10초로 타임아웃 단축
                process.destroy();
                throw new RuntimeException("FFmpeg process timed out");
            }

            if (process.exitValue() != 0) {
                throw new RuntimeException("FFmpeg failed with exit code: " + process.exitValue());
            }
            log.error("Frame extracted successfully");

            // 이미지 파일을 S3에 업로드
            byte[] imageBytes = Files.readAllBytes(tempImageFile.toPath());

            // 포스터 키 생성 (기존과 동일)
            int lastSlash = videoKey.lastIndexOf("/");
            String directory = (lastSlash != -1) ? videoKey.substring(0, lastSlash + 1) : "";
            String fileName = videoKey.substring(lastSlash + 1);
            int lastDot = fileName.lastIndexOf(".");
            String posterFileName = (lastDot != -1 ? fileName.substring(0, lastDot) : fileName) + ".jpeg";
            String posterKey = directory + posterFileName;

            // S3 업로드
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(posterKey)
                    .contentType("image/jpeg")
                    .contentLength((long) imageBytes.length)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(imageBytes));
            log.info("Poster uploaded to S3: {}", posterKey);

            // 임시 파일 정리
            tempVideoFile.delete();
            tempImageFile.delete();

            // URL 생성 및 반환
            S3Utilities s3Utilities = s3Client.utilities();
            GetUrlRequest getUrlRequest = GetUrlRequest.builder()
                    .bucket(bucketName)
                    .key(posterKey)
                    .build();
            URL posterUrl = s3Utilities.getUrl(getUrlRequest);
            return posterUrl.toString();
        } catch (Exception e) {
            log.error("Failed to generate poster: ", e);
            throw new CustomException(UploadErrorCode.POSTER_GENERATION_FAILED);
        }
    }
}
