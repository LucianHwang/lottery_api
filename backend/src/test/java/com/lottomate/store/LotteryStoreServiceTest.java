package com.lottomate.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.store.dto.StoreDetailResponse;
import com.lottomate.store.dto.StoreDetailResponse.WinHistory;
import com.lottomate.store.dto.WinningStoreResponse.Win;
import com.lottomate.store.external.FetchedStore;
import com.lottomate.store.external.FetchedWinningStore;

class LotteryStoreServiceTest {

    private final LotteryStoreRepository repository = mock(LotteryStoreRepository.class);
    private final WinningStoreRepository winningStoreRepository = mock(WinningStoreRepository.class);
    private final LotteryStoreService service = new LotteryStoreService(repository, winningStoreRepository);

    @Test
    @DisplayName("목록에 있는 판매점은 고치거나 추가하고, 없는 판매점은 지우지 않고 판매가 끝난 것으로 바꾼다")
    @SuppressWarnings("unchecked")
    void replacesActiveStores() {
        LotteryStore kept = new LotteryStore("100");
        LotteryStore closed = new LotteryStore("200");
        closed.activate(fetched("200", "서울 중구 2"));
        given(repository.findAll()).willReturn(List.of(kept, closed));

        service.replaceActiveStores(List.of(fetched("100", "서울 중구 1"), fetched("300", "서울 중구 3")));

        ArgumentCaptor<Collection<LotteryStore>> saved = ArgumentCaptor.forClass(Collection.class);
        verify(repository).saveAll(saved.capture());
        assertThat(saved.getValue())
                .extracting(LotteryStore::getSourceStoreId, LotteryStore::isActive, LotteryStore::getAddress)
                .containsExactlyInAnyOrder(
                        tuple("100", true, "서울 중구 1"),
                        tuple("200", false, "서울 중구 2"),
                        tuple("300", true, "서울 중구 3"));
        assertThat(saved.getValue()).contains(kept, closed);
    }

    @Test
    @DisplayName("상세는 구매 방식이 다른 당첨을 회차와 등수별로 합치고 등수별 횟수를 센다")
    void returnsDetailWithHistories() {
        LotteryStore store = store(7L, "100");
        given(repository.findById(7L)).willReturn(Optional.of(store));
        given(winningStoreRepository.findFirstDrawNo()).willReturn(Optional.of(1100));
        given(winningStoreRepository.findByStoreIdOrderByDrawNoDescWinningRankAsc(7L)).willReturn(List.of(
                win(1254, store, 1, "M", 2), win(1254, store, 1, "Q", 1), win(1254, store, 2, "Q", 1),
                win(1200, store, 2, "Q", 1)));

        StoreDetailResponse detail = service.getStore(7);

        assertThat(detail.active()).isTrue();
        assertThat(detail.firstWinCount()).isEqualTo(3);
        assertThat(detail.secondWinCount()).isEqualTo(2);
        assertThat(detail.countedFromDrawNo()).isEqualTo(1100);
        assertThat(detail.winHistories()).containsExactly(
                new WinHistory(1254, 1, List.of(new Win(SelectionType.AUTO, 1), new Win(SelectionType.MANUAL, 2))),
                new WinHistory(1254, 2, List.of(new Win(SelectionType.AUTO, 1))),
                new WinHistory(1200, 2, List.of(new Win(SelectionType.AUTO, 1))));
    }

    @Test
    @DisplayName("없는 판매점과 인터넷 판매는 STORE_NOT_FOUND로 알린다")
    void rejectsMissingAndOnlineStore() {
        given(repository.findById(1L)).willReturn(Optional.empty());
        given(repository.findById(2L)).willReturn(Optional.of(store(2L, "51100000")));

        for (long storeId : new long[] {1, 2}) {
            assertThatThrownBy(() -> service.getStore(storeId)).isInstanceOfSatisfying(BusinessException.class,
                    ex -> assertThat(ex.errorCode()).isEqualTo(ErrorCode.STORE_NOT_FOUND));
        }
    }

    private static LotteryStore store(Long id, String sourceStoreId) {
        LotteryStore store = new LotteryStore(sourceStoreId);
        store.activate(fetched(sourceStoreId, "서울 중구 1"));
        ReflectionTestUtils.setField(store, "id", id);
        return store;
    }

    private static WinningStore win(int drawNo, LotteryStore store, int rank, String code, int count) {
        FetchedWinningStore fetched = new FetchedWinningStore(store.getSourceStoreId(), "판매점", null, "서울",
                "서울 중구 1", BigDecimal.ONE, BigDecimal.ONE, rank, code, null, "{}");
        return new WinningStore(drawNo, store, Collections.nCopies(count, fetched));
    }

    private static FetchedStore fetched(String sourceStoreId, String address) {
        return new FetchedStore(sourceStoreId, "판매점", null, "서울", "명동", address, BigDecimal.ONE, BigDecimal.ONE);
    }
}
