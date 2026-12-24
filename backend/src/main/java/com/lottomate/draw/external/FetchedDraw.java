package com.lottomate.draw.external;

import java.time.LocalDate;
import java.util.List;

import com.lottomate.draw.PrizeAmounts;
import com.lottomate.draw.WinnerCounts;

/** 외부 API에서 가져온 회차 결과 */
public record FetchedDraw(
        int drawNo,
        LocalDate drawDate,
        List<Integer> numbers,
        int bonusNumber,
        PrizeAmounts prizes,
        WinnerCounts winnerCounts,
        String rawResponse) {
}
