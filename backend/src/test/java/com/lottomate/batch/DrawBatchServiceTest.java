package com.lottomate.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.net.ConnectException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.ResourceAccessException;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.DrawCollectService;

class DrawBatchServiceTest {

    private static final BatchJobName JOB = BatchJobName.FETCH_LOTTO_DRAW;

    /** 2026-12-26(토) 20:55, 1256회 추첨일 */
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-26T11:55:00Z"), ZoneId.of("Asia/Seoul"));
    private final DrawCollectService collectService = mock(DrawCollectService.class);
    private final BatchJobHistoryRepository repository = mock(BatchJobHistoryRepository.class);
    private final DrawBatchService service = new DrawBatchService(collectService, repository, clock);

    @BeforeEach
    void returnsSavedHistory() {
        given(repository.save(any())).willAnswer(invocation -> invocation.getArgument(0));
    }

    @ParameterizedTest
    @CsvSource({"true, SUCCESS", "false, SKIPPED"})
    @DisplayName("결과를 저장하면 SUCCESS, 아직 없으면 SKIPPED로 남긴다")
    void recordsResult(boolean collected, BatchJobStatus expected) {
        given(repository.countByJobNameAndDrawNo(JOB, 1256)).willReturn(2);
        given(collectService.collectUpTo(1256)).willReturn(collected);

        service.collectThisWeek();

        BatchJobHistory history = lastSaved();
        assertThat(history.getStatus()).isEqualTo(expected);
        assertThat(history.getAttemptNo()).isEqualTo(3);
        assertThat(history.getFinishedAt()).isNotNull();
    }

    @Test
    @DisplayName("오류가 나면 FAILED와 원인을 남기고 예외를 던지지 않는다")
    void recordsFailure() {
        given(collectService.collectUpTo(1256)).willThrow(new BusinessException(
                ErrorCode.DRAW_EXTERNAL_API_FAILED, new ResourceAccessException("I/O error on GET request", new ConnectException())));

        service.collectThisWeek();

        assertThat(lastSaved().getStatus()).isEqualTo(BatchJobStatus.FAILED);
        assertThat(lastSaved().getErrorMessage()).contains("I/O error on GET request");
    }

    @Test
    @DisplayName("이미 성공한 회차면 아무것도 하지 않는다")
    void doesNothingAfterSuccess() {
        given(repository.existsByJobNameAndDrawNoAndStatus(JOB, 1256, BatchJobStatus.SUCCESS)).willReturn(true);

        service.collectThisWeek();

        verifyNoInteractions(collectService);
        verify(repository, never()).save(any());
    }

    private BatchJobHistory lastSaved() {
        ArgumentCaptor<BatchJobHistory> saved = ArgumentCaptor.forClass(BatchJobHistory.class);
        verify(repository, times(2)).save(saved.capture());
        return saved.getValue();
    }
}
