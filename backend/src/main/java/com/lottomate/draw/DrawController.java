package com.lottomate.draw;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lottomate.common.api.ApiResponse;
import com.lottomate.common.api.PageResponse;
import com.lottomate.draw.dto.DrawDetailResponse;
import com.lottomate.draw.dto.DrawResponse;
import com.lottomate.draw.dto.UpcomingDrawResponse;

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

    @Operation(summary = "앞으로 추첨할 회차", description = "번호를 저장할 때 고를 수 있는 회차를 가까운 순서로 돌려준다.")
    @GetMapping("/upcoming")
    public ApiResponse<List<UpcomingDrawResponse>> getUpcoming() {
        return ApiResponse.ok(drawService.getUpcoming());
    }

    @Operation(summary = "회차 목록", description = "추첨이 끝난 회차를 최신 회차부터 돌려준다.")
    @GetMapping
    public ApiResponse<PageResponse<DrawResponse>> getDraws(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return ApiResponse.ok(drawService.getDraws(page, size));
    }

    @Operation(summary = "특정 회차 당첨번호", description = "추첨 전 회차면 drawStatus가 NOT_DRAWN이고 번호와 당첨금이 없다.")
    @GetMapping("/{drawNo}")
    public ApiResponse<DrawDetailResponse> getDraw(@PathVariable @Min(1) int drawNo) {
        return ApiResponse.ok(drawService.getDraw(drawNo));
    }
}
