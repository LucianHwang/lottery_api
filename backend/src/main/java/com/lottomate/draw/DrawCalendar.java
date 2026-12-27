package com.lottomate.draw;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** 회차 번호와 추첨일의 관계. 1회는 2002-12-07(토)이고 매주 토요일에 추첨한다. */
public final class DrawCalendar {

    private static final LocalDate FIRST_DRAW_DATE = LocalDate.of(2002, 12, 7);
    private static final LocalTime DRAW_TIME = LocalTime.of(20, 35);

    private DrawCalendar() {
    }

    /** 그날까지 추첨일이 돌아온 마지막 회차. 토요일이면 추첨 시각 전이어도 그날 회차를 돌려준다. */
    public static int lastDrawNoOn(LocalDate date) {
        return Math.toIntExact(ChronoUnit.WEEKS.between(FIRST_DRAW_DATE, date)) + 1;
    }

    /** 아직 추첨하지 않은 가장 가까운 회차 */
    public static int nextDrawNo(LocalDateTime now) {
        int lastDrawNo = lastDrawNoOn(now.toLocalDate());
        return now.isBefore(drawDateOf(lastDrawNo).atTime(DRAW_TIME)) ? lastDrawNo : lastDrawNo + 1;
    }

    public static LocalDate drawDateOf(int drawNo) {
        return FIRST_DRAW_DATE.plusWeeks(drawNo - 1L);
    }
}
