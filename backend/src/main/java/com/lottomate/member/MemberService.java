package com.lottomate.member;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final Clock clock;

    public MemberService(MemberRepository memberRepository, Clock clock) {
        this.memberRepository = memberRepository;
        this.clock = clock;
    }

    /** Supabase에서 가입한 사람의 회원 정보를 등록한다. */
    @Transactional
    public Member register(UUID memberId, String nickname) {
        if (memberRepository.existsById(memberId)) {
            throw new BusinessException(ErrorCode.MEMBER_ALREADY_EXISTS);
        }
        try {
            return memberRepository.saveAndFlush(new Member(memberId, nickname, OffsetDateTime.now(clock)));
        } catch (DataIntegrityViolationException ex) {
            // 버튼을 두 번 누르는 등 같은 요청이 동시에 들어온 경우
            throw new BusinessException(ErrorCode.MEMBER_ALREADY_EXISTS, ex);
        }
    }

    /**
     * 이용 중인 회원을 찾는다. 탈퇴하거나 정지된 회원도 토큰이 만료되기 전까지는 서명이 유효하므로,
     * 로그인이 필요한 기능은 토큰만 믿지 않고 이 메서드로 확인한다.
     */
    public Member getActive(UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_REGISTERED));
        return switch (member.getStatus()) {
            case ACTIVE -> member;
            case WITHDRAWN -> throw new BusinessException(ErrorCode.AUTH_WITHDRAWN_USER);
            case SUSPENDED -> throw new BusinessException(ErrorCode.AUTH_SUSPENDED_USER);
        };
    }
}
