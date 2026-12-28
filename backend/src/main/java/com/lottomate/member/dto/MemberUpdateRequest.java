package com.lottomate.member.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MemberUpdateRequest(@NotNull @Size(min = 2, max = 50) String nickname) {

    /** 앞뒤 공백은 글자 수에 넣지 않는다. */
    public MemberUpdateRequest {
        nickname = nickname == null ? null : nickname.strip();
    }
}
