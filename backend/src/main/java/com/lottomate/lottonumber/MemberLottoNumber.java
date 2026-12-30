package com.lottomate.lottonumber;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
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

    /** 이 회차부터 확인한다. 저장하거나 번호, 회차를 고친 다음 첫 추첨이다. */
    @Column(nullable = false)
    private int checkFromDrawNo;

    @Column(length = 500)
    private String memo;

    /** QR로 등록한 용지를 구분하는 값. 직접 입력하면 비어 있다. */
    @Column(updatable = false, length = 64)
    private String ticketHash;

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

    public MemberLottoNumber(UUID memberId, String title, List<Integer> numbers, Integer targetDrawNo, String memo,
            int nextDrawNo) {
        this.memberId = memberId;
        this.checkFromDrawNo = nextDrawNo;
        change(title, numbers, targetDrawNo, memo, nextDrawNo);
    }

    /** 용지의 한 게임. 산 회차가 적혀 있으므로 이미 추첨한 회차여도 그 회차를 확인한다. */
    static MemberLottoNumber ofTicket(UUID memberId, String title, List<Integer> numbers, LottoTicket ticket) {
        MemberLottoNumber number = new MemberLottoNumber(memberId, title, numbers, ticket.drawNo(), null,
                ticket.drawNo());
        number.ticketHash = ticket.hash();
        return number;
    }

    /**
     * 번호나 회차를 바꾸면 다음 추첨부터 확인한다. 이미 추첨한 회차의 결과가 바꾼 번호로 계산되지 않게 하기 위해서다.
     *
     * @param targetDrawNo 확인할 회차. {@code null}이면 매주 확인한다.
     * @param nextDrawNo 아직 추첨하지 않은 가장 가까운 회차
     */
    public void change(String title, List<Integer> numbers, Integer targetDrawNo, String memo, int nextDrawNo) {
        if (numbers.size() != 6) {
            throw new IllegalArgumentException("번호는 6개여야 합니다: " + numbers);
        }
        List<Integer> sorted = numbers.stream().sorted().toList();
        if (!sorted.equals(getNumbers()) || !Objects.equals(targetDrawNo, this.targetDrawNo)) {
            this.checkFromDrawNo = nextDrawNo;
        }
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

    public int getCheckFromDrawNo() {
        return checkFromDrawNo;
    }

    public String getMemo() {
        return memo;
    }

    public String getTicketHash() {
        return ticketHash;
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
