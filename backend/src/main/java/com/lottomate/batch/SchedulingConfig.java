package com.lottomate.batch;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** {@code @Scheduled}가 붙은 메서드를 정해진 시각에 실행하게 한다. */
@Configuration
@EnableScheduling
class SchedulingConfig {
}
