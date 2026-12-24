package com.lottomate.store;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.lottomate.common.config.SecurityConfig;
import com.lottomate.store.dto.WinningStoreResponse;
import com.lottomate.store.dto.WinningStoreResponse.Win;

@WebMvcTest(WinningStoreController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("local")
class WinningStoreControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    WinningStoreService winningStoreService;

    @Test
    @DisplayName("로그인하지 않아도 회차별 당첨점을 볼 수 있다")
    void returnsWinningStores() throws Exception {
        given(winningStoreService.getWinningStores(1254)).willReturn(List.of(new WinningStoreResponse(7, 1,
                "부엉이로또명당", "경기 1", "경기", false, List.of(new Win(SelectionType.MANUAL, 5)))));

        mockMvc.perform(get("/api/v1/stores/winning").param("drawNo", "1254"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].storeId").value(7))
                .andExpect(jsonPath("$.data[0].rank").value(1))
                .andExpect(jsonPath("$.data[0].online").value(false))
                .andExpect(jsonPath("$.data[0].wins[0].selectionType").value("MANUAL"))
                .andExpect(jsonPath("$.data[0].wins[0].count").value(5));
    }

    @ParameterizedTest
    @CsvSource({"'', COMMON_INVALID_REQUEST", "?drawNo=abc, COMMON_INVALID_REQUEST", "?drawNo=0, COMMON_VALIDATION_ERROR"})
    @DisplayName("회차 번호가 없거나 잘못되면 400을 반환한다")
    void rejectsInvalidDrawNo(String query, String code) throws Exception {
        mockMvc.perform(get("/api/v1/stores/winning" + query))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value(code));
    }
}
