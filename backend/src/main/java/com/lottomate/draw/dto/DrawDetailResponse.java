package com.lottomate.draw.dto;

import java.time.LocalDate;
import java.util.List;

import com.lottomate.draw.DrawStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

/** 형식은 {@link DrawResponse}와 같지만, 추첨 전 회차면 번호와 당첨금이 비어 있다. */
public record DrawDetailResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) int drawNo,
        @Schema(requiredMode = RequiredMode.REQUIRED) LocalDate drawDate,
        @Schema(requiredMode = RequiredMode.REQUIRED) DrawStatus drawStatus,
        @Schema(description = "추첨 전이면 없음") List<Integer> numbers,
        @Schema(description = "추첨 전이면 없음") Integer bonusNumber,
        @Schema(description = "1~3등 한 명당 당첨금. 추첨 전이면 없음") DrawResponse.Prizes prizes,
        @Schema(description = "1~3등 당첨자 수. 추첨 전이면 없음") DrawResponse.Winners winnerCounts,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "저장된 당첨점이 있는지") boolean hasWinningStores,
        LocalDate expiredDate) {

    public static DrawDetailResponse from(DrawResponse draw) {
        return new DrawDetailResponse(draw.drawNo(), draw.drawDate(), draw.drawStatus(), draw.numbers(),
                draw.bonusNumber(), draw.prizes(), draw.winnerCounts(), draw.hasWinningStores(), draw.expiredDate());
    }

    public static DrawDetailResponse notDrawn(int drawNo, LocalDate drawDate) {
        return new DrawDetailResponse(drawNo, drawDate, DrawStatus.NOT_DRAWN, null, null, null, null, false, null);
    }
}
