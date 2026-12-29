package com.lottomate.store;

import java.util.List;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lottomate.common.api.ApiResponse;
import com.lottomate.common.api.PageResponse;
import com.lottomate.store.dto.StoreDetailResponse;
import com.lottomate.store.dto.StoreResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "판매점")
@RestController
@RequestMapping("/api/v1/stores")
public class LotteryStoreController {

    private final LotteryStoreService lotteryStoreService;

    public LotteryStoreController(LotteryStoreService lotteryStoreService) {
        this.lotteryStoreService = lotteryStoreService;
    }

    @Operation(summary = "주변 판매점", description = "반경 안에서 지금 로또를 파는 판매점을 가까운 순서로 모두 돌려준다.")
    @GetMapping("/nearby")
    public ApiResponse<List<StoreResponse>> getNearby(
            @RequestParam @DecimalMin("-90") @DecimalMax("90") double lat,
            @RequestParam @DecimalMin("-180") @DecimalMax("180") double lng,
            @RequestParam(defaultValue = "1000") @Min(100) @Max(10_000) int radius) {
        return ApiResponse.ok(lotteryStoreService.getNearby(lat, lng, radius));
    }

    @Operation(summary = "판매점 검색", description = "이름, 주소, 읍/면/동에 검색어의 모든 단어가 있는 판매점을 당첨이 많은 순서로 돌려준다.")
    @GetMapping("/search")
    public ApiResponse<PageResponse<StoreResponse>> search(
            @RequestParam @NotBlank @Size(max = 50) String keyword,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return ApiResponse.ok(lotteryStoreService.search(keyword, page, size));
    }

    @Operation(summary = "판매점 상세", description = "판매가 끝난 판매점도 돌려주며 active가 false다. 인터넷 판매는 찾을 수 없다고 답한다.")
    @GetMapping("/{storeId}")
    public ApiResponse<StoreDetailResponse> getStore(@PathVariable @Min(1) long storeId) {
        return ApiResponse.ok(lotteryStoreService.getStore(storeId));
    }
}
