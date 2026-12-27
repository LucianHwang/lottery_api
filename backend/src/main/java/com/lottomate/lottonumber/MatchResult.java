package com.lottomate.lottonumber;

import java.util.List;

import com.lottomate.draw.LottoDraw;

/**
 * 번호 6개를 한 회차의 당첨번호와 맞춰 본 결과
 *
 * @param rank 1~5등. 낙첨이면 {@code null}
 * @param prizeAmount 세금을 떼기 전 당첨금. 낙첨이면 0
 */
record MatchResult(int matchedCount, boolean bonusMatched, Integer rank, long prizeAmount) {

    /** 4등과 5등은 회차와 상관없이 당첨금이 정해져 있어 회차 정보에 저장하지 않는다. */
    private static final long RANK4_PRIZE = 50_000;
    private static final long RANK5_PRIZE = 5_000;

    static MatchResult of(List<Integer> numbers, LottoDraw draw) {
        int matchedCount = (int) numbers.stream().filter(draw.getNumbers()::contains).count();
        boolean bonusMatched = numbers.contains(draw.getBonusNumber());
        return switch (matchedCount) {
            case 6 -> new MatchResult(matchedCount, bonusMatched, 1, draw.getPrizes().rank1());
            case 5 -> bonusMatched
                    ? new MatchResult(matchedCount, true, 2, draw.getPrizes().rank2())
                    : new MatchResult(matchedCount, false, 3, draw.getPrizes().rank3());
            case 4 -> new MatchResult(matchedCount, bonusMatched, 4, RANK4_PRIZE);
            case 3 -> new MatchResult(matchedCount, bonusMatched, 5, RANK5_PRIZE);
            default -> new MatchResult(matchedCount, bonusMatched, null, 0);
        };
    }
}
