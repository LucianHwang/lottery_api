package com.lottomate.batch;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 토요일 추첨 결과를 가져오는 시각. 결과가 언제 올라오는지 일정하지 않아 저장할 때까지 여러 번 시도한다. */
@Component
class DrawBatchScheduler {

    private static final String KOREA = "Asia/Seoul";

    private final DrawBatchService drawBatchService;

    DrawBatchScheduler(DrawBatchService drawBatchService) {
        this.drawBatchService = drawBatchService;
    }

    @Scheduled(cron = "0 55 20 * * SAT", zone = KOREA)
    @Scheduled(cron = "0 0,5,10,30 21 * * SAT", zone = KOREA)
    @Scheduled(cron = "0 0,30 22,23 * * SAT", zone = KOREA)
    @Scheduled(cron = "0 0 9 * * SUN", zone = KOREA)
    void collectThisWeek() {
        drawBatchService.collectThisWeek();
    }
}
