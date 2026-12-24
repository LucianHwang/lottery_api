package com.lottomate.store;

import java.util.List;

import jakarta.validation.constraints.Min;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lottomate.common.api.ApiResponse;
import com.lottomate.store.dto.WinningStoreResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "판매점")
@RestController
@RequestMapping("/api/v1/stores")
public class WinningStoreController {

    private final WinningStoreService winningStoreService;

    public WinningStoreController(WinningStoreService winningStoreService) {
        this.winningStoreService = winningStoreService;
    }

    @Operation(summary = "회차별 당첨점", description = "1등과 2등 당첨점을 등수 순서로 모두 돌려준다. 저장된 당첨점이 없으면 빈 목록이다.")
    @GetMapping("/winning")
    public ApiResponse<List<WinningStoreResponse>> getWinningStores(@RequestParam @Min(1) int drawNo) {
        return ApiResponse.ok(winningStoreService.getWinningStores(drawNo));
    }
}
