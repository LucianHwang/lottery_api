package com.lottomate.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MemberCreateRequest(
        @NotNull @Size(min = 2, max = 50) String nickname,
        @Schema(requiredMode = RequiredMode.REQUIRED) @AssertTrue boolean termsAgreed,
        @Schema(requiredMode = RequiredMode.REQUIRED) @AssertTrue boolean privacyAgreed) {

    /** 앞뒤 공백은 글자 수에 넣지 않는다. */
    public MemberCreateRequest {
        nickname = nickname == null ? null : nickname.strip();
    }
}
