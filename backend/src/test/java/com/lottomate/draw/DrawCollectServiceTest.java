package com.lottomate.draw;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.lottomate.draw.external.DrawApiClient;
import com.lottomate.draw.external.FetchedDraw;

class DrawCollectServiceTest {

    // UTC로는 12월 25일 금요일이지만 한국은 26일 토요일(1256회 추첨일)이다.
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-25T15:00:00Z"), ZoneId.of("Asia/Seoul"));
    private final DrawApiClient client = mock(DrawApiClient.class);
    private final DrawService drawService = mock(DrawService.class);
    private final DrawCollectService service = new DrawCollectService(client, drawService, clock);

    @Test
    @DisplayName("전체 수집은 1000회부터 한국 날짜 기준 최신 회차까지 가져와 저장한다")
    void collectsUpToLatestDraw() {
        List<FetchedDraw> fetched = List.of(fetched(1255));
        given(client.fetch(1000, 1256)).willReturn(fetched);

        service.collectAll();

        verify(drawService).saveAll(fetched);
    }

    @Test
    @DisplayName("지난주를 놓쳤으면 빠진 회차부터 이번 회차까지 함께 저장한다")
    void fillsMissedWeeks() {
        List<FetchedDraw> fetched = List.of(fetched(1255), fetched(1256));
        given(drawService.findLatestDrawNo()).willReturn(Optional.of(1254));
        given(client.fetch(1255, 1256)).willReturn(fetched);

        assertThat(service.collectUpTo(1256)).isTrue();
        verify(drawService).saveAll(fetched);
    }

    @Test
    @DisplayName("이번 회차 결과가 아직 없으면 false를 돌려주고, 먼저 나온 지난 회차는 저장한다")
    void returnsFalseWhenTargetIsNotReady() {
        List<FetchedDraw> fetched = List.of(fetched(1255));
        given(drawService.findLatestDrawNo()).willReturn(Optional.of(1254));
        given(client.fetch(1255, 1256)).willReturn(fetched);

        assertThat(service.collectUpTo(1256)).isFalse();
        verify(drawService).saveAll(fetched);
    }

    @Test
    @DisplayName("이미 저장된 회차를 다시 수집하면 그 회차만 가져온다")
    void refetchesStoredTarget() {
        given(drawService.findLatestDrawNo()).willReturn(Optional.of(1256));
        given(client.fetch(1256, 1256)).willReturn(List.of(fetched(1256)));

        assertThat(service.collectUpTo(1256)).isTrue();
    }

    @Test
    @DisplayName("저장된 회차가 없으면 1000회부터 가져온다")
    void startsFromFirstDrawWhenEmpty() {
        given(drawService.findLatestDrawNo()).willReturn(Optional.empty());
        given(client.fetch(1000, 1256)).willReturn(List.of(fetched(1256)));

        assertThat(service.collectUpTo(1256)).isTrue();
    }

    private static FetchedDraw fetched(int drawNo) {
        return new FetchedDraw(drawNo, LocalDate.of(2026, 12, 19), List.of(4, 14, 16, 23, 31, 45), 27,
                new PrizeAmounts(3, 2, 1), new WinnerCounts(1, 2, 3), "{}");
    }
}
