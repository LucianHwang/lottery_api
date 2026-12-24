package com.lottomate.batch;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.lottomate.draw.DrawCalendar;
import com.lottomate.draw.DrawCollectService;

/** 이번 주 회차를 저장하고 시도한 이력을 남긴다. */
@Service
public class DrawBatchService {

    private static final Logger log = LoggerFactory.getLogger(DrawBatchService.class);
    private static final BatchJobName JOB = BatchJobName.FETCH_LOTTO_DRAW;

    private final DrawCollectService drawCollectService;
    private final BatchJobHistoryRepository historyRepository;
    private final Clock clock;

    public DrawBatchService(DrawCollectService drawCollectService, BatchJobHistoryRepository historyRepository,
            Clock clock) {
        this.drawCollectService = drawCollectService;
        this.historyRepository = historyRepository;
        this.clock = clock;
    }

    /** 이미 성공한 회차면 외부 API를 부르지 않는다. 실패해도 예외를 던지지 않고 다음 시각의 재시도에 맡긴다. */
    public void collectThisWeek() {
        int drawNo = DrawCalendar.lastDrawNoOn(LocalDate.now(clock));
        if (historyRepository.existsByJobNameAndDrawNoAndStatus(JOB, drawNo, BatchJobStatus.SUCCESS)) {
            return;
        }
        int attemptNo = historyRepository.countByJobNameAndDrawNo(JOB, drawNo) + 1;
        BatchJobHistory history = historyRepository
                .save(BatchJobHistory.start(JOB, drawNo, attemptNo, OffsetDateTime.now(clock)));
        try {
            boolean collected = drawCollectService.collectUpTo(drawNo);
            history.finish(collected ? BatchJobStatus.SUCCESS : BatchJobStatus.SKIPPED, OffsetDateTime.now(clock));
            log.info("{}회 수집 {}번째 시도: {}", drawNo, attemptNo, collected ? "저장함" : "결과가 아직 없음");
        } catch (RuntimeException ex) {
            log.error("{}회 수집 {}번째 시도: 실패", drawNo, attemptNo, ex);
            Throwable cause = ex.getCause() == null ? ex : ex.getCause();
            history.fail(cause.toString(), OffsetDateTime.now(clock));
        }
        historyRepository.save(history);
    }
}
