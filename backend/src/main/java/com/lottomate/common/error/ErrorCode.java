package com.lottomate.common.error;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    COMMON_INVALID_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 요청입니다."),
    COMMON_VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "입력값을 확인해 주세요."),
    COMMON_NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 정보를 찾을 수 없습니다."),
    COMMON_INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버에 문제가 생겼습니다."),

    AUTH_INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    AUTH_WITHDRAWN_USER(HttpStatus.FORBIDDEN, "탈퇴한 회원입니다."),
    AUTH_SUSPENDED_USER(HttpStatus.FORBIDDEN, "정지된 회원입니다."),

    MEMBER_NOT_REGISTERED(HttpStatus.NOT_FOUND, "회원 정보가 아직 없습니다."),
    MEMBER_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 등록된 회원입니다."),

    DRAW_NOT_FOUND(HttpStatus.NOT_FOUND, "회차 정보를 찾을 수 없습니다."),
    DRAW_EXTERNAL_API_FAILED(HttpStatus.BAD_GATEWAY, "당첨번호를 가져오지 못했습니다."),

    STORE_EXTERNAL_API_FAILED(HttpStatus.BAD_GATEWAY, "당첨점을 가져오지 못했습니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() {
        return status;
    }

    public String message() {
        return message;
    }
}
