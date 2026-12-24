package com.lottomate.draw;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** 1~3등 당첨자 수 */
@Embeddable
public record WinnerCounts(
        @Column(name = "winner_count_1st", nullable = false) int rank1,
        @Column(name = "winner_count_2nd", nullable = false) int rank2,
        @Column(name = "winner_count_3rd", nullable = false) int rank3) {
}
