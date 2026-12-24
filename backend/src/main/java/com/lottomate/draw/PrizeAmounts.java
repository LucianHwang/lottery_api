package com.lottomate.draw;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** 1~3등 한 명당 당첨금(세금을 떼기 전) */
@Embeddable
public record PrizeAmounts(
        @Column(name = "prize_1st", nullable = false) long rank1,
        @Column(name = "prize_2nd", nullable = false) long rank2,
        @Column(name = "prize_3rd", nullable = false) long rank3) {
}
