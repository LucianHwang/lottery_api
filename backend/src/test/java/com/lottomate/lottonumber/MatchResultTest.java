package com.lottomate.lottonumber;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 1256회: 9, 10, 15, 21, 23, 40 보너스 28 */
class MatchResultTest {

    @ParameterizedTest
    @CsvSource(nullValues = "-", value = {
            "9 10 15 21 23 40, 6, false, 1, 2011547200",
            "9 10 15 21 23 28, 5, true,  2, 66169316",
            "9 10 15 21 23 41, 5, false, 3, 1687540",
            "9 10 15 21 28 41, 4, true,  4, 50000",
            "9 10 15 21 33 44, 4, false, 4, 50000",
            "7 10 18 23 33 40, 3, false, 5, 5000",
            "9 10 28 33 41 44, 2, true,  -, 0",
            "5 8 25 31 41 44,  0, false, -, 0"})
    @DisplayName("맞은 개수와 보너스 번호로 등수와 당첨금을 정한다")
    void decidesRankAndPrize(String numbers, int matchedCount, boolean bonusMatched, Integer rank, long prize) {
        List<Integer> picked = Arrays.stream(numbers.split(" ")).map(Integer::valueOf).toList();

        assertThat(MatchResult.of(picked, TestDraws.draw1256()))
                .isEqualTo(new MatchResult(matchedCount, bonusMatched, rank, prize));
    }
}
