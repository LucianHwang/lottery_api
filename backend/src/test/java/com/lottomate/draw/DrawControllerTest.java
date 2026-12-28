package com.lottomate.draw;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.lottomate.common.api.PageResponse;
import com.lottomate.common.config.SecurityConfig;
import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.dto.DrawDetailResponse;
import com.lottomate.draw.dto.DrawResponse;

@WebMvcTest(DrawController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("local")
class DrawControllerTest {

    private static final DrawResponse DRAW = new DrawResponse(1254, LocalDate.of(2026, 12, 12),
            DrawStatus.PRIZE_CONFIRMED, List.of(24, 33, 36, 39, 41, 43), 23,
            new DrawResponse.Prizes(1465062394L, 65993802L, 1596973L),
            new DrawResponse.Winners(20, 74, 3058), true, LocalDate.of(2027, 12, 13));

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DrawService drawService;

    @Test
    @DisplayName("로그인하지 않아도 최신 회차를 볼 수 있다")
    void returnsLatestDraw() throws Exception {
        given(drawService.getLatest()).willReturn(DRAW);

        mockMvc.perform(get("/api/v1/draws/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.drawNo").value(1254))
                .andExpect(jsonPath("$.data.drawDate").value("2026-12-12"))
                .andExpect(jsonPath("$.data.numbers[5]").value(43))
                .andExpect(jsonPath("$.data.prizes.rank1").value(1465062394L))
                .andExpect(jsonPath("$.data.winnerCounts.rank1").value(20))
                .andExpect(jsonPath("$.data.winnerCounts.rank3").value(3058))
                .andExpect(jsonPath("$.data.hasWinningStores").value(true))
                .andExpect(jsonPath("$.data.prizes.rank4").doesNotExist());
    }

    @Test
    @DisplayName("로그인하지 않아도 회차 목록을 볼 수 있다")
    void returnsDraws() throws Exception {
        given(drawService.getDraws(1, 10)).willReturn(new PageResponse<>(List.of(DRAW), 1, 10, 11, 2, false));

        mockMvc.perform(get("/api/v1/draws").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].drawNo").value(1254))
                .andExpect(jsonPath("$.data.hasNext").value(false));
    }

    @Test
    @DisplayName("저장된 회차가 없으면 DRAW_NOT_FOUND를 반환한다")
    void returnsNotFound() throws Exception {
        given(drawService.getLatest()).willThrow(new BusinessException(ErrorCode.DRAW_NOT_FOUND));

        mockMvc.perform(get("/api/v1/draws/latest"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("DRAW_NOT_FOUND"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"page=-1", "size=0", "size=101"})
    @DisplayName("범위를 벗어난 페이지 값은 COMMON_VALIDATION_ERROR를 반환한다")
    void rejectsOutOfRangePaging(String query) throws Exception {
        mockMvc.perform(get("/api/v1/draws?" + query))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("COMMON_VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("숫자가 아닌 페이지 값은 COMMON_INVALID_REQUEST를 반환한다")
    void rejectsNonNumericPaging() throws Exception {
        mockMvc.perform(get("/api/v1/draws?page=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("COMMON_INVALID_REQUEST"));
    }

    @Test
    @DisplayName("로그인하지 않아도 회차 하나를 볼 수 있다")
    void returnsDraw() throws Exception {
        given(drawService.getDraw(1254)).willReturn(DrawDetailResponse.from(DRAW));

        mockMvc.perform(get("/api/v1/draws/1254"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.drawStatus").value("PRIZE_CONFIRMED"))
                .andExpect(jsonPath("$.data.numbers[0]").value(24))
                .andExpect(jsonPath("$.data.winnerCounts.rank1").value(20));
    }

    @Test
    @DisplayName("추첨 전 회차도 정상 응답으로 돌려준다")
    void returnsNotDrawn() throws Exception {
        given(drawService.getDraw(1257)).willReturn(DrawDetailResponse.notDrawn(1257, LocalDate.of(2027, 1, 2)));

        mockMvc.perform(get("/api/v1/draws/1257"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.drawStatus").value("NOT_DRAWN"))
                .andExpect(jsonPath("$.data.drawDate").value("2027-01-02"))
                .andExpect(jsonPath("$.data.numbers").isEmpty());
    }

    @Test
    @DisplayName("1보다 작은 회차는 COMMON_VALIDATION_ERROR를 반환한다")
    void rejectsDrawNoBelowOne() throws Exception {
        mockMvc.perform(get("/api/v1/draws/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("COMMON_VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("회차별 내 결과는 로그인이 필요하다")
    void requiresLoginForMyResults() throws Exception {
        mockMvc.perform(get("/api/v1/draws/1254/my-results"))
                .andExpect(status().isUnauthorized());
    }
}
