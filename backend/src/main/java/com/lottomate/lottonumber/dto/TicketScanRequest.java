package com.lottomate.lottonumber.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TicketScanRequest(
        @Schema(description = "로또 용지의 QR에 적힌 주소") @NotBlank @Size(max = 500) String qrText) {
}
