package com.lottomate.batch;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.function.BooleanSupplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.lottomate.draw.DrawCalendar;
import com.lottomate.draw.DrawCollectService;
import com.lottomate.lottonumber.MemberLottoResultService;
import com.lottomate.store.WinningStoreCollectService;

/** 이번 주 회차를 저장하고, 회원의 당첨 결과를 계산하고, 당첨점을 저장한다. 시도한 이력을 남긴다. */
@Service
public class DrawBatchService {

    private static final Logger log = LoggerFactory.getLogger(DrawBatchService.class);

    private final DrawCollectService drawCollectService;
    private final MemberLottoResultService resultService;
    private final WinningStoreCollectService winningStoreCollectService;
    private final BatchJobHistoryRepository historyRepository;
    private final Clock clock;

    public DrawBatchService(DrawCollectService drawCollectService, MemberLottoResultService resultService,
            WinningStoreCollectService winningStoreCollectService, BatchJobHistoryRepository historyRepository,
            Clock clock) {
        this.drawCollectService = drawCollectService;
        this.resultService = resultService;
        this.winningStoreCollectService = winningStoreCollectService;
        this.historyRepository = historyRepository;
        this.clock = clock;
    }

    /** 회차 결과가 저장된 뒤에만 나머지를 진행한다. 이미 끝난 작업은 건너뛰므로, 당첨점만 늦게 올라오면 다음 시각에 당첨점만 다시 시도한다. */
    public void collectThisWeek() {
        int drawNo = DrawCalendar.lastDrawNoOn(LocalDate.now(clock));
        if (run(BatchJobName.FETCH_LOTTO_DRAW, drawNo, () -> drawCollectService.collectUpTo(drawNo))) {
            run(BatchJobName.CHECK_USER_LOTTO_RESULT, drawNo, () -> {
                resultService.checkAll();
                return true;
            });
            run(BatchJobName.FETCH_WINNING_STORES, drawNo, () -> winningStoreCollectService.collectUpTo(drawNo));
        }
    }

    /**
     * 이미 성공한 작업이면 외부 API를 부르지 않는다. 실패해도 예외를 던지지 않고 다음 시각의 재시도에 맡긴다.
     *
     * @param task 저장했으면 true, 아직 올라온 결과가 없으면 false를 돌려주는 작업
     * @return 이번에 저장했거나 이미 저장돼 있으면 true
     */
    private boolean run(BatchJobName job, int drawNo, BooleanSupplier task) {
        if (historyRepository.existsByJobNameAndDrawNoAndStatus(job, drawNo, BatchJobStatus.SUCCESS)) {
            return true;
        }
        int attemptNo = historyRepository.countByJobNameAndDrawNo(job, drawNo) + 1;
        BatchJobHistory history = historyRepository
                .save(BatchJobHistory.start(job, drawNo, attemptNo, OffsetDateTime.now(clock)));
        try {
            boolean collected = task.getAsBoolean();
            history.finish(collected ? BatchJobStatus.SUCCESS : BatchJobStatus.SKIPPED, OffsetDateTime.now(clock));
            log.info("{} {}회 {}번째 시도: {}", job, drawNo, attemptNo, collected ? "저장함" : "결과가 아직 없음");
        } catch (RuntimeException ex) {
            log.error("{} {}회 {}번째 시도: 실패", job, drawNo, attemptNo, ex);
            Throwable cause = ex.getCause() == null ? ex : ex.getCause();
            history.fail(cause.toString(), OffsetDateTime.now(clock));
        }
        historyRepository.save(history);
        return history.getStatus() == BatchJobStatus.SUCCESS;
    }
}
