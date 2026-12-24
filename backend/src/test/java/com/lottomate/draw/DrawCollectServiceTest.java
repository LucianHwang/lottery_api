package com.lottomate.draw;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.lottomate.draw.external.DrawApiClient;
import com.lottomate.draw.external.FetchedDraw;

class DrawCollectServiceTest {

    private final DrawApiClient client = mock(DrawApiClient.class);
    private final DrawService drawService = mock(DrawService.class);

    @Test
    @DisplayName("1000회부터 한국 날짜 기준 최신 회차까지 가져와 저장한다")
    void collectsUpToLatestDraw() {
        // UTC로는 12월 25일 금요일이지만 한국은 26일 토요일(1256회 추첨일)이다.
        Clock clock = Clock.fixed(Instant.parse("2026-12-25T15:00:00Z"), ZoneId.of("Asia/Seoul"));
        List<FetchedDraw> fetched = List.of(new FetchedDraw(1255, LocalDate.of(2026, 12, 19),
                List.of(4, 14, 16, 23, 31, 45), 27, new PrizeAmounts(3, 2, 1), new WinnerCounts(1, 2, 3), "{}"));
        given(client.fetch(1000, 1256)).willReturn(fetched);

        new DrawCollectService(client, drawService, clock).collectAll();

        verify(drawService).saveAll(fetched);
    }
}
