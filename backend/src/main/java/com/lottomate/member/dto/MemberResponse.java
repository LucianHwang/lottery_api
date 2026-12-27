package com.lottomate.member.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.lottomate.member.Member;
import com.lottomate.member.MemberStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record MemberResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) UUID id,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "DB가 아니라 토큰에서 읽은 값") String email,
        @Schema(requiredMode = RequiredMode.REQUIRED) String nickname,
        @Schema(requiredMode = RequiredMode.REQUIRED) MemberStatus status,
        @Schema(requiredMode = RequiredMode.REQUIRED) OffsetDateTime createdAt) {

    public static MemberResponse of(Member member, String email) {
        return new MemberResponse(member.getId(), email, member.getNickname(), member.getStatus(),
                member.getCreatedAt());
    }
}
