package com.lottomate.draw.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record UpcomingDrawResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) int drawNo,
        @Schema(requiredMode = RequiredMode.REQUIRED) LocalDate drawDate) {
}
