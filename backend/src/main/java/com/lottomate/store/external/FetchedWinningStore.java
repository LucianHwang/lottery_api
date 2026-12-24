package com.lottomate.store.external;

import java.math.BigDecimal;

import com.lottomate.store.SelectionType;

/**
 * 외부 API에서 가져온 당첨 한 건
 *
 * @param selectionCode 구매 방식 코드. Q 자동, M 수동, B 반자동
 */
public record FetchedWinningStore(
        String sourceStoreId,
        String storeName,
        String phoneNumber,
        String region,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        int rank,
        String selectionCode,
        String selectionText,
        String rawResponse) {

    public SelectionType selectionType() {
        return SelectionType.fromCode(selectionCode);
    }
}
