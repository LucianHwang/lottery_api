package com.lottomate.store;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lottomate.store.external.FetchedStore;

@Service
@Transactional(readOnly = true)
public class LotteryStoreService {

    private final LotteryStoreRepository lotteryStoreRepository;

    public LotteryStoreService(LotteryStoreRepository lotteryStoreRepository) {
        this.lotteryStoreRepository = lotteryStoreRepository;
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
