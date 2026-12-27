package com.lottomate.batch;

public enum BatchJobName {
    /** 회차 결과 수집 */
    FETCH_LOTTO_DRAW,
    /** 저장한 번호의 당첨 결과 계산 */
    CHECK_USER_LOTTO_RESULT,
    /** 당첨점 수집 */
    FETCH_WINNING_STORES
}
