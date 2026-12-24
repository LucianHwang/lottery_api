package com.lottomate.batch;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.lottomate.draw.DrawCollectService;

/**
 * 1000회부터 최신 회차까지 채운다. 필요할 때만 아래처럼 켜서 실행한다.
 *
 * <pre>./gradlew bootRun --args='--app.draw-backfill.enabled=true'</pre>
 */
@Component
@ConditionalOnProperty("app.draw-backfill.enabled")
class DrawBackfillRunner implements ApplicationRunner {

    private final DrawCollectService drawCollectService;

    DrawBackfillRunner(DrawCollectService drawCollectService) {
        this.drawCollectService = drawCollectService;
    }

    @Override
    public void run(ApplicationArguments args) {
        drawCollectService.collectAll();
    }
}
