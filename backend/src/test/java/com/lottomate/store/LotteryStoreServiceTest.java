package com.lottomate.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.lottomate.store.external.FetchedStore;

class LotteryStoreServiceTest {

    private final LotteryStoreRepository repository = mock(LotteryStoreRepository.class);
    private final LotteryStoreService service = new LotteryStoreService(repository);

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

    private static FetchedStore fetched(String sourceStoreId, String address) {
        return new FetchedStore(sourceStoreId, "판매점", null, "서울", "명동", address, BigDecimal.ONE, BigDecimal.ONE);
    }
}
