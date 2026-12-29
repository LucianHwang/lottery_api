package com.lottomate.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.store.LotteryStoreCollectService;

class StoreBatchServiceTest {

    private final LotteryStoreCollectService collectService = mock(LotteryStoreCollectService.class);
    private final BatchJobHistoryRepository historyRepository = mock(BatchJobHistoryRepository.class);
    private final StoreBatchService service = new StoreBatchService(collectService, historyRepository,
            Clock.fixed(Instant.parse("2026-12-31T19:00:00Z"), ZoneId.of("Asia/Seoul")));

    @BeforeEach
    void returnSavedHistory() {
        given(historyRepository.save(any())).will(returnsFirstArg());
    }

    @Test
    @DisplayName("수집하면 회차 없이 성공 이력을 남긴다")
    void recordsSuccess() {
        service.collectStores();

        BatchJobHistory history = savedHistory();
        assertThat(history.getJobName()).isEqualTo(BatchJobName.FETCH_LOTTERY_STORES);
        assertThat(history.getDrawNo()).isNull();
        assertThat(history.getStatus()).isEqualTo(BatchJobStatus.SUCCESS);
        assertThat(history.getFinishedAt()).isNotNull();
    }

    @Test
    @DisplayName("실패해도 예외를 던지지 않고 실패 이력을 남긴다")
    void recordsFailure() {
        given(collectService.collectAll()).willThrow(new BusinessException(ErrorCode.STORE_EXTERNAL_API_FAILED));

        service.collectStores();

        assertThat(savedHistory().getStatus()).isEqualTo(BatchJobStatus.FAILED);
        assertThat(savedHistory().getErrorMessage()).isNotBlank();
    }

    private BatchJobHistory savedHistory() {
        ArgumentCaptor<BatchJobHistory> history = ArgumentCaptor.forClass(BatchJobHistory.class);
        verify(historyRepository, times(2)).save(history.capture());
        return history.getValue();
    }
}
