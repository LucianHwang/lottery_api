package com.lottomate.lottonumber;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lottomate.common.api.ApiResponse;
import com.lottomate.common.api.PageResponse;
import com.lottomate.lottonumber.dto.LottoResultResponse;
import com.lottomate.lottonumber.dto.MyDrawResultsResponse;
import com.lottomate.lottonumber.dto.ResultDrawResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Tag(name = "내 당첨 결과")
@RestController
@RequestMapping("/api/v1")
public class MemberLottoResultController {

    private final MemberLottoResultService resultService;
    private final MemberLottoNumberService numberService;

    public MemberLottoResultController(MemberLottoResultService resultService, MemberLottoNumberService numberService) {
        this.resultService = resultService;
        this.numberService = numberService;
    }

    @Operation(summary = "내 결과가 있는 회차", description = "회차별로 확인한 번호와 당첨된 번호의 수를 최신 회차부터 돌려준다.")
    @GetMapping("/my/lotto-results/draws")
    public ApiResponse<List<ResultDrawResponse>> getDraws(@AuthenticationPrincipal Jwt token) {
        return ApiResponse.ok(resultService.getDraws(memberId(token)));
    }

    @Operation(summary = "한 회차의 내 당첨 결과", description = "높은 등수부터 돌려준다.")
    @GetMapping("/draws/{drawNo}/my-results")
    public ApiResponse<MyDrawResultsResponse> getByDraw(@AuthenticationPrincipal Jwt token, @PathVariable int drawNo) {
        return ApiResponse.ok(resultService.getByDraw(memberId(token), drawNo));
    }

    @Operation(summary = "번호 하나의 회차별 결과", description = "최신 회차부터 돌려준다.")
    @GetMapping("/my/lotto-numbers/{lottoNumberId}/results")
    public ApiResponse<PageResponse<LottoResultResponse>> getByNumber(@AuthenticationPrincipal Jwt token,
            @PathVariable long lottoNumberId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return ApiResponse.ok(numberService.getResults(memberId(token), lottoNumberId, page, size));
    }

    private static UUID memberId(Jwt token) {
        return UUID.fromString(token.getSubject());
    }
}
