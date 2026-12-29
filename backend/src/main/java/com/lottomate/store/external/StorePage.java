package com.lottomate.store.external;

import java.util.List;

/** @param total 모든 페이지를 합친 판매점 수 */
public record StorePage(int total, List<FetchedStore> stores) {
}
