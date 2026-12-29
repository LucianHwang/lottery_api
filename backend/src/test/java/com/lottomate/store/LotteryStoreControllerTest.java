package com.lottomate.store;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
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

import com.lottomate.common.api.PageResponse;
import com.lottomate.common.config.SecurityConfig;
import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.store.dto.StoreDetailResponse;
import com.lottomate.store.dto.StoreResponse;

@WebMvcTest(LotteryStoreController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("local")
class LotteryStoreControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    LotteryStoreService lotteryStoreService;

    @Test
    @DisplayName("로그인하지 않아도 주변 판매점을 볼 수 있고, 반경을 비우면 1km다")
    void returnsNearbyStores() throws Exception {
        given(lotteryStoreService.getNearby(37.5, 127.0, 1000)).willReturn(List.of(store(120)));

        mockMvc.perform(get("/api/v1/stores/nearby").param("lat", "37.5").param("lng", "127.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].storeId").value(7))
                .andExpect(jsonPath("$.data[0].distanceMeters").value(120));
    }

    @Test
    @DisplayName("로그인하지 않아도 판매점을 검색할 수 있다")
    void searchesStores() throws Exception {
        given(lotteryStoreService.search("강남구", 0, 20))
                .willReturn(new PageResponse<>(List.of(store(null)), 0, 20, 1, 1, false));

        mockMvc.perform(get("/api/v1/stores/search").param("keyword", "강남구"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].firstWinCount").value(2))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @DisplayName("로그인하지 않아도 판매점 상세를 볼 수 있고, 없으면 404를 반환한다")
    void returnsStore() throws Exception {
        given(lotteryStoreService.getStore(7)).willReturn(new StoreDetailResponse(7, "판매점", "서울 중구 1", null,
                null, null, false, 0, 0, 1100, List.of()));
        given(lotteryStoreService.getStore(8)).willThrow(new BusinessException(ErrorCode.STORE_NOT_FOUND));

        mockMvc.perform(get("/api/v1/stores/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false))
                .andExpect(jsonPath("$.data.countedFromDrawNo").value(1100));
        mockMvc.perform(get("/api/v1/stores/8"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("STORE_NOT_FOUND"));
    }

    @ParameterizedTest
    @CsvSource({
            "/nearby?lng=127, COMMON_INVALID_REQUEST",
            "/nearby?lat=91&lng=127, COMMON_VALIDATION_ERROR",
            "/nearby?lat=37&lng=127&radius=10001, COMMON_VALIDATION_ERROR",
            "/search, COMMON_INVALID_REQUEST",
            "/search?keyword=%20, COMMON_VALIDATION_ERROR",
            "/search?keyword=a&size=101, COMMON_VALIDATION_ERROR",
            "/0, COMMON_VALIDATION_ERROR"})
    @DisplayName("잘못된 값은 400을 반환한다")
    void rejectsInvalidParameters(String path, String code) throws Exception {
        mockMvc.perform(get(URI.create("/api/v1/stores" + path)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value(code));
    }

    private static StoreResponse store(Integer distance) {
        return new StoreResponse(7, "판매점", "서울 중구 1", 37.5, 127.0, distance, 2, 5, 1254);
    }
}
