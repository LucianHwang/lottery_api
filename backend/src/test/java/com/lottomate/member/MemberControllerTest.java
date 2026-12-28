package com.lottomate.member;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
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
import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;

@WebMvcTest(MemberController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("local")
class MemberControllerTest {

    private static final UUID ID = UUID.fromString("3f2b8c1e-5d4a-4c7b-9e21-6a0f5b7d8c90");
    private static final Member MEMBER = new Member(ID, "로또친구", OffsetDateTime.now());

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    MemberService memberService;

    @Test
    @DisplayName("회원 ID와 이메일은 토큰에서 읽고, 닉네임 앞뒤 공백은 뺀다")
    void registers() throws Exception {
        given(memberService.register(ID, "로또친구")).willReturn(MEMBER);

        mockMvc.perform(post("/api/v1/members").with(login()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nickname": " 로또친구 ", "termsAgreed": true, "privacyAgreed": true}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(ID.toString()))
                .andExpect(jsonPath("$.data.email").value("user@example.com"))
                .andExpect(jsonPath("$.data.nickname").value("로또친구"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"nickname\": \" 가 \", \"termsAgreed\": true, \"privacyAgreed\": true}",
            "{\"termsAgreed\": true, \"privacyAgreed\": true}",
            "{\"nickname\": \"로또친구\", \"termsAgreed\": false, \"privacyAgreed\": true}",
            "{\"nickname\": \"로또친구\", \"termsAgreed\": true, \"privacyAgreed\": false}"})
    @DisplayName("닉네임이 짧거나 약관에 동의하지 않으면 등록하지 않는다")
    void rejectsInvalidRequest(String body) throws Exception {
        mockMvc.perform(post("/api/v1/members").with(login()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("COMMON_VALIDATION_ERROR"));
        verify(memberService, never()).register(any(), any());
    }

    @Test
    @DisplayName("회원 정보가 없으면 화면이 구분할 수 있게 MEMBER_NOT_REGISTERED를 반환한다")
    void returnsNotRegistered() throws Exception {
        given(memberService.getActive(ID)).willThrow(new BusinessException(ErrorCode.MEMBER_NOT_REGISTERED));

        mockMvc.perform(get("/api/v1/members/me").with(login()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("MEMBER_NOT_REGISTERED"));
    }

    @Test
    @DisplayName("토큰의 회원 닉네임을 바꾸고, 앞뒤 공백은 뺀다")
    void updatesNickname() throws Exception {
        given(memberService.updateNickname(ID, "행운친구"))
                .willReturn(new Member(ID, "행운친구", OffsetDateTime.now()));

        mockMvc.perform(patch("/api/v1/members/me").with(login()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\": \" 행운친구 \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("user@example.com"))
                .andExpect(jsonPath("$.data.nickname").value("행운친구"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"nickname\": \" 가 \"}",
            "{\"nickname\": \"012345678901234567890123456789012345678901234567890\"}",
            "{}"})
    @DisplayName("닉네임이 2자보다 짧거나 50자보다 길면 바꾸지 않는다")
    void rejectsInvalidNickname(String body) throws Exception {
        mockMvc.perform(patch("/api/v1/members/me").with(login()).contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("COMMON_VALIDATION_ERROR"));
        verify(memberService, never()).updateNickname(any(), any());
    }

    @Test
    @DisplayName("토큰의 회원을 탈퇴 처리한다")
    void withdraws() throws Exception {
        mockMvc.perform(delete("/api/v1/members/me").with(login()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        verify(memberService).withdraw(ID);
    }

    @Test
    @DisplayName("Supabase 계정을 삭제하지 못하면 502로 알린다")
    void reportsWithdrawalFailure() throws Exception {
        willThrow(new BusinessException(ErrorCode.AUTH_EXTERNAL_API_FAILED)).given(memberService).withdraw(ID);

        mockMvc.perform(delete("/api/v1/members/me").with(login()))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error.code").value("AUTH_EXTERNAL_API_FAILED"));
    }

    @Test
    @DisplayName("토큰이 없으면 회원 API를 쓸 수 없다")
    void requiresToken() throws Exception {
        mockMvc.perform(get("/api/v1/members/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/members")).andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/v1/members/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/v1/members/me")).andExpect(status().isUnauthorized());
    }

    private static RequestPostProcessor login() {
        return jwt().jwt(token -> token.subject(ID.toString()).claim("email", "user@example.com"));
    }
}
