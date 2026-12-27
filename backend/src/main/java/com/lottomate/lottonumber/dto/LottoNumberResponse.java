package com.lottomate.lottonumber.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import com.lottomate.draw.DrawCalendar;
import com.lottomate.lottonumber.MemberLottoNumber;
import com.lottomate.lottonumber.MemberLottoResult;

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
        @Schema(description = "지금 번호의 가장 최근 결과. 아직 확인한 회차가 없거나 그 뒤에 번호를 고쳤으면 없음") LatestResultResponse latestResult,
        @Schema(requiredMode = RequiredMode.REQUIRED) OffsetDateTime createdAt,
        @Schema(requiredMode = RequiredMode.REQUIRED) OffsetDateTime updatedAt) {

    public static LottoNumberResponse of(MemberLottoNumber number, int nextDrawNo, MemberLottoResult latest) {
        Integer target = number.getTargetDrawNo();
        return new LottoNumberResponse(number.getId(), number.getTitle(), number.getNumbers(),
                number.isRepeatWeekly(), target, target == null ? null : DrawCalendar.drawDateOf(target),
                target != null && target < nextDrawNo,
                number.getMemo(), latestOf(number, latest), number.getCreatedAt(), number.getUpdatedAt());
    }

    /** 번호를 고친 뒤에는 예전 번호의 결과가 새 번호의 결과처럼 보이지 않게 뺀다. */
    private static LatestResultResponse latestOf(MemberLottoNumber number, MemberLottoResult latest) {
        return latest == null || !latest.getNumbers().equals(number.getNumbers())
                ? null
                : LatestResultResponse.from(latest);
    }
}
