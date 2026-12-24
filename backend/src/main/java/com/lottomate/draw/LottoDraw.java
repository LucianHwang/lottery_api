package com.lottomate.draw;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "lotto_draws")
public class LottoDraw {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private int drawNo;

    @Column(nullable = false)
    private LocalDate drawDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DrawStatus drawStatus;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "number_1", nullable = false)
    private int number1;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "number_2", nullable = false)
    private int number2;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "number_3", nullable = false)
    private int number3;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "number_4", nullable = false)
    private int number4;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "number_5", nullable = false)
    private int number5;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "number_6", nullable = false)
    private int number6;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(nullable = false)
    private int bonusNumber;

    @Embedded
    private PrizeAmounts prizes;

    @Embedded
    private WinnerCounts winnerCounts;

    /** 지급 만료일. 회차 결과 API에는 없어 새로 저장하는 회차는 비어 있다. */
    private LocalDate expiredDate;

    /** 외부 API 원본 응답 */
    @JdbcTypeCode(SqlTypes.JSON)
    private String rawResponse;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    protected LottoDraw() {
    }

    public LottoDraw(int drawNo) {
        this.drawNo = drawNo;
    }

    /** 추첨이 끝난 회차의 결과로 덮어쓴다. */
    public void applyResult(LocalDate drawDate, List<Integer> numbers, int bonusNumber, PrizeAmounts prizes,
            WinnerCounts winnerCounts, String rawResponse) {
        if (numbers.size() != 6) {
            throw new IllegalArgumentException("당첨번호는 6개여야 합니다: " + numbers);
        }
        this.drawDate = drawDate;
        this.drawStatus = DrawStatus.PRIZE_CONFIRMED;
        this.number1 = numbers.get(0);
        this.number2 = numbers.get(1);
        this.number3 = numbers.get(2);
        this.number4 = numbers.get(3);
        this.number5 = numbers.get(4);
        this.number6 = numbers.get(5);
        this.bonusNumber = bonusNumber;
        this.prizes = prizes;
        this.winnerCounts = winnerCounts;
        this.rawResponse = rawResponse;
    }

    public int getDrawNo() {
        return drawNo;
    }

    public LocalDate getDrawDate() {
        return drawDate;
    }

    public DrawStatus getDrawStatus() {
        return drawStatus;
    }

    public List<Integer> getNumbers() {
        return List.of(number1, number2, number3, number4, number5, number6);
    }

    public int getBonusNumber() {
        return bonusNumber;
    }

    public PrizeAmounts getPrizes() {
        return prizes;
    }

    public WinnerCounts getWinnerCounts() {
        return winnerCounts;
    }

    public LocalDate getExpiredDate() {
        return expiredDate;
    }
}
