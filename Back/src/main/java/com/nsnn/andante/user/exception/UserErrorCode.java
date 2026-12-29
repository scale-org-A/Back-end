package com.nsnn.andante.user.exception;

import com.nsnn.andante.common.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public enum UserErrorCode implements ErrorCode {

    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 사용자를 찾을 수 없습니다."),
    INVALID_USER_ID(HttpStatus.BAD_REQUEST, "잘못된 유저 시퀀스입니다."),
    USER_UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "허용되지 않는 접근입니다."),
    DUPLICATE_USER_ID(HttpStatus.CONFLICT, "이미 존재하는 유저 ID입니다."),
    LEVEL_INFO_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 레벨 정보입니다."),

    ;

    private final HttpStatus httpStatus;
    private final String message;

    UserErrorCode(HttpStatus httpStatus, String message) {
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
