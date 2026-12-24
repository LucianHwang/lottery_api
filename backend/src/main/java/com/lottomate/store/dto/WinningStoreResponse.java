package com.lottomate.store.dto;

import java.util.Comparator;
import java.util.List;

import com.lottomate.store.SelectionType;
import com.lottomate.store.WinningStore;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record WinningStoreResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) long storeId,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "1 또는 2") int rank,
        @Schema(requiredMode = RequiredMode.REQUIRED) String storeName,
        @Schema(requiredMode = RequiredMode.REQUIRED) String address,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "서울, 경기 등") String region,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "인터넷 판매인지") boolean online,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "구매 방식별 당첨 건수") List<Win> wins) {

    @Schema(name = "WinningStoreWin")
    public record Win(
            @Schema(requiredMode = RequiredMode.REQUIRED) SelectionType selectionType,
            @Schema(requiredMode = RequiredMode.REQUIRED) int count) {
    }

    /** @param wins 등수와 판매점이 같은 기록들. 한 건 이상이어야 한다. */
    public static WinningStoreResponse from(List<WinningStore> wins) {
        WinningStore first = wins.get(0);
        return new WinningStoreResponse(first.getStore().getId(), first.getWinningRank(),
                first.getStoreNameSnapshot(), first.getStoreAddressSnapshot(), first.getStore().getRegion(),
                first.getStore().isOnline(),
                wins.stream()
                        .map(win -> new Win(win.getSelectionType(), win.getWinCount()))
                        .sorted(Comparator.comparing(Win::selectionType))
                        .toList());
    }
}
