package com.lottomate.common.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.lottomate.draw.DrawController;
import com.lottomate.draw.DrawService;

@WebMvcTest(DrawController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("local")
class SecurityConfigTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DrawService drawService;

    @ParameterizedTest
    @ValueSource(strings = {"capacitor://localhost", "https://localhost", "http://localhost:5173"})
    @DisplayName("앱과 로컬 웹 주소에서 보낸 요청을 허용한다")
    void allowsKnownOrigins(String origin) throws Exception {
        mockMvc.perform(options("/api/v1/draws/latest")
                        .header(HttpHeaders.ORIGIN, origin)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin));
    }

    @Test
    @DisplayName("허용하지 않은 주소에서 보낸 요청을 막는다")
    void rejectsUnknownOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/draws/latest")
                        .header(HttpHeaders.ORIGIN, "https://example.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("토큰 없이 보호된 API를 호출하면 401을 반환한다")
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/my/lotto-numbers"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("AUTH_INVALID_TOKEN"));
    }

    @Test
    @DisplayName("형식이 잘못된 토큰도 같은 형식의 401을 반환한다")
    void rejectsMalformedToken() throws Exception {
        mockMvc.perform(get("/api/v1/my/lotto-numbers").header(HttpHeaders.AUTHORIZATION, "Bearer abc"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("AUTH_INVALID_TOKEN"));
    }
}
