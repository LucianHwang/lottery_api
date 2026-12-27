package com.lottomate.lottonumber.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record ResultDrawResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) int drawNo,
        @Schema(requiredMode = RequiredMode.REQUIRED) LocalDate drawDate,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "확인한 번호 수") long checkedCount,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "당첨된 번호 수") long wonCount) {
}
