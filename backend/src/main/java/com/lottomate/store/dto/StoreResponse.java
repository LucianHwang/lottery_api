package com.lottomate.store.dto;

import com.lottomate.store.StoreSummary;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record StoreResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) long storeId,
        @Schema(requiredMode = RequiredMode.REQUIRED) String storeName,
        @Schema(requiredMode = RequiredMode.REQUIRED) String address,
        @Schema(requiredMode = RequiredMode.REQUIRED) double latitude,
        @Schema(requiredMode = RequiredMode.REQUIRED) double longitude,
        @Schema(description = "기준 위치부터의 거리(m). 검색 결과에는 없다.") Integer distanceMeters,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "저장된 회차의 1등 당첨 건수") long firstWinCount,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "저장된 회차의 2등 당첨 건수") long secondWinCount,
        @Schema(description = "가장 최근에 1등이나 2등이 나온 회차. 없으면 null") Integer lastWinDrawNo) {

    public static StoreResponse from(StoreSummary store) {
        return new StoreResponse(store.getStoreId(), store.getStoreName(), store.getAddress(),
                store.getLatitude().doubleValue(), store.getLongitude().doubleValue(),
                store.getDistance() == null ? null : (int) Math.round(store.getDistance()),
                store.getFirstWinCount(), store.getSecondWinCount(), store.getLastWinDrawNo());
    }
}
