package com.lottomate.store.dto;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import com.lottomate.store.LotteryStore;
import com.lottomate.store.WinningStore;
import com.lottomate.store.dto.WinningStoreResponse.Win;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record StoreDetailResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) long storeId,
        @Schema(requiredMode = RequiredMode.REQUIRED) String storeName,
        @Schema(requiredMode = RequiredMode.REQUIRED) String address,
        @Schema(description = "모르면 null") String phoneNumber,
        @Schema(description = "모르면 null") BigDecimal latitude,
        @Schema(description = "모르면 null") BigDecimal longitude,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "지금 로또를 파는지") boolean active,
        @Schema(requiredMode = RequiredMode.REQUIRED) int firstWinCount,
        @Schema(requiredMode = RequiredMode.REQUIRED) int secondWinCount,
        @Schema(description = "당첨 횟수를 세기 시작한 회차. 저장된 당첨점이 하나도 없으면 null") Integer countedFromDrawNo,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "최근 회차부터, 같은 회차는 1등부터") List<WinHistory> winHistories) {

    @Schema(name = "StoreWinHistory")
    public record WinHistory(
            @Schema(requiredMode = RequiredMode.REQUIRED) int drawNo,
            @Schema(requiredMode = RequiredMode.REQUIRED, description = "1 또는 2") int rank,
            @Schema(requiredMode = RequiredMode.REQUIRED, description = "구매 방식별 당첨 건수") List<Win> wins) {
    }

    /** @param wins 이 판매점의 당첨 기록. 최근 회차부터, 같은 회차는 1등부터 */
    public static StoreDetailResponse of(LotteryStore store, List<WinningStore> wins, Integer countedFromDrawNo) {
        List<WinHistory> histories = wins.stream()
                .collect(Collectors.groupingBy(win -> List.of(win.getDrawNo(), win.getWinningRank()),
                        LinkedHashMap::new, Collectors.toList()))
                .values().stream()
                .map(StoreDetailResponse::toHistory)
                .toList();
        return new StoreDetailResponse(store.getId(), store.getStoreName(), store.getAddress(),
                store.getPhoneNumber(), store.getLatitude(), store.getLongitude(), store.isActive(),
                countWins(wins, 1), countWins(wins, 2), countedFromDrawNo, histories);
    }

    private static WinHistory toHistory(List<WinningStore> wins) {
        return new WinHistory(wins.get(0).getDrawNo(), wins.get(0).getWinningRank(), wins.stream()
                .map(win -> new Win(win.getSelectionType(), win.getWinCount()))
                .sorted(Comparator.comparing(Win::selectionType))
                .toList());
    }

    private static int countWins(List<WinningStore> wins, int rank) {
        return wins.stream().filter(win -> win.getWinningRank() == rank).mapToInt(WinningStore::getWinCount).sum();
    }
}
