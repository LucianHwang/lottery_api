package com.lottomate.member;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/** 회원. 이메일과 비밀번호는 Supabase Auth가 가진다. */
@Entity
@Table(name = "members")
public class Member {

    /** Supabase 토큰의 {@code sub} */
    @Id
    private UUID id;

    @Column(nullable = false, length = 50)
    private String nickname;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MemberStatus status;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime termsAgreedAt;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime privacyAgreedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    /** 탈퇴 시각 */
    private OffsetDateTime deletedAt;

    protected Member() {
    }

    /** 이용약관과 개인정보 처리방침에 모두 동의한 사람만 회원이 된다. */
    public Member(UUID id, String nickname, OffsetDateTime agreedAt) {
        this.id = id;
        this.nickname = nickname;
        this.status = MemberStatus.ACTIVE;
        this.termsAgreedAt = agreedAt;
        this.privacyAgreedAt = agreedAt;
    }

    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }

    /** 데이터는 남기고 상태만 바꾼다. */
    public void withdraw(OffsetDateTime withdrawnAt) {
        this.status = MemberStatus.WITHDRAWN;
        this.deletedAt = withdrawnAt;
    }

    public UUID getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getDeletedAt() {
        return deletedAt;
    }
}
