package com.lottomate.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.net.ConnectException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.ResourceAccessException;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.DrawCollectService;
import com.lottomate.store.WinningStoreCollectService;

class DrawBatchServiceTest {

    private static final BatchJobName DRAW = BatchJobName.FETCH_LOTTO_DRAW;
    private static final BatchJobName STORES = BatchJobName.FETCH_WINNING_STORES;

    /** 2026-12-26(토) 20:55, 1256회 추첨일 */
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-26T11:55:00Z"), ZoneId.of("Asia/Seoul"));
    private final DrawCollectService collectService = mock(DrawCollectService.class);
    private final WinningStoreCollectService storeCollectService = mock(WinningStoreCollectService.class);
    private final BatchJobHistoryRepository repository = mock(BatchJobHistoryRepository.class);
    private final DrawBatchService service = new DrawBatchService(collectService, storeCollectService, repository, clock);

    @BeforeEach
    void returnsSavedHistory() {
        given(repository.save(any())).willAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("회차를 저장하면 이어서 당첨점을 저장하고 각각 SUCCESS로 남긴다")
    void collectsDrawThenStores() {
        given(repository.countByJobNameAndDrawNo(DRAW, 1256)).willReturn(2);
        given(collectService.collectUpTo(1256)).willReturn(true);
        given(storeCollectService.collectUpTo(1256)).willReturn(true);

        service.collectThisWeek();

        assertThat(histories())
                .extracting(BatchJobHistory::getJobName, BatchJobHistory::getStatus, BatchJobHistory::getAttemptNo)
                .containsExactly(tuple(DRAW, BatchJobStatus.SUCCESS, 3), tuple(STORES, BatchJobStatus.SUCCESS, 1));
        assertThat(histories()).allSatisfy(history -> assertThat(history.getFinishedAt()).isNotNull());
    }

    @Test
    @DisplayName("회차 결과가 아직 없으면 SKIPPED로 남기고 당첨점은 찾지 않는다")
    void skipsStoresUntilDrawIsReady() {
        given(collectService.collectUpTo(1256)).willReturn(false);

        service.collectThisWeek();

        assertThat(histories()).extracting(BatchJobHistory::getJobName, BatchJobHistory::getStatus)
                .containsExactly(tuple(DRAW, BatchJobStatus.SKIPPED));
        verifyNoInteractions(storeCollectService);
    }

    @Test
    @DisplayName("회차는 저장했고 당첨점이 아직 없으면 다음 시각에 당첨점만 다시 시도한다")
    void retriesOnlyStores() {
        given(repository.existsByJobNameAndDrawNoAndStatus(DRAW, 1256, BatchJobStatus.SUCCESS)).willReturn(true);
        given(storeCollectService.collectUpTo(1256)).willReturn(false);

        service.collectThisWeek();

        assertThat(histories()).extracting(BatchJobHistory::getJobName, BatchJobHistory::getStatus)
                .containsExactly(tuple(STORES, BatchJobStatus.SKIPPED));
        verifyNoInteractions(collectService);
    }

    @Test
    @DisplayName("오류가 나면 FAILED와 원인을 남기고 예외를 던지지 않는다")
    void recordsFailure() {
        given(collectService.collectUpTo(1256)).willThrow(new BusinessException(
                ErrorCode.DRAW_EXTERNAL_API_FAILED, new ResourceAccessException("I/O error on GET request", new ConnectException())));

        service.collectThisWeek();

        assertThat(histories()).singleElement().satisfies(history -> {
            assertThat(history.getStatus()).isEqualTo(BatchJobStatus.FAILED);
            assertThat(history.getErrorMessage()).contains("I/O error on GET request");
        });
        verifyNoInteractions(storeCollectService);
    }

    @Test
    @DisplayName("둘 다 이미 성공했으면 아무것도 하지 않는다")
    void doesNothingAfterSuccess() {
        given(repository.existsByJobNameAndDrawNoAndStatus(any(), anyInt(), any())).willReturn(true);

        service.collectThisWeek();

        verifyNoInteractions(collectService, storeCollectService);
        verify(repository, never()).save(any());
    }

    /** 시작할 때와 끝날 때 같은 객체를 두 번 저장하므로 하나로 센다. */
    private List<BatchJobHistory> histories() {
        ArgumentCaptor<BatchJobHistory> saved = ArgumentCaptor.forClass(BatchJobHistory.class);
        verify(repository, atLeastOnce()).save(saved.capture());
        return saved.getAllValues().stream().distinct().toList();
    }
}
