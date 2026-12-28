package com.lottomate.member.external;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(SupabaseProperties.class)
class SupabaseConfig {

    /** 이름을 지정한 곳에만 주입한다. 동행복권용 RestClient와 섞이지 않게 하기 위해서다. */
    @Bean(defaultCandidate = false)
    @Qualifier("supabase")
    RestClient supabaseRestClient(SupabaseProperties properties) {
        // 탈퇴하는 동안 DB 연결을 잡고 있으므로 오래 기다리지 않는다.
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        return RestClient.builder()
                .baseUrl(properties.url())
                .requestFactory(requestFactory)
                .build();
    }
}
