package com.lottomate.lottonumber.dto;

import java.time.LocalDate;
import java.util.List;

import com.lottomate.draw.LottoDraw;
import com.lottomate.lottonumber.MemberLottoResult;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record MyDrawResultsResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) int drawNo,
        @Schema(requiredMode = RequiredMode.REQUIRED) LocalDate drawDate,
        @Schema(requiredMode = RequiredMode.REQUIRED) List<Integer> numbers,
        @Schema(requiredMode = RequiredMode.REQUIRED) int bonusNumber,
        @Schema(requiredMode = RequiredMode.REQUIRED) List<Item> results) {

    @Schema(name = "MyDrawResultItem")
    public record Item(
            @Schema(requiredMode = RequiredMode.REQUIRED) long lottoNumberId,
            @Schema(requiredMode = RequiredMode.REQUIRED) String title,
            @Schema(requiredMode = RequiredMode.REQUIRED) LottoResultResponse result) {
    }

    public static MyDrawResultsResponse of(LottoDraw draw, List<MemberLottoResult> results) {
        return new MyDrawResultsResponse(draw.getDrawNo(), draw.getDrawDate(), draw.getNumbers(),
                draw.getBonusNumber(),
                results.stream().map(result -> new Item(result.getLottoNumber().getId(),
                        result.getLottoNumber().getTitle(), LottoResultResponse.of(result, draw))).toList());
    }
}
