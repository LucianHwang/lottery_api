package com.lottomate.member;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

public interface MemberRepository extends JpaRepository<Member, UUID> {

    /** 트랜잭션이 끝날 때까지 이 회원의 다른 저장 요청을 기다리게 한다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Member> findForUpdateById(UUID id);
}
