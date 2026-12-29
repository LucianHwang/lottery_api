package com.lottomate.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.common.external.DhlotteryProperties;
import com.lottomate.store.external.FetchedStore;
import com.lottomate.store.external.StoreApiClient;
import com.lottomate.store.external.StorePage;

class LotteryStoreCollectServiceTest {

    private static final BusinessException FAILURE = new BusinessException(ErrorCode.STORE_EXTERNAL_API_FAILED);

    private final StoreApiClient client = mock(StoreApiClient.class);
    private final LotteryStoreService lotteryStoreService = mock(LotteryStoreService.class);
    private final LotteryStoreCollectService service = new LotteryStoreCollectService(client, lotteryStoreService,
            new DhlotteryProperties("https://lotto.test", Duration.ZERO));

    @Test
    @DisplayName("전체 개수만큼 받을 때까지 페이지를 넘기고 한 번에 저장한다")
    void collectsAllPages() {
        given(client.fetchPage(1)).willReturn(page(3, "1", "2"));
        given(client.fetchPage(2)).willReturn(page(3, "3"));

        assertThat(service.collectAll()).isEqualTo(3);

        verify(lotteryStoreService).replaceActiveStores(argThat(stores -> stores.size() == 3));
        verify(client, never()).fetchPage(3);
    }

    @Test
    @DisplayName("겹치는 판매점을 빼고 전체 개수보다 적으면 저장하지 않는다")
    void doesNotSaveIncompleteList() {
        given(client.fetchPage(1)).willReturn(page(3, "1", "2"));
        given(client.fetchPage(2)).willReturn(page(3, "2"));
        given(client.fetchPage(3)).willReturn(page(3));

        assertThatThrownBy(service::collectAll).isInstanceOf(BusinessException.class);
        verify(lotteryStoreService, never()).replaceActiveStores(any());
    }

    @Test
    @DisplayName("지역이 없는 인터넷 판매 항목은 개수에는 넣고 저장할 때 뺀다")
    void skipsNonPhysicalStores() {
        List<FetchedStore> stores = new ArrayList<>(page(11, "1", "2", "3", "4", "5", "6", "7", "8", "9", "10").stores());
        stores.add(withoutRegion("00000000"));
        given(client.fetchPage(1)).willReturn(new StorePage(11, stores));

        assertThat(service.collectAll()).isEqualTo(10);
        verify(lotteryStoreService).replaceActiveStores(argThat(saved -> saved.size() == 10
                && saved.stream().noneMatch(store -> store.sourceStoreId().equals("00000000"))));
    }

    @Test
    @DisplayName("지역이 없는 판매점이 많으면 응답 형식이 바뀐 것으로 보고 저장하지 않는다")
    void doesNotSaveWhenManyStoresLackRegion() {
        given(client.fetchPage(1)).willReturn(new StorePage(2, List.of(withoutRegion("1"), withoutRegion("2"))));

        assertThatThrownBy(service::collectAll).isInstanceOf(BusinessException.class);
        verify(lotteryStoreService, never()).replaceActiveStores(any());
    }

    @Test
    @DisplayName("한 페이지를 받지 못하면 그 페이지부터 다시 시도한다")
    void retriesFailedPage() {
        given(client.fetchPage(1)).willReturn(page(2, "1"));
        given(client.fetchPage(2)).willThrow(FAILURE).willReturn(page(2, "2"));

        assertThat(service.collectAll()).isEqualTo(2);
        verify(client, times(1)).fetchPage(1);
    }

    @Test
    @DisplayName("계속 실패하면 그만두고 저장하지 않는다")
    void givesUpAfterMaxAttempts() {
        given(client.fetchPage(anyInt())).willThrow(FAILURE);

        assertThatThrownBy(service::collectAll).isSameAs(FAILURE);
        verify(client, times(LotteryStoreCollectService.MAX_ATTEMPTS)).fetchPage(1);
        verify(lotteryStoreService, never()).replaceActiveStores(any());
    }

    private static FetchedStore withoutRegion(String id) {
        return new FetchedStore(id, "인쇄복권-인터넷", null, null, null, "동행복권(dhlottery.co.kr)", BigDecimal.ONE,
                BigDecimal.ONE);
    }

    private static StorePage page(int total, String... ids) {
        List<FetchedStore> stores = Stream.of(ids)
                .map(id -> new FetchedStore(id, "판매점", null, "서울", "명동", "서울 중구 1", BigDecimal.ONE, BigDecimal.ONE))
                .toList();
        return new StorePage(total, stores);
    }
}
