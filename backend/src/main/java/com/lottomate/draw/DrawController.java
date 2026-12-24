package com.lottomate.draw;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lottomate.common.api.ApiResponse;
import com.lottomate.common.api.PageResponse;
import com.lottomate.draw.dto.DrawResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Tag(name = "회차")
@RestController
@RequestMapping("/api/v1/draws")
public class DrawController {

    private final DrawService drawService;

    public DrawController(DrawService drawService) {
        this.drawService = drawService;
    }

    @Operation(summary = "최신 회차 당첨번호")
    @GetMapping("/latest")
    public ApiResponse<DrawResponse> getLatest() {
        return ApiResponse.ok(drawService.getLatest());
    }

    @Operation(summary = "회차 목록", description = "추첨이 끝난 회차를 최신 회차부터 돌려준다.")
    @GetMapping
    public ApiResponse<PageResponse<DrawResponse>> getDraws(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return ApiResponse.ok(drawService.getDraws(page, size));
    }
}
