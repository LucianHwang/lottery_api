package com.lottomate.batch;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 전국 판매점을 바로 수집한다. 처음 한 번, 또는 매달 하는 수집을 놓쳤을 때 아래처럼 켜서 실행한다. 30분 넘게 걸린다.
 *
 * <pre>./gradlew bootRun --args='--app.store-backfill.enabled=true'</pre>
 */
@Component
@ConditionalOnProperty("app.store-backfill.enabled")
class StoreBackfillRunner implements ApplicationRunner {

    private final StoreBatchService storeBatchService;

    StoreBackfillRunner(StoreBatchService storeBatchService) {
        this.storeBatchService = storeBatchService;
    }

    @Override
    public void run(ApplicationArguments args) {
        storeBatchService.collectStores();
    }
}
