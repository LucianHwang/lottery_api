package com.lottomate.lottonumber.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 번호의 개수, 범위, 중복은 오류 코드가 따로 있어 서비스에서 확인한다. */
public record LottoNumberRequest(
        @NotBlank @Size(max = 100) String title,
        @NotNull List<@NotNull Integer> numbers,
        @Schema(description = "repeatWeekly가 false면 필수. true면 무시한다.") Integer targetDrawNo,
        @Schema(requiredMode = RequiredMode.REQUIRED) @NotNull Boolean repeatWeekly,
        @Size(max = 500) String memo) {

    /** 앞뒤 공백은 저장하지 않고, 빈 메모는 없는 것으로 본다. */
    public LottoNumberRequest {
        title = title == null ? null : title.strip();
        memo = memo == null || memo.isBlank() ? null : memo.strip();
    }
}
