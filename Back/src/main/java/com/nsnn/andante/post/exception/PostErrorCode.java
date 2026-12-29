package com.nsnn.andante.post.exception;

import com.nsnn.andante.common.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public enum PostErrorCode implements ErrorCode {

    POST_CREATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create post"),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "Post not found"),

    INVALID_POST_DATA(HttpStatus.BAD_REQUEST, "Required fields are missing"),
    INVALID_POST_COMBINATION(HttpStatus.BAD_REQUEST, "record, song, and instrument must all be null or all be present"),

    COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Comment not found" ),
    INVALID_COMMENT_DATA(HttpStatus.BAD_REQUEST, "Required fields are invalid or missing"),

    POST_FORBIDDEN_ACCESS(HttpStatus.FORBIDDEN, "Forbidden access to post");

    private final HttpStatus httpStatus;
    private final String message;

    PostErrorCode(HttpStatus httpStatus, String message) {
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
