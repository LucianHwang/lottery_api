package com.lottomate.draw.dto;

import java.time.LocalDate;
import java.util.List;

import com.lottomate.draw.DrawStatus;
import com.lottomate.draw.LottoDraw;
import com.lottomate.draw.PrizeAmounts;
import com.lottomate.draw.WinnerCounts;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record DrawResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) int drawNo,
        @Schema(requiredMode = RequiredMode.REQUIRED) LocalDate drawDate,
        @Schema(requiredMode = RequiredMode.REQUIRED) DrawStatus drawStatus,
        @Schema(requiredMode = RequiredMode.REQUIRED) List<Integer> numbers,
        @Schema(requiredMode = RequiredMode.REQUIRED) int bonusNumber,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "1~3등 한 명당 당첨금") Prizes prizes,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "1~3등 당첨자 수") Winners winnerCounts,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "저장된 당첨점이 있는지") boolean hasWinningStores,
        LocalDate expiredDate) {

    @Schema(name = "DrawPrizes")
    public record Prizes(
            @Schema(requiredMode = RequiredMode.REQUIRED) long rank1,
            @Schema(requiredMode = RequiredMode.REQUIRED) long rank2,
            @Schema(requiredMode = RequiredMode.REQUIRED) long rank3) {
    }

    @Schema(name = "DrawWinnerCounts")
    public record Winners(
            @Schema(requiredMode = RequiredMode.REQUIRED) int rank1,
            @Schema(requiredMode = RequiredMode.REQUIRED) int rank2,
            @Schema(requiredMode = RequiredMode.REQUIRED) int rank3) {
    }

    public static DrawResponse from(LottoDraw draw, boolean hasWinningStores) {
        PrizeAmounts p = draw.getPrizes();
        WinnerCounts w = draw.getWinnerCounts();
        return new DrawResponse(draw.getDrawNo(), draw.getDrawDate(), draw.getDrawStatus(),
                draw.getNumbers(), draw.getBonusNumber(),
                new Prizes(p.rank1(), p.rank2(), p.rank3()),
                new Winners(w.rank1(), w.rank2(), w.rank3()),
                hasWinningStores,
                draw.getExpiredDate());
    }
}
