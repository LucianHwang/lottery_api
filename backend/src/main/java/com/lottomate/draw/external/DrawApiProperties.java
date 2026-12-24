package com.lottomate.draw.external;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.draw-api")
public record DrawApiProperties(String baseUrl) {
}
