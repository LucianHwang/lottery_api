package com.lottomate.batch;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 새로 생기거나 문을 닫은 판매점을 한 달에 한 번 반영한다. 30분 넘게 걸리므로 추첨 결과를 가져오는 시각과 떨어뜨려 둔다. */
@Component
class StoreBatchScheduler {

    private final StoreBatchService storeBatchService;

    StoreBatchScheduler(StoreBatchService storeBatchService) {
        this.storeBatchService = storeBatchService;
    }

    @Scheduled(cron = "0 0 4 1 * *", zone = "Asia/Seoul")
    void collectStores() {
        storeBatchService.collectStores();
    }
}
