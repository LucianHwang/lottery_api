package com.lottomate.member;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.lottomate.common.api.ApiResponse;
import com.lottomate.member.dto.MemberCreateRequest;
import com.lottomate.member.dto.MemberResponse;
import com.lottomate.member.dto.MemberUpdateRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** 회원 ID와 이메일은 요청에서 받지 않고 Supabase 토큰에서 읽는다. */
@Tag(name = "회원")
@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @Operation(summary = "회원 정보 등록", description = "Supabase에서 가입한 뒤 닉네임과 동의 내역을 저장한다.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MemberResponse> register(@AuthenticationPrincipal Jwt token,
            @Valid @RequestBody MemberCreateRequest request) {
        return ApiResponse.ok(toResponse(memberService.register(memberId(token), request.nickname()), token));
    }

    @Operation(summary = "내 정보")
    @GetMapping("/me")
    public ApiResponse<MemberResponse> getMe(@AuthenticationPrincipal Jwt token) {
        return ApiResponse.ok(toResponse(memberService.getActive(memberId(token)), token));
    }

    @Operation(summary = "내 정보 수정", description = "닉네임을 바꾼다.")
    @PatchMapping("/me")
    public ApiResponse<MemberResponse> updateMe(@AuthenticationPrincipal Jwt token,
            @Valid @RequestBody MemberUpdateRequest request) {
        return ApiResponse.ok(toResponse(memberService.updateNickname(memberId(token), request.nickname()), token));
    }

    @Operation(summary = "회원 탈퇴", description = "탈퇴 처리하고 Supabase 계정을 삭제한다. 화면에서 비밀번호를 다시 확인한 뒤 부른다.")
    @DeleteMapping("/me")
    public ApiResponse<Void> withdraw(@AuthenticationPrincipal Jwt token) {
        memberService.withdraw(memberId(token));
        return ApiResponse.ok(null);
    }

    private static UUID memberId(Jwt token) {
        return UUID.fromString(token.getSubject());
    }

    private static MemberResponse toResponse(Member member, Jwt token) {
        return MemberResponse.of(member, token.getClaimAsString("email"));
    }
}
