package com.lottomate.common.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** 환경마다 다른 웹 주소. Capacitor 앱의 주소는 고정이라 {@link SecurityConfig}에 둔다. */
@ConfigurationProperties("app.cors")
public record CorsProperties(List<String> webOrigins) {

    public CorsProperties {
        webOrigins = webOrigins == null ? List.of() : List.copyOf(webOrigins);
    }
}
