package com.nsnn.andante.upload.exception;

import com.nsnn.andante.common.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public enum UploadErrorCode implements ErrorCode {

    CONTENT_TYPE_NOT_SUPPORTED(HttpStatus.BAD_REQUEST, "Content type not supported"),
    AWS_SERVICE_EXCEPTION(HttpStatus.INTERNAL_SERVER_ERROR, "AWS service exception"),
    INVALID_IMAGE_TYPE(HttpStatus.BAD_REQUEST, "Only JPG, JPEG, PNG image files are allowed"),
    INVALID_VIDEO_TYPE(HttpStatus.BAD_REQUEST, "Only MP4 video files are allowed"),
    POSTER_GENERATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "Create poster image failed"),
    TOO_LARGE_CONTENT(HttpStatus.BAD_REQUEST, "Too large content size"),;

    private final HttpStatus httpStatus;
    private final String message;

    UploadErrorCode(HttpStatus httpStatus, String message) {
        this.httpStatus = httpStatus;
        this.message = message;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
