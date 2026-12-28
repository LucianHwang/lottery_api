package com.lottomate.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InOrder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.member.external.SupabaseAuthClient;

class MemberServiceTest {

    private static final UUID ID = UUID.fromString("3f2b8c1e-5d4a-4c7b-9e21-6a0f5b7d8c90");

    private final MemberRepository repository = mock(MemberRepository.class);
    private final SupabaseAuthClient supabaseAuthClient = mock(SupabaseAuthClient.class);
    private final MemberService service = new MemberService(repository, supabaseAuthClient, Clock.systemUTC());

    @Test
    @DisplayName("토큰의 회원 ID로 이용 중인 회원을 등록한다")
    void registers() {
        given(repository.saveAndFlush(any())).willAnswer(call -> call.getArgument(0));

        Member member = service.register(ID, "로또친구");

        assertThat(member.getId()).isEqualTo(ID);
        assertThat(member.getNickname()).isEqualTo("로또친구");
        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
    }

    @Test
    @DisplayName("이미 등록된 회원은 덮어쓰지 않는다")
    void rejectsRegisteredMember() {
        given(repository.existsById(ID)).willReturn(true);

        assertError(() -> service.register(ID, "새 이름"), ErrorCode.MEMBER_ALREADY_EXISTS);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("같은 등록 요청이 동시에 들어오면 하나는 이미 등록된 회원으로 처리한다")
    void rejectsConcurrentRegistration() {
        given(repository.saveAndFlush(any())).willThrow(new DataIntegrityViolationException("members_pkey"));

        assertError(() -> service.register(ID, "로또친구"), ErrorCode.MEMBER_ALREADY_EXISTS);
    }

    @Test
    @DisplayName("Supabase 계정만 있고 회원 정보가 없으면 MEMBER_NOT_REGISTERED")
    void rejectsUnregistered() {
        given(repository.findById(ID)).willReturn(Optional.empty());

        assertError(() -> service.getActive(ID), ErrorCode.MEMBER_NOT_REGISTERED);
    }

    @ParameterizedTest
    @CsvSource({"WITHDRAWN, AUTH_WITHDRAWN_USER", "SUSPENDED, AUTH_SUSPENDED_USER"})
    @DisplayName("탈퇴하거나 정지된 회원은 토큰이 유효해도 막는다")
    void rejectsInactive(MemberStatus status, ErrorCode expected) {
        Member member = new Member(ID, "로또친구", OffsetDateTime.now());
        ReflectionTestUtils.setField(member, "status", status);
        given(repository.findById(ID)).willReturn(Optional.of(member));

        assertError(() -> service.getActive(ID), expected);
    }

    @Test
    @DisplayName("이용 중인 회원의 닉네임을 바꾼다")
    void updatesNickname() {
        Member member = new Member(ID, "로또친구", OffsetDateTime.now());
        given(repository.findById(ID)).willReturn(Optional.of(member));

        assertThat(service.updateNickname(ID, "행운친구").getNickname()).isEqualTo("행운친구");
    }

    @Test
    @DisplayName("탈퇴한 회원의 닉네임은 바꾸지 않는다")
    void doesNotUpdateWithdrawnMember() {
        Member member = new Member(ID, "로또친구", OffsetDateTime.now());
        ReflectionTestUtils.setField(member, "status", MemberStatus.WITHDRAWN);
        given(repository.findById(ID)).willReturn(Optional.of(member));

        assertError(() -> service.updateNickname(ID, "행운친구"), ErrorCode.AUTH_WITHDRAWN_USER);
        assertThat(member.getNickname()).isEqualTo("로또친구");
    }

    @Test
    @DisplayName("탈퇴 처리를 DB에 반영한 다음 Supabase 계정을 삭제한다")
    void withdraws() {
        Member member = new Member(ID, "로또친구", OffsetDateTime.now());
        given(repository.findForUpdateById(ID)).willReturn(Optional.of(member));

        service.withdraw(ID);

        assertThat(member.getStatus()).isEqualTo(MemberStatus.WITHDRAWN);
        assertThat(member.getDeletedAt()).isNotNull();
        InOrder order = inOrder(repository, supabaseAuthClient);
        order.verify(repository).flush();
        order.verify(supabaseAuthClient).deleteUser(ID);
    }

    @ParameterizedTest
    @CsvSource({"WITHDRAWN, AUTH_WITHDRAWN_USER", "SUSPENDED, AUTH_SUSPENDED_USER"})
    @DisplayName("이미 탈퇴했거나 정지된 회원은 계정을 삭제하지 않는다")
    void doesNotDeleteInactiveMember(MemberStatus status, ErrorCode expected) {
        Member member = new Member(ID, "로또친구", OffsetDateTime.now());
        ReflectionTestUtils.setField(member, "status", status);
        given(repository.findForUpdateById(ID)).willReturn(Optional.of(member));

        assertError(() -> service.withdraw(ID), expected);
        verify(supabaseAuthClient, never()).deleteUser(any());
    }

    private static void assertError(ThrowingCallable call, ErrorCode expected) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.errorCode()).isEqualTo(expected));
    }
}
