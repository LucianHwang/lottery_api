package com.lottomate.member;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.member.external.SupabaseAuthClient;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final SupabaseAuthClient supabaseAuthClient;
    private final Clock clock;

    public MemberService(MemberRepository memberRepository, SupabaseAuthClient supabaseAuthClient, Clock clock) {
        this.memberRepository = memberRepository;
        this.supabaseAuthClient = supabaseAuthClient;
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

    @Transactional
    public Member updateNickname(UUID memberId, String nickname) {
        Member member = getActive(memberId);
        member.changeNickname(nickname);
        return member;
    }

    /**
     * 탈퇴 처리하고 Supabase 계정을 삭제한다. 계정 삭제는 되돌릴 수 없으므로 DB에 먼저 반영해 보고 마지막에 한다.
     * 삭제에 실패하면 탈퇴 처리도 취소되어 다시 시도할 수 있다.
     */
    @Transactional
    public void withdraw(UUID memberId) {
        Member member = getActiveForUpdate(memberId);
        member.withdraw(OffsetDateTime.now(clock));
        memberRepository.flush();
        supabaseAuthClient.deleteUser(memberId);
    }

    /**
     * 이용 중인 회원을 찾는다. 탈퇴하거나 정지된 회원도 토큰이 만료되기 전까지는 서명이 유효하므로,
     * 로그인이 필요한 기능은 토큰만 믿지 않고 이 메서드로 확인한다.
     */
    public Member getActive(UUID memberId) {
        return requireActive(memberRepository.findById(memberId));
    }

    /**
     * {@link #getActive}와 같지만 회원 행을 잠근다. 저장 개수 제한처럼 세고 나서 저장하는 기능에서
     * 요청이 동시에 들어와도 제한을 넘지 않게 한다.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Member getActiveForUpdate(UUID memberId) {
        return requireActive(memberRepository.findForUpdateById(memberId));
    }

    private static Member requireActive(Optional<Member> found) {
        Member member = found
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_REGISTERED));
        return switch (member.getStatus()) {
            case ACTIVE -> member;
            case WITHDRAWN -> throw new BusinessException(ErrorCode.AUTH_WITHDRAWN_USER);
            case SUSPENDED -> throw new BusinessException(ErrorCode.AUTH_SUSPENDED_USER);
        };
    }
}
