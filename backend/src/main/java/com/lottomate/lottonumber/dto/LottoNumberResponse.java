package com.lottomate.lottonumber.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import com.lottomate.draw.DrawCalendar;
import com.lottomate.lottonumber.MemberLottoNumber;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record LottoNumberResponse(
        @Schema(requiredMode = RequiredMode.REQUIRED) long id,
        @Schema(requiredMode = RequiredMode.REQUIRED) String title,
        @Schema(requiredMode = RequiredMode.REQUIRED) List<Integer> numbers,
        @Schema(requiredMode = RequiredMode.REQUIRED) boolean repeatWeekly,
        @Schema(description = "매주 확인하면 없음") Integer targetDrawNo,
        @Schema(description = "targetDrawNo의 추첨일") LocalDate targetDrawDate,
        @Schema(requiredMode = RequiredMode.REQUIRED, description = "추첨이 끝난 회차의 번호인지") boolean drawn,
        String memo,
        @Schema(requiredMode = RequiredMode.REQUIRED) OffsetDateTime createdAt,
        @Schema(requiredMode = RequiredMode.REQUIRED) OffsetDateTime updatedAt) {

    public static LottoNumberResponse of(MemberLottoNumber number, int nextDrawNo) {
        Integer target = number.getTargetDrawNo();
        return new LottoNumberResponse(number.getId(), number.getTitle(), number.getNumbers(),
                number.isRepeatWeekly(), target, target == null ? null : DrawCalendar.drawDateOf(target),
                target != null && target < nextDrawNo,
                number.getMemo(), number.getCreatedAt(), number.getUpdatedAt());
    }
}
