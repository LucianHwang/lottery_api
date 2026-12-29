package com.lottomate.store;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.lottomate.common.external.DhlotteryProperties;
import com.lottomate.draw.DrawService;
import com.lottomate.draw.WinnerCounts;
import com.lottomate.store.external.FetchedWinningStore;
import com.lottomate.store.external.WinningStoreApiClient;

/** 외부 API에서 당첨점을 가져와 저장한다. 한 회차씩 저장하므로 중간에 끊겨도 다음 실행 때 남은 회차부터 이어진다. */
@Service
public class WinningStoreCollectService {

    /** 당첨점을 저장하는 첫 회차. 동행복권이 262회부터 알려준다(docs/decisions.md). */
    static final int FIRST_DRAW_NO = 262;

    /** 동행복권 목록에 당첨점이 빠져 있어 건수가 맞지 않는 회차. 572회 2등은 53명인데 52건만 온다. 있는 것만 저장한다. */
    private static final Set<Integer> INCOMPLETE_DRAW_NOS = Set.of(572);

    private static final Logger log = LoggerFactory.getLogger(WinningStoreCollectService.class);

    private final WinningStoreApiClient winningStoreApiClient;
    private final WinningStoreService winningStoreService;
    private final DrawService drawService;
    private final Duration requestInterval;

    public WinningStoreCollectService(WinningStoreApiClient winningStoreApiClient,
            WinningStoreService winningStoreService, DrawService drawService, DhlotteryProperties properties) {
        this.winningStoreApiClient = winningStoreApiClient;
        this.winningStoreService = winningStoreService;
        this.drawService = drawService;
        this.requestInterval = properties.requestInterval();
    }

    /**
     * {@code targetDrawNo}회부터 262회까지 거슬러 가며 당첨점이 없는 회차를 채운다. 회차 결과가 저장된 회차만 대상이다.
     *
     * @return {@code targetDrawNo}회의 당첨점이 저장돼 있으면 true, 아직 다 올라오지 않았으면 false
     */
    public boolean collectUpTo(int targetDrawNo) {
        Map<Integer, WinnerCounts> draws = drawService.findWinnerCounts(FIRST_DRAW_NO, targetDrawNo);
        Set<Integer> stored = winningStoreService.findDrawNosWithStores(draws.keySet());
        List<Integer> missing = draws.keySet().stream()
                .filter(drawNo -> !stored.contains(drawNo))
                .sorted(Comparator.reverseOrder())
                .toList();

        boolean targetStored = stored.contains(targetDrawNo);
        for (int i = 0; i < missing.size(); i++) {
            if (i > 0) {
                pause();
            }
            int drawNo = missing.get(i);
            boolean saved = collect(drawNo, draws.get(drawNo));
            targetStored |= saved && drawNo == targetDrawNo;
        }
        return targetStored;
    }

    /** 추첨 직후 일부만 올라온 목록을 저장하지 않도록, 당첨 건수가 당첨자 수와 같을 때만 저장한다. 원래 빠져 있는 회차는 예외다. */
    private boolean collect(int drawNo, WinnerCounts winners) {
        List<FetchedWinningStore> fetched = winningStoreApiClient.fetch(drawNo);
        long rank1 = fetched.stream().filter(store -> store.rank() == 1).count();
        long rank2 = fetched.stream().filter(store -> store.rank() == 2).count();
        boolean complete = rank1 == winners.rank1() && rank2 == winners.rank2();
        boolean knownIncomplete = INCOMPLETE_DRAW_NOS.contains(drawNo) && !fetched.isEmpty();
        if (!complete && !knownIncomplete) {
            log.warn("{}회 당첨점을 저장하지 않았다. 1등 {}건(당첨자 {}명), 2등 {}건(당첨자 {}명)", drawNo,
                    rank1, winners.rank1(), rank2, winners.rank2());
            return false;
        }
        winningStoreService.replaceAll(drawNo, fetched);
        log.info("{}회 당첨점을 저장했다. 1등 {}건, 2등 {}건", drawNo, rank1, rank2);
        return true;
    }

    private void pause() {
        try {
            Thread.sleep(requestInterval.toMillis());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("당첨점 수집이 중단됐다.", ex);
        }
    }
}
