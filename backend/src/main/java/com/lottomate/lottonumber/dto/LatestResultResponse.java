package com.lottomate.lottonumber.dto;

import com.lottomate.lottonumber.MemberLottoResult;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record LatestResultResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) int drawNo,
        @Schema(description = "1~5등. 낙첨이면 없음") Integer rank,
        @Schema(requiredMode = RequiredMode.REQUIRED) long prizeAmount) {

    public static LatestResultResponse from(MemberLottoResult result) {
        return new LatestResultResponse(result.getDrawNo(), result.getRank(), result.getPrizeAmount());
    }
}
