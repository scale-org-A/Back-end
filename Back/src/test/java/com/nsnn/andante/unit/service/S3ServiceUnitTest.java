package com.nsnn.andante.unit.service;

import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.upload.dto.PresignedUrlResponseDTO;
import com.nsnn.andante.upload.exception.UploadErrorCode;
import com.nsnn.andante.upload.service.S3Service;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

// TODO: S3Service 단위 테스트 작성
@ExtendWith(MockitoExtension.class)
public class S3ServiceUnitTest {
    @Mock
    private S3Presigner s3Presigner;

    @InjectMocks
    private S3Service s3Service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(s3Service, "bucketName", "test-bucket");
        ReflectionTestUtils.setField(s3Service, "durationMinutes", 5);
    }

    @Nested
    @DisplayName("업로드용 URL 생성")
    class GeneratePresignedPutUrl {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("허용된 이미지 파일(JPEG)에 대한 업로드 URL 생성 성공")
            void generatePresignedPutUrlForJpegImage() throws Exception {
                // given
                Long userId = 1L;
                String contentType = "image/jpeg";
                
                PresignedPutObjectRequest mockPresignedRequest = mock(PresignedPutObjectRequest.class);
                when(mockPresignedRequest.url()).thenReturn(URI.create("https://test-url.com").toURL());
                when(s3Presigner.presignPutObject(any(PutObjectPresignRequest.class)))
                        .thenReturn(mockPresignedRequest);

                // when
                PresignedUrlResponseDTO result = s3Service.generatePresignedPutUrl(userId, contentType);

                // then
                assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> assertThat(result.getPresignedUrl()).isNotNull(),
                    () -> assertThat(result.getFileUrl()).contains("test-bucket.s3.amazonaws.com"),
                    () -> assertThat(result.getFileUrl()).contains("/images/"),
                    () -> assertThat(result.getFileUrl()).contains(".jpg"),     // MIME 타입 "image/jpeg" 가 실제로는 jpg 확장자로 저장
                    () -> verify(s3Presigner).presignPutObject(any(PutObjectPresignRequest.class))
                );
            }

            @Test
            @DisplayName("허용된 이미지 파일(PNG)에 대한 업로드 URL 생성 성공")
            void generatePresignedPutUrlForPngImage() throws Exception {
                // given
                Long userId = 1L;
                String contentType = "image/png";
                
                PresignedPutObjectRequest mockPresignedRequest = mock(PresignedPutObjectRequest.class);
                when(mockPresignedRequest.url()).thenReturn(URI.create("https://test-url.com").toURL());
                when(s3Presigner.presignPutObject(any(PutObjectPresignRequest.class)))
                        .thenReturn(mockPresignedRequest);

                // when
                PresignedUrlResponseDTO result = s3Service.generatePresignedPutUrl(userId, contentType);

                // then
                assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> assertThat(result.getFileUrl()).contains("/images/"),
                    () -> assertThat(result.getFileUrl()).contains(".png")
                );
            }

            @Test
            @DisplayName("허용된 비디오 파일(MP4)에 대한 업로드 URL 생성 성공")
            void generatePresignedPutUrlForMp4Video() throws Exception {
                // given
                Long userId = 1L;
                String contentType = "video/mp4";
                
                PresignedPutObjectRequest mockPresignedRequest = mock(PresignedPutObjectRequest.class);
                when(mockPresignedRequest.url()).thenReturn(URI.create("https://test-url.com").toURL());
                when(s3Presigner.presignPutObject(any(PutObjectPresignRequest.class)))
                        .thenReturn(mockPresignedRequest);

                // when
                PresignedUrlResponseDTO result = s3Service.generatePresignedPutUrl(userId, contentType);

                // then
                assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> assertThat(result.getFileUrl()).contains("/videos/"),
                    () -> assertThat(result.getFileUrl()).contains(".mp4")
                );
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @Test
            @DisplayName("지원하지 않는 이미지 타입으로 요청 시 예외 발생")
            void throwExceptionForUnsupportedImageType() {
                // given
                Long userId = 1L;
                String contentType = "image/gif";

                // when & then
                CustomException exception = assertThrows(CustomException.class, () -> 
                    s3Service.generatePresignedPutUrl(userId, contentType));
                
                assertThat(exception.getErrorCode()).isEqualTo(UploadErrorCode.INVALID_IMAGE_TYPE);
            }

            @Test
            @DisplayName("지원하지 않는 비디오 타입으로 요청 시 예외 발생")
            void throwExceptionForUnsupportedVideoType() {
                // given
                Long userId = 1L;
                String contentType = "video/avi";

                // when & then
                CustomException exception = assertThrows(CustomException.class, () -> 
                    s3Service.generatePresignedPutUrl(userId, contentType));
                
                assertThat(exception.getErrorCode()).isEqualTo(UploadErrorCode.INVALID_VIDEO_TYPE);
            }

            @Test
            @DisplayName("지원하지 않는 Content-Type으로 요청 시 예외 발생")
            void throwExceptionForUnsupportedContentType() {
                // given
                Long userId = 1L;
                String contentType = "application/pdf";

                // when & then
                CustomException exception = assertThrows(CustomException.class, () -> 
                    s3Service.generatePresignedPutUrl(userId, contentType));
                
                assertThat(exception.getErrorCode()).isEqualTo(UploadErrorCode.CONTENT_TYPE_NOT_SUPPORTED);
            }

            @Test
            @DisplayName("AWS 서비스 예외 발생 시 CustomException 발생")
            void throwCustomExceptionWhenAwsServiceExceptionOccurs() {
                // given
                Long userId = 1L;
                String contentType = "image/jpeg";
                
                when(s3Presigner.presignPutObject(any(PutObjectPresignRequest.class)))
                    .thenThrow(AwsServiceException.builder().build());

                // when & then
                CustomException exception = assertThrows(CustomException.class, () ->
                    s3Service.generatePresignedPutUrl(userId, contentType));
                
                assertThat(exception.getErrorCode()).isEqualTo(UploadErrorCode.AWS_SERVICE_EXCEPTION);
            }

            @Test
            @DisplayName("빈 Content-Type으로 요청 시 예외 발생")
            void throwExceptionForEmptyContentType() {
                // given
                Long userId = 1L;
                String contentType = "";

                // when & then
                assertThrows(CustomException.class, () -> 
                    s3Service.generatePresignedPutUrl(userId, contentType));
            }
        }
    }

    @Nested
    @DisplayName("다운로드용 URL 생성")
    class GeneratePresignedGetUrl {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("파일 다운로드 URL 생성 성공")
            void generatePresignedGetUrlSuccess() throws Exception {
                // given
                String key = "uploads/images/1/test.jpg";
                
                PresignedGetObjectRequest mockPresignedRequest = mock(PresignedGetObjectRequest.class);
                when(mockPresignedRequest.url()).thenReturn(URI.create("https://test-url.com").toURL());
                when(s3Presigner.presignGetObject(any(GetObjectPresignRequest.class)))
                        .thenReturn(mockPresignedRequest);

                // when
                String result = s3Service.generatePresignedGetUrl(key);

                // then
                assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> assertThat(result).contains("https://test-url.com"),
                    () -> verify(s3Presigner).presignGetObject(any(GetObjectPresignRequest.class))
                );
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @Test
            @DisplayName("AWS 서비스 예외 발생 시 예외 전파")
            void propagateAwsServiceException() {
                // given
                String key = "uploads/images/1/test.jpg";
                when(s3Presigner.presignGetObject(any(GetObjectPresignRequest.class)))
                    .thenThrow(AwsServiceException.builder().build());

                // when & then
                assertThrows(AwsServiceException.class, () ->
                    s3Service.generatePresignedGetUrl(key));
            }

            @Test
            @DisplayName("다운로드 URL 생성 시 AWS 서비스 예외 발생")
            void throwExceptionForGetUrlAwsServiceException() {
                // given
                String key = "uploads/images/1/test.jpg";
                when(s3Presigner.presignGetObject(any(GetObjectPresignRequest.class)))
                    .thenThrow(AwsServiceException.builder().build());

                // when & then
                assertThrows(AwsServiceException.class, () ->
                    s3Service.generatePresignedGetUrl(key));
            }
        }
    }
}
