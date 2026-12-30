package com.lottomate.lottonumber;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.lottomate.common.config.SecurityConfig;
import com.lottomate.lottonumber.dto.LottoNumberRequest;

@WebMvcTest(MemberLottoNumberController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("local")
class MemberLottoNumberControllerTest {

    private static final String URL = "/api/v1/my/lotto-numbers";
    private static final UUID ID = UUID.fromString("3f2b8c1e-5d4a-4c7b-9e21-6a0f5b7d8c90");

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    MemberLottoNumberService service;

    @Test
    @DisplayName("회원 ID는 토큰에서 읽고, 앞뒤 공백과 빈 메모는 저장하지 않는다")
    void creates() throws Exception {
        mockMvc.perform(post(URL).with(login()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"title": " 내 번호 1 ", "numbers": [5, 8, 25, 31, 41, 44], "repeatWeekly": true, "memo": " "}"""))
                .andExpect(status().isCreated());

        verify(service).create(ID,
                new LottoNumberRequest("내 번호 1", List.of(5, 8, 25, 31, 41, 44), null, true, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"title\": \" \", \"numbers\": [1, 2, 3, 4, 5, 6], \"repeatWeekly\": true}",
            "{\"title\": \"번호\", \"repeatWeekly\": true}",
            "{\"title\": \"번호\", \"numbers\": [1, 2, 3, 4, 5, null], \"repeatWeekly\": true}",
            "{\"title\": \"번호\", \"numbers\": [1, 2, 3, 4, 5, 6]}"})
    @DisplayName("이름, 번호, 매주 확인 여부가 없으면 저장하지 않는다")
    void rejectsInvalidRequest(String body) throws Exception {
        mockMvc.perform(post(URL).with(login()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("COMMON_VALIDATION_ERROR"));
        verify(service, never()).create(any(), any());
    }

    @Test
    @DisplayName("QR 등록은 읽은 값을 그대로 넘기고, 값이 없거나 너무 길면 거절한다")
    void scans() throws Exception {
        mockMvc.perform(post(URL + "/scan").with(login()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"qrText\": \"https://qr.dhlottery.co.kr/?v=1\"}")).andExpect(status().isCreated());
        verify(service).scan(ID, "https://qr.dhlottery.co.kr/?v=1");

        for (String body : List.of("{}", "{\"qrText\": \" \"}", "{\"qrText\": \"" + "1".repeat(501) + "\"}")) {
            mockMvc.perform(post(URL + "/scan").with(login()).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.code").value("COMMON_VALIDATION_ERROR"));
        }
    }

    @Test
    @DisplayName("토큰이 없으면 내 번호 API를 쓸 수 없다")
    void requiresToken() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
        mockMvc.perform(post(URL + "/scan")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete(URL + "/1")).andExpect(status().isUnauthorized());
    }

    private static RequestPostProcessor login() {
        return jwt().jwt(token -> token.subject(ID.toString()));
    }
}
