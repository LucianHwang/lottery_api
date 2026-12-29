package com.lottomate.store;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.common.external.DhlotteryProperties;
import com.lottomate.store.external.FetchedStore;
import com.lottomate.store.external.StoreApiClient;
import com.lottomate.store.external.StorePage;

/** 로또를 파는 전국 판매점을 가져와 저장한다. 약 900페이지를 천천히 받으므로 30분 넘게 걸린다. */
@Service
public class LotteryStoreCollectService {

    /** 한 페이지를 받아 보는 횟수. 30분 동안 한 번 끊겼다고 처음부터 다시 받지 않기 위함이다. */
    static final int MAX_ATTEMPTS = 4;

    /** 실패하면 평소 쉬는 시간의 몇 배를 쉬는지. 시도할 때마다 이만큼씩 늘린다. */
    private static final int RETRY_PAUSE_FACTOR = 15;

    private static final Logger log = LoggerFactory.getLogger(LotteryStoreCollectService.class);

    private final StoreApiClient storeApiClient;
    private final LotteryStoreService lotteryStoreService;
    private final Duration requestInterval;

    public LotteryStoreCollectService(StoreApiClient storeApiClient, LotteryStoreService lotteryStoreService,
            DhlotteryProperties properties) {
        this.storeApiClient = storeApiClient;
        this.lotteryStoreService = lotteryStoreService;
        this.requestInterval = properties.requestInterval();
    }

    /**
     * 모든 페이지를 받은 다음 한 번에 저장한다. 일부만 받은 목록으로 저장하면 빠진 판매점이 판매가 끝난 것으로 바뀌므로,
     * 받은 판매점이 전체 개수보다 적으면 저장하지 않는다. 실제 점포가 아닌 항목은 뺀다.
     *
     * @return 저장한 판매점 수
     */
    public int collectAll() {
        Map<String, FetchedStore> stores = new LinkedHashMap<>();
        int total;
        int pageNo = 1;
        while (true) {
            StorePage page = fetchPage(pageNo);
            total = page.total();
            page.stores().forEach(store -> stores.put(store.sourceStoreId(), store));
            if (page.stores().isEmpty() || stores.size() >= total) {
                break;
            }
            if (pageNo % 100 == 0) {
                log.info("전국 판매점 {}곳 중 {}곳을 받았다.", total, stores.size());
            }
            pageNo++;
            pause(requestInterval);
        }
        if (stores.isEmpty() || stores.size() < total) {
            log.warn("전국 판매점을 저장하지 않았다. 전체 {}곳 중 {}곳만 받았다.", total, stores.size());
            throw new BusinessException(ErrorCode.STORE_EXTERNAL_API_FAILED);
        }
        List<FetchedStore> physicalStores = stores.values().stream().filter(FetchedStore::isPhysicalStore).toList();
        int skipped = stores.size() - physicalStores.size();
        if (skipped > stores.size() / 10) {
            // 응답의 필드 이름이 바뀐 것일 수 있다. 그대로 저장하면 판매점이 모두 지도에서 사라진다.
            log.warn("전국 판매점을 저장하지 않았다. {}곳 중 {}곳에 이름이나 지역, 주소가 없다.", stores.size(), skipped);
            throw new BusinessException(ErrorCode.STORE_EXTERNAL_API_FAILED);
        }
        lotteryStoreService.replaceActiveStores(physicalStores);
        log.info("전국 판매점 {}곳을 저장했다. 실제 점포가 아닌 {}건은 뺐다.", physicalStores.size(), skipped);
        return physicalStores.size();
    }

    private StorePage fetchPage(int pageNo) {
        for (int attempt = 1;; attempt++) {
            try {
                return storeApiClient.fetchPage(pageNo);
            } catch (BusinessException ex) {
                if (attempt == MAX_ATTEMPTS) {
                    throw ex;
                }
                log.warn("전국 판매점 {}페이지를 받지 못해 다시 시도한다. ({}번째)", pageNo, attempt);
                pause(requestInterval.multipliedBy((long) RETRY_PAUSE_FACTOR * attempt));
            }
        }
    }

    private static void pause(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("전국 판매점 수집이 중단됐다.", ex);
        }
    }
}
