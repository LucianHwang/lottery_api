package com.lottomate.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.common.external.DhlotteryProperties;
import com.lottomate.draw.DrawService;
import com.lottomate.draw.WinnerCounts;
import com.lottomate.store.external.FetchedWinningStore;
import com.lottomate.store.external.WinningStoreApiClient;

class WinningStoreCollectServiceTest {

    private static final List<FetchedWinningStore> COMPLETE = List.of(win(1), win(2), win(2));

    private final WinningStoreApiClient client = mock(WinningStoreApiClient.class);
    private final WinningStoreService winningStoreService = mock(WinningStoreService.class);
    private final DrawService drawService = mock(DrawService.class);
    private final WinningStoreCollectService service = new WinningStoreCollectService(client, winningStoreService,
            drawService, new DhlotteryProperties("https://lotto.test", Duration.ZERO));

    @BeforeEach
    void threeDrawsWithOneFirstAndTwoSecondWinners() {
        WinnerCounts winners = new WinnerCounts(1, 2, 3000);
        given(drawService.findWinnerCounts(262, 1256)).willReturn(Map.of(1254, winners, 1255, winners, 1256, winners));
    }

    @Test
    @DisplayName("당첨점이 없는 회차만 최근 회차부터 채운다")
    void fillsMissingDrawsFromLatest() {
        given(winningStoreService.findDrawNosWithStores(any())).willReturn(Set.of(1255));
        given(client.fetch(anyInt())).willReturn(COMPLETE);

        assertThat(service.collectUpTo(1256)).isTrue();

        InOrder order = inOrder(winningStoreService);
        order.verify(winningStoreService).replaceAll(1256, COMPLETE);
        order.verify(winningStoreService).replaceAll(1254, COMPLETE);
        verify(client, never()).fetch(1255);
    }

    @Test
    @DisplayName("건수가 당첨자 수보다 적으면 아직 다 올라오지 않은 것으로 보고 저장하지 않는다")
    void doesNotSaveIncompleteList() {
        given(winningStoreService.findDrawNosWithStores(any())).willReturn(Set.of(1254, 1255));
        given(client.fetch(1256)).willReturn(List.of(win(1), win(2)));

        assertThat(service.collectUpTo(1256)).isFalse();
        verify(winningStoreService, never()).replaceAll(anyInt(), any());
    }

    @Test
    @DisplayName("동행복권 목록에 원래 빠진 당첨점이 있는 572회는 있는 것만 저장한다")
    void savesKnownIncompleteDraw() {
        List<FetchedWinningStore> incomplete = List.of(win(1), win(2));
        given(drawService.findWinnerCounts(262, 572)).willReturn(Map.of(572, new WinnerCounts(1, 2, 3000)));
        given(winningStoreService.findDrawNosWithStores(any())).willReturn(Set.of());
        given(client.fetch(572)).willReturn(incomplete);

        assertThat(service.collectUpTo(572)).isTrue();
        verify(winningStoreService).replaceAll(572, incomplete);
    }

    @Test
    @DisplayName("이미 모두 저장돼 있으면 외부 API를 부르지 않는다")
    void doesNothingWhenAllStored() {
        given(winningStoreService.findDrawNosWithStores(any())).willReturn(Set.of(1254, 1255, 1256));

        assertThat(service.collectUpTo(1256)).isTrue();
        verifyNoInteractions(client);
    }

    @Test
    @DisplayName("도중에 실패하면 멈추고, 먼저 저장한 회차는 남는다")
    void stopsOnFailure() {
        given(winningStoreService.findDrawNosWithStores(any())).willReturn(Set.of());
        given(client.fetch(1256)).willReturn(COMPLETE);
        given(client.fetch(1255)).willThrow(new BusinessException(ErrorCode.STORE_EXTERNAL_API_FAILED));

        assertThatThrownBy(() -> service.collectUpTo(1256)).isInstanceOf(BusinessException.class);
        verify(winningStoreService).replaceAll(1256, COMPLETE);
        verify(client, never()).fetch(1254);
    }

    private static FetchedWinningStore win(int rank) {
        return new FetchedWinningStore("100", "판매점", null, "서울", "서울 중구 1", BigDecimal.ONE, BigDecimal.ONE,
                rank, "Q", "자동", "{}");
    }
}
