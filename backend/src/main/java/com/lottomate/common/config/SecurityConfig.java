package com.lottomate.common.config;

import java.util.List;
import java.util.stream.Stream;

import jakarta.servlet.DispatcherType;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.lottomate.common.error.UnauthorizedEntryPoint;

import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableConfigurationProperties(CorsProperties.class)
public class SecurityConfig {

    /** iOS 앱과 Android 앱에서 화면이 열리는 주소 */
    private static final List<String> CAPACITOR_ORIGINS = List.of("capacitor://localhost", "https://localhost");

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JsonMapper jsonMapper) throws Exception {
        UnauthorizedEntryPoint unauthorized = new UnauthorizedEntryPoint(jsonMapper);
        return http
                .cors(Customizer.withDefaults())
                // 쿠키가 아니라 Authorization 헤더로 인증하므로 CSRF 토큰이 필요 없다.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 공개 API에서 난 오류가 401로 바뀌지 않게 오류 응답은 그대로 내보낸다.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        // API 문서는 운영에서 springdoc 설정으로 끈다.
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // 회차 조회는 로그인 없이 볼 수 있다. 회차별 내 결과 등 하위 주소는 로그인이 필요하다.
                        .requestMatchers(HttpMethod.GET, "/api/v1/draws", "/api/v1/draws/latest",
                                "/api/v1/draws/upcoming", "/api/v1/draws/{drawNo:\\d+}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/stores/winning", "/api/v1/stores/nearby",
                                "/api/v1/stores/search", "/api/v1/stores/{storeId:\\d+}").permitAll()
                        .anyRequest().authenticated())
                // 토큰이 없을 때는 exceptionHandling, 토큰이 잘못됐을 때는 oauth2ResourceServer의 설정을 쓴다.
                .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorized))
                .oauth2ResourceServer(server -> server
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(unauthorized))
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(CorsProperties properties) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Stream.concat(CAPACITOR_ORIGINS.stream(), properties.webOrigins().stream()).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "DELETE"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
