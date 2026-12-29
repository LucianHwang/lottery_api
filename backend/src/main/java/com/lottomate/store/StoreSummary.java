package com.lottomate.store;

import java.math.BigDecimal;

/** 지도와 목록에 필요한 판매점 정보만 담는 조회 결과. 당첨 횟수는 winning_stores에서 집계한다. */
public interface StoreSummary {

    Long getStoreId();

    String getStoreName();

    String getAddress();

    BigDecimal getLatitude();

    BigDecimal getLongitude();

    /** 기준 위치부터의 거리(m). 위치 없이 조회하면 null */
    Double getDistance();

    long getFirstWinCount();

    long getSecondWinCount();

    /** 당첨된 적이 없으면 null */
    Integer getLastWinDrawNo();
}
