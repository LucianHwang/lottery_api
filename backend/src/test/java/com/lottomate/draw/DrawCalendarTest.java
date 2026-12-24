package com.lottomate.draw;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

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
}
