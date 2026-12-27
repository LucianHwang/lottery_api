package com.lottomate.lottonumber;

import java.time.LocalDate;
import java.util.List;

import com.lottomate.draw.LottoDraw;
import com.lottomate.draw.PrizeAmounts;
import com.lottomate.draw.WinnerCounts;

final class TestDraws {

    private TestDraws() {
    }

    static LottoDraw draw1256() {
        LottoDraw draw = new LottoDraw(1256);
        draw.applyResult(LocalDate.of(2026, 12, 26), List.of(9, 10, 15, 21, 23, 40), 28,
                new PrizeAmounts(2_011_547_200L, 66_169_316L, 1_687_540L), new WinnerCounts(15, 76, 2980), "{}");
        return draw;
    }
}
