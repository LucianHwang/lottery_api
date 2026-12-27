package com.lottomate.draw;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DrawCalendarTest {

    @ParameterizedTest
    @CsvSource({"2002-12-07, 1", "2022-01-29, 1000", "2026-12-19, 1255", "2026-12-25, 1255", "2026-12-26, 1256"})
    @DisplayName("날짜로 마지막 회차를 계산한다")
    void calculatesLastDrawNo(LocalDate date, int expected) {
        assertThat(DrawCalendar.lastDrawNoOn(date)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"2026-12-26T20:34, 1256", "2026-12-26T20:35, 1257", "2026-12-28T00:00, 1257", "2027-01-02T10:00, 1257"})
    @DisplayName("토요일 추첨 시각이 지나면 다음 회차로 넘어간다")
    void calculatesNextDrawNo(LocalDateTime now, int expected) {
        assertThat(DrawCalendar.nextDrawNo(now)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"1, 2002-12-07", "1256, 2026-12-26", "1257, 2027-01-02"})
    @DisplayName("회차로 추첨일을 계산한다")
    void calculatesDrawDate(int drawNo, LocalDate expected) {
        assertThat(DrawCalendar.drawDateOf(drawNo)).isEqualTo(expected);
    }
}
