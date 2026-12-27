package com.lottomate.draw;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;

import com.lottomate.draw.dto.DrawResponse;
import com.lottomate.draw.dto.UpcomingDrawResponse;
import com.lottomate.draw.external.FetchedDraw;
import com.lottomate.store.WinningStoreService;

class DrawServiceTest {

    private final LottoDrawRepository repository = mock(LottoDrawRepository.class);
    private final WinningStoreService winningStoreService = mock(WinningStoreService.class);
    private final DrawService service = new DrawService(repository, winningStoreService,
            Clock.fixed(Instant.parse("2026-12-28T03:00:00Z"), ZoneId.of("Asia/Seoul")));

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

    @Test
    @DisplayName("회차마다 저장된 당첨점이 있는지 한 번에 확인해 알려준다")
    void marksDrawsWithWinningStores() {
        given(repository.findByDrawStatusOrderByDrawNoDesc(any(), any()))
                .willReturn(new PageImpl<>(List.of(draw(1100), draw(1099))));
        given(winningStoreService.findDrawNosWithStores(List.of(1100, 1099))).willReturn(Set.of(1100));

        assertThat(service.getDraws(0, 2).content()).extracting(DrawResponse::hasWinningStores)
                .containsExactly(true, false);
    }

    @Test
    @DisplayName("앞으로 추첨할 5개 회차를 추첨일과 함께 돌려준다")
    void listsUpcomingDraws() {
        assertThat(service.getUpcoming()).extracting(UpcomingDrawResponse::drawNo)
                .containsExactly(1257, 1258, 1259, 1260, 1261);
        assertThat(service.getUpcoming().get(0).drawDate()).isEqualTo(LocalDate.of(2027, 1, 2));
    }

    private static LottoDraw draw(int drawNo) {
        LottoDraw draw = new LottoDraw(drawNo);
        FetchedDraw fetched = fetched(drawNo);
        draw.applyResult(fetched.drawDate(), fetched.numbers(), fetched.bonusNumber(), fetched.prizes(),
                fetched.winnerCounts(), fetched.rawResponse());
        return draw;
    }

    private static FetchedDraw fetched(int drawNo) {
        return new FetchedDraw(drawNo, LocalDate.of(2026, 12, 19), List.of(4, 14, 16, 23, 31, 45), 27,
                new PrizeAmounts(2038660849L, 65162676L, 1456484L), new WinnerCounts(14, 73, 3266), "{}");
    }
}
