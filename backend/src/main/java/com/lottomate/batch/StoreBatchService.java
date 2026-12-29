package com.lottomate.batch;

import java.time.Clock;
import java.time.OffsetDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.lottomate.store.LotteryStoreCollectService;

/** 전국 판매점을 수집하고 이력을 남긴다. */
@Service
public class StoreBatchService {

    private static final Logger log = LoggerFactory.getLogger(StoreBatchService.class);

    private final LotteryStoreCollectService lotteryStoreCollectService;
    private final BatchJobHistoryRepository historyRepository;
    private final Clock clock;

    public StoreBatchService(LotteryStoreCollectService lotteryStoreCollectService,
            BatchJobHistoryRepository historyRepository, Clock clock) {
        this.lotteryStoreCollectService = lotteryStoreCollectService;
        this.historyRepository = historyRepository;
        this.clock = clock;
    }

    /** 실패해도 예외를 던지지 않는다. 예전 목록이 그대로 남으므로 다음 달에 다시 받아도 된다. */
    public void collectStores() {
        BatchJobHistory history = historyRepository.save(
                BatchJobHistory.start(BatchJobName.FETCH_LOTTERY_STORES, null, 1, OffsetDateTime.now(clock)));
        try {
            lotteryStoreCollectService.collectAll();
            history.finish(BatchJobStatus.SUCCESS, OffsetDateTime.now(clock));
        } catch (RuntimeException ex) {
            log.error("전국 판매점 수집 실패", ex);
            Throwable cause = ex.getCause() == null ? ex : ex.getCause();
            history.fail(cause.toString(), OffsetDateTime.now(clock));
        }
        historyRepository.save(history);
    }
}
