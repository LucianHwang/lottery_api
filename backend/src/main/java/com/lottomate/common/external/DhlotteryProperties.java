package com.lottomate.common.external;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** @param requestInterval 여러 번 이어서 호출할 때 사이에 쉬는 시간. 짧게 몰아서 호출하면 한동안 접속이 막힌다. */
@ConfigurationProperties("app.dhlottery")
public record DhlotteryProperties(String baseUrl, Duration requestInterval) {
}
