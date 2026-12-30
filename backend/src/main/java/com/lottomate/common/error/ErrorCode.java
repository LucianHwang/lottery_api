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
    AUTH_EXTERNAL_API_FAILED(HttpStatus.BAD_GATEWAY, "로그인 계정을 처리하지 못했습니다."),

    MEMBER_NOT_REGISTERED(HttpStatus.NOT_FOUND, "회원 정보가 아직 없습니다."),
    MEMBER_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 등록된 회원입니다."),

    LOTTO_NUMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "저장한 번호를 찾을 수 없습니다."),
    LOTTO_NUMBER_ACCESS_DENIED(HttpStatus.FORBIDDEN, "다른 회원의 번호입니다."),
    LOTTO_NUMBER_INVALID_COUNT(HttpStatus.BAD_REQUEST, "번호는 6개를 골라야 합니다."),
    LOTTO_NUMBER_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "번호는 1부터 45까지 고를 수 있습니다."),
    LOTTO_NUMBER_DUPLICATED(HttpStatus.BAD_REQUEST, "같은 번호를 두 번 고를 수 없습니다."),
    LOTTO_NUMBER_DRAW_NOT_SELECTABLE(HttpStatus.BAD_REQUEST, "고를 수 없는 회차입니다."),
    LOTTO_NUMBER_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "번호는 100개까지 저장할 수 있습니다."),
    LOTTO_QR_INVALID(HttpStatus.BAD_REQUEST, "로또 6/45 용지의 QR이 아닙니다."),
    LOTTO_QR_ALREADY_SAVED(HttpStatus.CONFLICT, "이미 등록한 용지입니다."),

    DRAW_NOT_FOUND(HttpStatus.NOT_FOUND, "회차 정보를 찾을 수 없습니다."),
    DRAW_EXTERNAL_API_FAILED(HttpStatus.BAD_GATEWAY, "당첨번호를 가져오지 못했습니다."),

    STORE_NOT_FOUND(HttpStatus.NOT_FOUND, "판매점을 찾을 수 없습니다."),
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
