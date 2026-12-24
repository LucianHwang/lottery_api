package com.lottomate.common.api;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

/** 성공 응답 형식 */
public record ApiResponse<T>(
        @Schema(requiredMode = RequiredMode.REQUIRED) boolean success,
        @Schema(requiredMode = RequiredMode.REQUIRED) T data,
        String message) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }
}
