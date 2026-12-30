package com.lottomate.lottonumber;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.lottomate.common.api.ApiResponse;
import com.lottomate.common.api.PageResponse;
import com.lottomate.lottonumber.dto.LottoNumberRequest;
import com.lottomate.lottonumber.dto.LottoNumberResponse;
import com.lottomate.lottonumber.dto.TicketScanRequest;
import com.lottomate.lottonumber.dto.TicketScanResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Tag(name = "내 번호")
@RestController
@RequestMapping("/api/v1/my/lotto-numbers")
public class MemberLottoNumberController {

    private final MemberLottoNumberService service;

    public MemberLottoNumberController(MemberLottoNumberService service) {
        this.service = service;
    }

    @Operation(summary = "내 번호 목록", description = "매주 확인하는 번호, 추첨이 가까운 번호, 추첨이 끝난 번호 순서로 돌려준다.")
    @GetMapping
    public ApiResponse<PageResponse<LottoNumberResponse>> getAll(@AuthenticationPrincipal Jwt token,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return ApiResponse.ok(service.getAll(memberId(token), page, size));
    }

    @Operation(summary = "내 번호 상세")
    @GetMapping("/{lottoNumberId}")
    public ApiResponse<LottoNumberResponse> get(@AuthenticationPrincipal Jwt token, @PathVariable long lottoNumberId) {
        return ApiResponse.ok(service.get(memberId(token), lottoNumberId));
    }

    @Operation(summary = "내 번호 저장")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<LottoNumberResponse> create(@AuthenticationPrincipal Jwt token,
            @Valid @RequestBody LottoNumberRequest request) {
        return ApiResponse.ok(service.create(memberId(token), request));
    }

    @Operation(summary = "로또 용지의 QR로 번호 저장", description = "용지의 게임을 모두 저장한다. 하나라도 저장할 수 없으면 모두 저장하지 않는다.")
    @PostMapping("/scan")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TicketScanResponse> scan(@AuthenticationPrincipal Jwt token,
            @Valid @RequestBody TicketScanRequest request) {
        return ApiResponse.ok(service.scan(memberId(token), request.qrText()));
    }

    @Operation(summary = "내 번호 수정")
    @PatchMapping("/{lottoNumberId}")
    public ApiResponse<LottoNumberResponse> update(@AuthenticationPrincipal Jwt token,
            @PathVariable long lottoNumberId, @Valid @RequestBody LottoNumberRequest request) {
        return ApiResponse.ok(service.update(memberId(token), lottoNumberId, request));
    }

    @Operation(summary = "내 번호 삭제")
    @DeleteMapping("/{lottoNumberId}")
    public ApiResponse<Void> delete(@AuthenticationPrincipal Jwt token, @PathVariable long lottoNumberId) {
        service.delete(memberId(token), lottoNumberId);
        return ApiResponse.ok(null);
    }

    private static UUID memberId(Jwt token) {
        return UUID.fromString(token.getSubject());
    }
}
