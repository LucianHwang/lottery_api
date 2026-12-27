package com.lottomate.batch;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.lottomate.draw.DrawCollectService;
import com.lottomate.draw.DrawService;
import com.lottomate.lottonumber.MemberLottoResultService;
import com.lottomate.store.WinningStoreCollectService;

/**
 * 회차는 1000회부터, 당첨점은 1100회부터 최신 회차까지 채운다. 필요할 때만 아래처럼 켜서 실행한다.
 * 당첨점은 회차마다 한 번씩 천천히 호출하므로 처음에는 몇 분 걸리고, 다시 실행하면 빠진 회차만 채운다.
 *
 * <pre>./gradlew bootRun --args='--app.draw-backfill.enabled=true'</pre>
 */
@Component
@ConditionalOnProperty("app.draw-backfill.enabled")
class DrawBackfillRunner implements ApplicationRunner {

    private final DrawCollectService drawCollectService;
    private final DrawService drawService;
    private final MemberLottoResultService resultService;
    private final WinningStoreCollectService winningStoreCollectService;

    DrawBackfillRunner(DrawCollectService drawCollectService, DrawService drawService,
            MemberLottoResultService resultService, WinningStoreCollectService winningStoreCollectService) {
        this.drawCollectService = drawCollectService;
        this.drawService = drawService;
        this.resultService = resultService;
        this.winningStoreCollectService = winningStoreCollectService;
    }

    @Override
    public void run(ApplicationArguments args) {
        drawCollectService.collectAll();
        resultService.checkAll();
        drawService.findLatestDrawNo().ifPresent(winningStoreCollectService::collectUpTo);
    }
}
