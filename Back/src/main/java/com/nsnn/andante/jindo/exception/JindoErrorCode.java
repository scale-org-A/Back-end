package com.nsnn.andante.jindo.exception;

import com.nsnn.andante.common.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public enum JindoErrorCode implements ErrorCode {
    STREAK_NOT_FUND(HttpStatus.NOT_FOUND, "STREAK Not Found"),
    STREAK_INVALID_DATE(HttpStatus.BAD_REQUEST, "종료일이 시작일보다 작아야 합니다" ),
    STREAK_LARGE_END_DATE(HttpStatus.BAD_REQUEST, "종료일은 오늘 날짜보다 작아야 합니다"),
    STREAK_LARGE_RANGE_DATE(HttpStatus.BAD_REQUEST, "조회가능한 날짜 범위는 3년 이내입니다"),
    STREAK_USER_ID(HttpStatus.BAD_REQUEST, "잘못된 유저 시퀀스입니다."),
    STREAK_REQUEST_TIMEOUT(HttpStatus.INTERNAL_SERVER_ERROR, "STREAK Request Timeout");

    private final HttpStatus httpStatus;
    private final String message;

    JindoErrorCode(HttpStatus httpStatus, String message) {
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
