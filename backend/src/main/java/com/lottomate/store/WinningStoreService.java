package com.lottomate.store;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lottomate.store.dto.WinningStoreResponse;
import com.lottomate.store.external.FetchedWinningStore;

@Service
@Transactional(readOnly = true)
public class WinningStoreService {

    private final WinningStoreRepository winningStoreRepository;
    private final LotteryStoreRepository lotteryStoreRepository;

    public WinningStoreService(WinningStoreRepository winningStoreRepository,
            LotteryStoreRepository lotteryStoreRepository) {
        this.winningStoreRepository = winningStoreRepository;
        this.lotteryStoreRepository = lotteryStoreRepository;
    }

    /** 한 회차의 1등과 2등 당첨점. 같은 등수의 같은 판매점은 구매 방식이 달라도 한 줄로 합친다. */
    public List<WinningStoreResponse> getWinningStores(int drawNo) {
        return winningStoreRepository.findWithStoreByDrawNo(drawNo).stream()
                .collect(Collectors.groupingBy(win -> List.of(win.getWinningRank(), win.getStore().getId()),
                        LinkedHashMap::new, Collectors.toList()))
                .values().stream()
                .map(WinningStoreResponse::from)
                .toList();
    }

    /** 주어진 회차 중 당첨점이 저장된 회차 */
    public Set<Integer> findDrawNosWithStores(Collection<Integer> drawNos) {
        return winningStoreRepository.findDrawNosWithStores(drawNos);
    }

    /** 한 회차의 당첨점을 저장한다. 이미 있으면 지우고 새로 넣으므로 다시 수집해도 건수가 늘지 않는다. */
    @Transactional
    public void replaceAll(int drawNo, List<FetchedWinningStore> fetchedStores) {
        winningStoreRepository.deleteByDrawNo(drawNo);
        Map<String, LotteryStore> stores = saveStores(drawNo, fetchedStores);
        winningStoreRepository.saveAll(fetchedStores.stream()
                .collect(Collectors.groupingBy(
                        fetched -> List.of(fetched.sourceStoreId(), fetched.rank(), fetched.selectionType()),
                        LinkedHashMap::new, Collectors.toList()))
                .values().stream()
                .map(wins -> new WinningStore(drawNo, stores.get(wins.get(0).sourceStoreId()), wins))
                .toList());
    }

    /** 폐점한 판매점은 회차마다 당첨 당시 주소가 다르다. 예전 회차를 나중에 채워도 가장 최근 회차의 정보가 남게 한다. */
    private Map<String, LotteryStore> saveStores(int drawNo, List<FetchedWinningStore> fetchedStores) {
        Set<String> sourceIds = fetchedStores.stream()
                .map(FetchedWinningStore::sourceStoreId)
                .collect(Collectors.toSet());
        Map<String, LotteryStore> stores = lotteryStoreRepository.findBySourceStoreIdIn(sourceIds).stream()
                .collect(Collectors.toMap(LotteryStore::getSourceStoreId, Function.identity()));
        Set<String> wonLater = winningStoreRepository.findSourceStoreIdsWonAfter(sourceIds, drawNo);
        fetchedStores.stream()
                .filter(fetched -> !wonLater.contains(fetched.sourceStoreId()))
                .forEach(fetched -> stores
                        .computeIfAbsent(fetched.sourceStoreId(), LotteryStore::new)
                        .update(fetched));
        lotteryStoreRepository.saveAll(stores.values());
        return stores;
    }
}
