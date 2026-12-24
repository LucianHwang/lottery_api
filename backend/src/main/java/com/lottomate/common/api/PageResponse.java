package com.lottomate.common.api;

import java.util.List;

import org.springframework.data.domain.Page;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

/** 목록 응답 형식 */
public record PageResponse<T>(
        @Schema(requiredMode = RequiredMode.REQUIRED) List<T> content,
        @Schema(requiredMode = RequiredMode.REQUIRED) int page,
        @Schema(requiredMode = RequiredMode.REQUIRED) int size,
        @Schema(requiredMode = RequiredMode.REQUIRED) long totalElements,
        @Schema(requiredMode = RequiredMode.REQUIRED) int totalPages,
        @Schema(requiredMode = RequiredMode.REQUIRED) boolean hasNext) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.hasNext());
    }
}
