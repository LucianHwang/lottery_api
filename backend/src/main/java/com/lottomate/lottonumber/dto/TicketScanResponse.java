package com.lottomate.lottonumber.dto;

import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record TicketScanResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) int drawNo,
        @Schema(requiredMode = RequiredMode.REQUIRED) LocalDate drawDate,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "추첨이 끝난 회차인지") boolean drawn,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "저장한 번호. 용지에 적힌 순서") List<LottoNumberResponse> numbers) {
}
