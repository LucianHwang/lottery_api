package com.lottomate.common.error;

import java.util.Map;

/** 실패 응답 형식 */
public record ErrorResponse(boolean success, Object data, ErrorBody error) {

    public record ErrorBody(String code, String message, Map<String, Object> details) {
    }

    public static ErrorResponse of(ErrorCode code) {
        return new ErrorResponse(false, null, new ErrorBody(code.name(), code.message(), Map.of()));
    }
}
