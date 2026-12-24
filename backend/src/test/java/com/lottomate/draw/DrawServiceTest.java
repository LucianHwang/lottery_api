package com.lottomate.draw;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.lottomate.draw.external.FetchedDraw;

class DrawServiceTest {

    private final LottoDrawRepository repository = mock(LottoDrawRepository.class);
    private final DrawService service = new DrawService(repository);

    @Test
    @DisplayName("이미 저장된 회차는 갱신하고 없는 회차는 새로 만든다")
    @SuppressWarnings("unchecked")
    void updatesStoredDrawAndCreatesNewOne() {
        LottoDraw stored = new LottoDraw(1254);
        given(repository.findByDrawNoIn(any())).willReturn(List.of(stored));

        service.saveAll(List.of(fetched(1254), fetched(1255)));

        ArgumentCaptor<List<LottoDraw>> saved = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(saved.capture());
        assertThat(saved.getValue()).extracting(LottoDraw::getDrawNo).containsExactly(1254, 1255);
        assertThat(saved.getValue().get(0)).isSameAs(stored);
        assertThat(stored.getDrawStatus()).isEqualTo(DrawStatus.PRIZE_CONFIRMED);
        assertThat(stored.getWinnerCounts()).isEqualTo(new WinnerCounts(14, 73, 3266));
    }

    private static FetchedDraw fetched(int drawNo) {
        return new FetchedDraw(drawNo, LocalDate.of(2026, 12, 19), List.of(4, 14, 16, 23, 31, 45), 27,
                new PrizeAmounts(2038660849L, 65162676L, 1456484L), new WinnerCounts(14, 73, 3266), "{}");
    }
}
