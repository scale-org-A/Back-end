package com.nsnn.andante.challenge.exception;

import com.nsnn.andante.common.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public enum ChallengeErrorCode implements ErrorCode {

    CHALLENGE_NOT_FOUND(HttpStatus.NOT_FOUND, "Challenge not found"),
    CHALLENGE_ID_BAD_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 챌린지 시퀀스입니다."),
    SIMILARITY_REQUEST_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Similarity request error"),
    SSE_CONNECTION_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "SSE connection error"),
    SSE_CONNECTION_TIMEOUT(HttpStatus.INTERNAL_SERVER_ERROR, "SSE connection timeout"),
    TOO_MANY_LIKE_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "Too many like requests"),

    SIMILARITY_CALCULATION_FAILED(HttpStatus.BAD_REQUEST, "유사도 계산에 실패했습니다."),
    INVALID_SIMILARITY_RESULT(HttpStatus.BAD_REQUEST, "유효하지 않은 유사도 결과입니다."),
    SIMILARITY_TIMEOUT(HttpStatus.REQUEST_TIMEOUT, "유사도 분석 시간이 초과되었습니다."),
    INVALID_AUDIO_FILE(HttpStatus.BAD_REQUEST, "잘못된 오디오 파일입니다."),

    ;

    private HttpStatus httpStatus;
    private String message;

    ChallengeErrorCode(HttpStatus httpStatus, String message) {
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
