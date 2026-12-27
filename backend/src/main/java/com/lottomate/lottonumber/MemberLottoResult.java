package com.lottomate.lottonumber;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.lottomate.draw.LottoDraw;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** 저장한 번호 하나의 한 회차 결과. 번호를 고쳐도 지난 결과가 바뀌지 않게 당시 번호를 함께 남긴다. */
@Entity
@Table(name = "member_lotto_results")
public class MemberLottoResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private UUID memberId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_lotto_number_id", nullable = false, updatable = false)
    private MemberLottoNumber lottoNumber;

    @Column(nullable = false, updatable = false)
    private int drawNo;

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

    /** 당첨번호 6개 중 맞은 개수. 보너스 번호는 세지 않는다. */
    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(nullable = false)
    private int matchedCount;

    @Column(nullable = false)
    private boolean bonusMatched;

    /** 1~5등. 낙첨이면 비어 있다. */
    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "result_rank")
    private Integer rank;

    @Column(nullable = false)
    private long prizeAmount;

    @Column(nullable = false)
    private OffsetDateTime checkedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected MemberLottoResult() {
    }

    public MemberLottoResult(MemberLottoNumber lottoNumber, LottoDraw draw, OffsetDateTime checkedAt) {
        List<Integer> numbers = lottoNumber.getNumbers();
        MatchResult match = MatchResult.of(numbers, draw);
        this.memberId = lottoNumber.getMemberId();
        this.lottoNumber = lottoNumber;
        this.drawNo = draw.getDrawNo();
        this.number1 = numbers.get(0);
        this.number2 = numbers.get(1);
        this.number3 = numbers.get(2);
        this.number4 = numbers.get(3);
        this.number5 = numbers.get(4);
        this.number6 = numbers.get(5);
        this.matchedCount = match.matchedCount();
        this.bonusMatched = match.bonusMatched();
        this.rank = match.rank();
        this.prizeAmount = match.prizeAmount();
        this.checkedAt = checkedAt;
    }

    public MemberLottoNumber getLottoNumber() {
        return lottoNumber;
    }

    public int getDrawNo() {
        return drawNo;
    }

    public List<Integer> getNumbers() {
        return List.of(number1, number2, number3, number4, number5, number6);
    }

    public int getMatchedCount() {
        return matchedCount;
    }

    public boolean isBonusMatched() {
        return bonusMatched;
    }

    public Integer getRank() {
        return rank;
    }

    public long getPrizeAmount() {
        return prizeAmount;
    }
}
