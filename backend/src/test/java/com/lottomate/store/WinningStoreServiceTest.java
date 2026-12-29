package com.lottomate.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;

import com.lottomate.store.dto.WinningStoreResponse;
import com.lottomate.store.dto.WinningStoreResponse.Win;
import com.lottomate.store.external.FetchedWinningStore;

class WinningStoreServiceTest {

    private final WinningStoreRepository winningStoreRepository = mock(WinningStoreRepository.class);
    private final LotteryStoreRepository lotteryStoreRepository = mock(LotteryStoreRepository.class);
    private final WinningStoreService service = new WinningStoreService(winningStoreRepository, lotteryStoreRepository);

    @Test
    @DisplayName("같은 판매점이 같은 등수와 방식으로 여러 번 나오면 건수로 합치고, 이미 있는 판매점은 갱신한다")
    @SuppressWarnings("unchecked")
    void mergesSameWins() {
        LotteryStore stored = new LotteryStore("100");
        given(lotteryStoreRepository.findBySourceStoreIdIn(any())).willReturn(List.of(stored));

        service.replaceAll(1254, List.of(fetched("100", 1, "M"), fetched("100", 1, "M"), fetched("100", 2, "M"),
                fetched("100", 1, "Q"), fetched("200", 1, "M")));

        InOrder order = inOrder(winningStoreRepository);
        ArgumentCaptor<List<WinningStore>> wins = ArgumentCaptor.forClass(List.class);
        order.verify(winningStoreRepository).deleteByDrawNo(1254);
        order.verify(winningStoreRepository).saveAll(wins.capture());
        assertThat(wins.getValue())
                .extracting(win -> win.getStore().getSourceStoreId(), WinningStore::getWinningRank,
                        WinningStore::getSelectionType, WinningStore::getWinCount)
                .containsExactly(
                        tuple("100", 1, SelectionType.MANUAL, 2),
                        tuple("100", 2, SelectionType.MANUAL, 1),
                        tuple("100", 1, SelectionType.AUTO, 1),
                        tuple("200", 1, SelectionType.MANUAL, 1));

        ArgumentCaptor<Collection<LotteryStore>> stores = ArgumentCaptor.forClass(Collection.class);
        verify(lotteryStoreRepository).saveAll(stores.capture());
        assertThat(stores.getValue()).hasSize(2).contains(stored);
        assertThat(stored.getRegion()).isEqualTo("서울");
    }

    @Test
    @DisplayName("뒤 회차의 당첨 기록이 있는 판매점은 예전 회차의 정보로 덮어쓰지 않는다")
    void keepsLatestStoreInfo() {
        LotteryStore stored = new LotteryStore("100");
        stored.update(new FetchedWinningStore("100", "판매점 100", null, "울산", "울산 남구 야음동 828-18",
                BigDecimal.ONE, BigDecimal.ONE, 1, "Q", null, "{}"));
        given(lotteryStoreRepository.findBySourceStoreIdIn(any())).willReturn(List.of(stored));
        given(winningStoreRepository.findSourceStoreIdsWonAfter(Set.of("100"), 262)).willReturn(Set.of("100"));

        service.replaceAll(262, List.of(fetched("100", 1, "Q")));

        assertThat(stored.getAddress()).isEqualTo("울산 남구 야음동 828-18");
    }

    @Test
    @DisplayName("조회할 때 같은 등수의 같은 판매점은 구매 방식이 달라도 한 줄로, 자동부터 보여준다")
    void groupsByRankAndStore() {
        LotteryStore first = store(1L, "100");
        LotteryStore online = store(2L, "51100000");
        given(winningStoreRepository.findWithStoreByDrawNo(1254)).willReturn(List.of(
                new WinningStore(1254, first, List.of(fetched("100", 1, "M"), fetched("100", 1, "M"))),
                new WinningStore(1254, first, List.of(fetched("100", 1, "Q"))),
                new WinningStore(1254, online, List.of(fetched("51100000", 1, "M"))),
                new WinningStore(1254, first, List.of(fetched("100", 2, "Q")))));

        List<WinningStoreResponse> stores = service.getWinningStores(1254);

        assertThat(stores)
                .extracting(WinningStoreResponse::storeId, WinningStoreResponse::rank, WinningStoreResponse::online)
                .containsExactly(tuple(1L, 1, false), tuple(2L, 1, true), tuple(1L, 2, false));
        assertThat(stores.get(0).wins())
                .containsExactly(new Win(SelectionType.AUTO, 1), new Win(SelectionType.MANUAL, 2));
    }

    private static LotteryStore store(Long id, String sourceStoreId) {
        LotteryStore store = new LotteryStore(sourceStoreId);
        store.update(fetched(sourceStoreId, 1, "Q"));
        ReflectionTestUtils.setField(store, "id", id);
        return store;
    }

    private static FetchedWinningStore fetched(String sourceStoreId, int rank, String code) {
        return new FetchedWinningStore(sourceStoreId, "판매점 " + sourceStoreId, null, "서울", "서울 중구 1",
                BigDecimal.ONE, BigDecimal.ONE, rank, code, null, "{}");
    }
}
