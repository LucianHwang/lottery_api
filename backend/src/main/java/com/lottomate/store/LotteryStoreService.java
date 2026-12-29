package com.lottomate.store;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lottomate.common.api.PageResponse;
import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.store.dto.StoreDetailResponse;
import com.lottomate.store.dto.StoreResponse;
import com.lottomate.store.external.FetchedStore;

@Service
@Transactional(readOnly = true)
public class LotteryStoreService {

    /** 위도 1도의 거리(m). 실제 약 111,195m보다 작게 잡아, 먼저 거르는 범위가 반경보다 조금 넓게 한다. */
    private static final double METERS_PER_DEGREE = 110_000;

    private final LotteryStoreRepository lotteryStoreRepository;
    private final WinningStoreRepository winningStoreRepository;

    public LotteryStoreService(LotteryStoreRepository lotteryStoreRepository,
            WinningStoreRepository winningStoreRepository) {
        this.lotteryStoreRepository = lotteryStoreRepository;
        this.winningStoreRepository = winningStoreRepository;
    }

    /** @param radius 반경(m) */
    public List<StoreResponse> getNearby(double lat, double lng, int radius) {
        double latRange = radius / METERS_PER_DEGREE;
        // 경도 1도의 거리는 북쪽으로 갈수록 짧아진다. 극지방에서 0으로 나누지 않게 한다.
        double lngRange = latRange / Math.max(Math.cos(Math.toRadians(lat)), 0.01);
        return lotteryStoreRepository.findNearby(lat, lng, radius, latRange, lngRange).stream()
                .map(StoreResponse::from)
                .toList();
    }

    public PageResponse<StoreResponse> search(String keyword, int page, int size) {
        return PageResponse.from(lotteryStoreRepository
                .search(StoreKeyword.toPatterns(keyword), PageRequest.of(page, size))
                .map(StoreResponse::from));
    }

    /** 당첨점 목록에서 넘어올 수 있으므로 판매가 끝난 판매점도 보여준다. 인터넷 판매는 실제 점포가 아니라 제외한다. */
    public StoreDetailResponse getStore(long storeId) {
        LotteryStore store = lotteryStoreRepository.findById(storeId)
                .filter(found -> !found.isOnline())
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        return StoreDetailResponse.of(store,
                winningStoreRepository.findByStoreIdOrderByDrawNoDescWinningRankAsc(storeId),
                winningStoreRepository.findFirstDrawNo().orElse(null));
    }

    /**
     * 지금 로또를 파는 판매점을 저장한다. 이미 있는 판매점은 고치고, 목록에 없는 판매점은 판매가 끝난 것으로 바꾼다.
     * 당첨 기록이 판매점을 가리키므로 지우지는 않는다.
     *
     * @param fetchedStores 판매점 ID가 겹치지 않는 전국 목록
     */
    @Transactional
    public void replaceActiveStores(Collection<FetchedStore> fetchedStores) {
        Map<String, LotteryStore> stores = lotteryStoreRepository.findAll().stream()
                .collect(Collectors.toMap(LotteryStore::getSourceStoreId, Function.identity()));
        Set<String> closedIds = new HashSet<>(stores.keySet());
        for (FetchedStore fetched : fetchedStores) {
            closedIds.remove(fetched.sourceStoreId());
            stores.computeIfAbsent(fetched.sourceStoreId(), LotteryStore::new).activate(fetched);
        }
        closedIds.forEach(sourceId -> stores.get(sourceId).deactivate());
        lotteryStoreRepository.saveAll(stores.values());
    }
}
