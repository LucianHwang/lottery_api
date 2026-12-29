package com.lottomate.store.external;

import java.math.BigDecimal;

import org.springframework.util.StringUtils;

/**
 * 외부 API에서 가져온, 지금 로또를 파는 판매점
 *
 * @param address 도로명 주소. 없으면 지번 주소
 * @param eupmyeondong 읍/면/동. 도로명 주소에는 없어서 동 이름으로 검색할 때 쓴다.
 */
public record FetchedStore(
        String sourceStoreId,
        String storeName,
        String phoneNumber,
        String region,
        String eupmyeondong,
        String address,
        BigDecimal latitude,
        BigDecimal longitude) {

    /** 목록에는 "인쇄복권-인터넷"처럼 지역이 없는, 실제 점포가 아닌 항목이 섞여 있다. */
    public boolean isPhysicalStore() {
        return StringUtils.hasText(storeName) && StringUtils.hasText(region) && StringUtils.hasText(address);
    }
}
