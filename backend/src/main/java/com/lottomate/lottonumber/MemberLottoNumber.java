package com.lottomate.lottonumber;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 회원이 저장한 번호 6개. 매주 확인하거나 한 회차만 확인한다. */
@Entity
@Table(name = "member_lotto_numbers")
public class MemberLottoNumber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private UUID memberId;

    @Column(nullable = false, length = 100)
    private String title;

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

    /** 확인할 회차. 매주 확인하면 비어 있다. */
    private Integer targetDrawNo;

    @Column(nullable = false)
    private boolean repeatWeekly;

    @Column(length = 500)
    private String memo;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    /** 삭제 시각. 삭제해도 데이터는 남긴다. */
    private OffsetDateTime deletedAt;

    protected MemberLottoNumber() {
    }

    public MemberLottoNumber(UUID memberId, String title, List<Integer> numbers, Integer targetDrawNo, String memo) {
        this.memberId = memberId;
        change(title, numbers, targetDrawNo, memo);
    }

    /** @param targetDrawNo 확인할 회차. {@code null}이면 매주 확인한다. */
    public void change(String title, List<Integer> numbers, Integer targetDrawNo, String memo) {
        if (numbers.size() != 6) {
            throw new IllegalArgumentException("번호는 6개여야 합니다: " + numbers);
        }
        List<Integer> sorted = numbers.stream().sorted().toList();
        this.title = title;
        this.number1 = sorted.get(0);
        this.number2 = sorted.get(1);
        this.number3 = sorted.get(2);
        this.number4 = sorted.get(3);
        this.number5 = sorted.get(4);
        this.number6 = sorted.get(5);
        this.targetDrawNo = targetDrawNo;
        this.repeatWeekly = targetDrawNo == null;
        this.memo = memo;
    }

    public void delete(OffsetDateTime now) {
        this.deletedAt = now;
    }

    public Long getId() {
        return id;
    }

    public UUID getMemberId() {
        return memberId;
    }

    public String getTitle() {
        return title;
    }

    public List<Integer> getNumbers() {
        return List.of(number1, number2, number3, number4, number5, number6);
    }

    public Integer getTargetDrawNo() {
        return targetDrawNo;
    }

    public boolean isRepeatWeekly() {
        return repeatWeekly;
    }

    public String getMemo() {
        return memo;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public OffsetDateTime getDeletedAt() {
        return deletedAt;
    }
}
