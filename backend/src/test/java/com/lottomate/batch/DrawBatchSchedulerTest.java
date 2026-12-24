package com.lottomate.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;

class DrawBatchSchedulerTest {

    @Test
    @DisplayName("토요일 20:55부터 밤까지, 일요일 아침에 한 번 실행한다")
    void runsAtExpectedTimes() throws Exception {
        ZonedDateTime monday = ZonedDateTime.of(2026, 12, 21, 0, 0, 0, 0, ZoneId.of("Asia/Seoul"));
        Scheduled[] schedules = DrawBatchScheduler.class.getDeclaredMethod("collectThisWeek")
                .getAnnotationsByType(Scheduled.class);

        List<String> times = Stream.of(schedules)
                .flatMap(schedule -> {
                    assertThat(schedule.zone()).isEqualTo("Asia/Seoul");
                    CronExpression cron = CronExpression.parse(schedule.cron());
                    return Stream.iterate(cron.next(monday), time -> time.isBefore(monday.plusWeeks(1)), cron::next);
                })
                .sorted()
                .map(DateTimeFormatter.ofPattern("MM-dd HH:mm")::format)
                .toList();

        assertThat(times).containsExactly("12-26 20:55", "12-26 21:00", "12-26 21:05", "12-26 21:10", "12-26 21:30",
                "12-26 22:00", "12-26 22:30", "12-26 23:00", "12-26 23:30", "12-27 09:00");
    }
}
