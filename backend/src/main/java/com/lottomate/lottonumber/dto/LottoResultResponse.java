package com.lottomate.lottonumber.dto;

import java.time.LocalDate;
import java.util.List;

import com.lottomate.draw.DrawCalendar;
import com.lottomate.draw.LottoDraw;
import com.lottomate.lottonumber.MemberLottoResult;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record LottoResultResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) int drawNo,
        @Schema(requiredMode = RequiredMode.REQUIRED) LocalDate drawDate,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "계산할 때의 번호. 지금 번호와 다를 수 있다.") List<Integer> numbers,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "맞은 당첨번호. 2등이면 보너스 번호도 들어 있다.") List<Integer> matchedNumbers,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "맞은 개수. 보너스 번호는 세지 않는다.") int matchedCount,
        @Schema(requiredMode = RequiredMode.REQUIRED) boolean bonusMatched,
        @Schema(description = "1~5등. 낙첨이면 없음") Integer rank,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "세금을 떼기 전 당첨금") long prizeAmount) {

    public static LottoResultResponse of(MemberLottoResult result, LottoDraw draw) {
        boolean bonusCounts = Integer.valueOf(2).equals(result.getRank());
        List<Integer> matched = result.getNumbers().stream()
                .filter(number -> draw.getNumbers().contains(number)
                        || bonusCounts && number == draw.getBonusNumber())
                .toList();
        return new LottoResultResponse(result.getDrawNo(), DrawCalendar.drawDateOf(result.getDrawNo()),
                result.getNumbers(), matched, result.getMatchedCount(), result.isBonusMatched(), result.getRank(),
                result.getPrizeAmount());
    }
}
