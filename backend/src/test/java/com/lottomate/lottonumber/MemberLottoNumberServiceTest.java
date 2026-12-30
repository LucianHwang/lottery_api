package com.lottomate.lottonumber;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.lottonumber.dto.LottoNumberRequest;
import com.lottomate.lottonumber.dto.LottoNumberResponse;
import com.lottomate.lottonumber.dto.TicketScanResponse;
import com.lottomate.member.MemberService;

/** 2026-12-28(월) 기준. 다음 회차는 1257회다. */
class MemberLottoNumberServiceTest {

    private static final UUID MEMBER = UUID.fromString("3f2b8c1e-5d4a-4c7b-9e21-6a0f5b7d8c90");
    private static final UUID OTHER = UUID.fromString("9a1d7e52-0c3b-4f68-8b14-2e6c5a90d7f3");
    private static final List<Integer> NUMBERS = List.of(5, 8, 25, 31, 41, 44);

    private final MemberLottoNumberRepository repository = mock(MemberLottoNumberRepository.class);
    private final MemberLottoResultService resultService = mock(MemberLottoResultService.class);
    private final MemberService memberService = mock(MemberService.class);
    private final MemberLottoNumberService service = new MemberLottoNumberService(repository, resultService,
            memberService,            Clock.fixed(Instant.parse("2026-12-28T03:00:00Z"), ZoneId.of("Asia/Seoul")));

    @BeforeEach
    void setUp() {
        given(repository.saveAndFlush(any())).willAnswer(call -> {
            ReflectionTestUtils.setField(call.<Object>getArgument(0), "id", 1L);
            return call.getArgument(0);
        });
        given(repository.saveAllAndFlush(any())).willAnswer(call -> {
            List<MemberLottoNumber> numbers = call.getArgument(0);
            for (int i = 0; i < numbers.size(); i++) {
                ReflectionTestUtils.setField(numbers.get(i), "id", i + 1L);
            }
            return numbers;
        });
    }

    @Test
    @DisplayName("번호를 오름차순으로 정렬하고, 매주 확인하면 회차를 비운다")
    void createsWeeklyNumber() {
        LottoNumberResponse saved = service.create(MEMBER, weekly(List.of(44, 5, 31, 8, 41, 25), 1257));

        assertThat(saved.numbers()).containsExactly(5, 8, 25, 31, 41, 44);
        assertThat(saved.repeatWeekly()).isTrue();
        assertThat(saved.targetDrawNo()).isNull();
        assertThat(saved.drawn()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(ints = {1257, 1261})
    @DisplayName("한 회차만 확인하면 앞으로 추첨할 5개 회차에서 고른다")
    void createsNumberForUpcomingDraw(int drawNo) {
        LottoNumberResponse saved = service.create(MEMBER, once(drawNo));

        assertThat(saved.targetDrawNo()).isEqualTo(drawNo);
        assertThat(saved.targetDrawDate()).isEqualTo(LocalDate.of(2027, 1, 2).plusWeeks(drawNo - 1257));
        assertThat(saved.repeatWeekly()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(ints = {1256, 1262})
    @DisplayName("추첨이 끝난 회차와 너무 먼 회차는 고를 수 없다")
    void rejectsOtherDraws(int drawNo) {
        assertError(() -> service.create(MEMBER, once(drawNo)), ErrorCode.LOTTO_NUMBER_DRAW_NOT_SELECTABLE);
    }

    @Test
    @DisplayName("매주 확인도 아니고 회차도 없으면 저장하지 않는다")
    void rejectsMissingDraw() {
        assertError(() -> service.create(MEMBER, once(null)), ErrorCode.COMMON_VALIDATION_ERROR);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("번호의 개수, 범위, 중복을 확인한다")
    void rejectsInvalidNumbers() {
        assertError(() -> service.create(MEMBER, weekly(List.of(1, 2, 3, 4, 5), null)),
                ErrorCode.LOTTO_NUMBER_INVALID_COUNT);
        assertError(() -> service.create(MEMBER, weekly(List.of(0, 2, 3, 4, 5, 6), null)),
                ErrorCode.LOTTO_NUMBER_OUT_OF_RANGE);
        assertError(() -> service.create(MEMBER, weekly(List.of(1, 2, 3, 4, 5, 46), null)),
                ErrorCode.LOTTO_NUMBER_OUT_OF_RANGE);
        assertError(() -> service.create(MEMBER, weekly(List.of(1, 1, 3, 4, 5, 6), null)),
                ErrorCode.LOTTO_NUMBER_DUPLICATED);
    }

    @Test
    @DisplayName("앞으로 확인할 번호가 100개면 더 저장하지 않는다")
    void rejectsOverLimit() {
        given(repository.countToCheck(MEMBER, 1257)).willReturn(99L, 100L);

        service.create(MEMBER, weekly(NUMBERS, null));
        assertError(() -> service.create(MEMBER, weekly(NUMBERS, null)), ErrorCode.LOTTO_NUMBER_LIMIT_EXCEEDED);
    }

    @Test
    @DisplayName("100개가 찼어도 이미 확인할 번호는 고칠 수 있다")
    void updatesWhenFull() {
        given(repository.countToCheck(any(), anyInt())).willReturn(100L);
        stored(MEMBER, 1257);

        assertThat(service.update(MEMBER, 1, weekly(NUMBERS, null)).repeatWeekly()).isTrue();
    }

    @Test
    @DisplayName("추첨이 끝난 번호는 회차를 그대로 두면 고칠 수 있고, 다시 확인하게 바꾸면 개수를 센다")
    void updatesDrawnNumber() {
        given(repository.countToCheck(any(), anyInt())).willReturn(100L);
        stored(MEMBER, 1256);

        assertThat(service.update(MEMBER, 1, once(1256)).drawn()).isTrue();
        assertError(() -> service.update(MEMBER, 1, once(1257)), ErrorCode.LOTTO_NUMBER_LIMIT_EXCEEDED);
    }

    @Test
    @DisplayName("번호나 회차를 고치면 다음 추첨부터 확인하고, 이름만 고치면 그대로 둔다")
    void checksChangedNumberFromNextDraw() {
        MemberLottoNumber number = stored(MEMBER, null);

        service.update(MEMBER, 1, new LottoNumberRequest("이름만 고침", NUMBERS, null, true, null));
        assertThat(number.getCheckFromDrawNo()).isEqualTo(1250);

        service.update(MEMBER, 1, weekly(List.of(1, 2, 3, 4, 5, 6), null));
        assertThat(number.getCheckFromDrawNo()).isEqualTo(1257);
    }

    @Test
    @DisplayName("지난 번호를 매주 확인으로 바꿔도 그 사이의 회차는 확인하지 않는다")
    void doesNotCheckPastDrawsAfterChangingSchedule() {
        MemberLottoNumber number = stored(MEMBER, 1250);

        service.update(MEMBER, 1, weekly(NUMBERS, null));

        assertThat(number.isRepeatWeekly()).isTrue();
        assertThat(number.getCheckFromDrawNo()).isEqualTo(1257);
    }

    @Test
    @DisplayName("번호를 고치면 예전 번호의 결과를 최근 결과로 보여주지 않는다")
    void hidesResultOfOldNumbers() {
        MemberLottoNumber number = stored(MEMBER, null);
        MemberLottoResult result = new MemberLottoResult(number, TestDraws.draw1256(), null);
        given(resultService.findLatest(any())).willReturn(Map.of(number.getId(), result));

        assertThat(service.get(MEMBER, 1).latestResult().drawNo()).isEqualTo(1256);
        assertThat(service.update(MEMBER, 1, weekly(List.of(1, 2, 3, 4, 5, 6), null)).latestResult()).isNull();
    }

    @Test
    @DisplayName("다른 회원의 번호는 보거나 고치거나 지울 수 없다")
    void rejectsOthersNumber() {
        MemberLottoNumber number = stored(OTHER, 1257);

        assertError(() -> service.get(MEMBER, 1), ErrorCode.LOTTO_NUMBER_ACCESS_DENIED);
        assertError(() -> service.update(MEMBER, 1, weekly(NUMBERS, null)), ErrorCode.LOTTO_NUMBER_ACCESS_DENIED);
        assertError(() -> service.delete(MEMBER, 1), ErrorCode.LOTTO_NUMBER_ACCESS_DENIED);
        assertError(() -> service.getResults(MEMBER, 1, 0, 10), ErrorCode.LOTTO_NUMBER_ACCESS_DENIED);
        assertThat(number.getDeletedAt()).isNull();
        assertThat(number.isRepeatWeekly()).isFalse();
    }

    @Test
    @DisplayName("삭제하면 시각만 남기고, 없는 번호는 LOTTO_NUMBER_NOT_FOUND")
    void deletes() {
        MemberLottoNumber number = stored(MEMBER, 1257);

        service.delete(MEMBER, 1);

        assertThat(number.getDeletedAt()).isNotNull();
        assertError(() -> service.delete(MEMBER, 2), ErrorCode.LOTTO_NUMBER_NOT_FOUND);
    }

    @Test
    @DisplayName("용지의 게임마다 회차와 순서로 이름을 붙여 그 회차만 확인하게 저장한다")
    void scansTicket() {
        TicketScanResponse saved = service.scan(MEMBER, ticket(1257));

        assertThat(saved.drawNo()).isEqualTo(1257);
        assertThat(saved.drawDate()).isEqualTo(LocalDate.of(2027, 1, 2));
        assertThat(saved.drawn()).isFalse();
        assertThat(saved.numbers()).extracting(LottoNumberResponse::title).containsExactly("1257회 A", "1257회 B");
        // 목록은 ID가 큰 번호부터 보여주므로 A의 ID가 더 커야 한다.
        assertThat(saved.numbers()).extracting(LottoNumberResponse::id).containsExactly(2L, 1L);
        assertThat(saved.numbers()).allSatisfy(number -> {
            assertThat(number.targetDrawNo()).isEqualTo(1257);
            assertThat(number.repeatWeekly()).isFalse();
        });
        verify(resultService, never()).check(any(), anyInt());
    }

    @Test
    @DisplayName("이미 추첨한 회차의 용지는 그 회차부터 확인하고 결과를 함께 돌려준다")
    void scansDrawnTicket() {
        given(resultService.check(anyList(), anyInt())).willAnswer(call -> {
            List<MemberLottoNumber> numbers = call.getArgument(0);
            assertThat(numbers).extracting(MemberLottoNumber::getCheckFromDrawNo).containsOnly(1256);
            return Map.of(numbers.get(0).getId(), new MemberLottoResult(numbers.get(0), TestDraws.draw1256(), null));
        });

        TicketScanResponse saved = service.scan(MEMBER, ticket(1256));

        assertThat(saved.drawn()).isTrue();
        assertThat(saved.numbers().get(0).latestResult().drawNo()).isEqualTo(1256);
        // 당첨번호가 아직 없으면 결과 없이 저장한다.
        assertThat(saved.numbers().get(1).latestResult()).isNull();
    }

    @Test
    @DisplayName("용지는 지난 53개 회차와 앞으로 추첨할 5개 회차만 등록할 수 있다")
    void limitsDrawsOfTicket() {
        assertThat(service.scan(MEMBER, ticket(1204)).numbers()).hasSize(2);
        assertThat(service.scan(MEMBER, ticket(1261)).numbers()).hasSize(2);
        assertError(() -> service.scan(MEMBER, ticket(1203)), ErrorCode.LOTTO_NUMBER_DRAW_NOT_SELECTABLE);
        assertError(() -> service.scan(MEMBER, ticket(1262)), ErrorCode.LOTTO_NUMBER_DRAW_NOT_SELECTABLE);
    }

    @Test
    @DisplayName("이미 등록한 용지는 다시 저장하지 않는다")
    void rejectsSavedTicket() {
        given(repository.existsByMemberIdAndTicketHashAndDeletedAtIsNull(MEMBER,
                LottoTicket.parse(ticket(1257)).hash())).willReturn(true);

        assertError(() -> service.scan(MEMBER, ticket(1257)), ErrorCode.LOTTO_QR_ALREADY_SAVED);
        verify(repository, never()).saveAllAndFlush(any());
    }

    @Test
    @DisplayName("용지의 게임을 모두 저장할 자리가 없으면 하나도 저장하지 않는다")
    void rejectsTicketOverLimit() {
        given(repository.countToCheck(MEMBER, 1257)).willReturn(98L, 99L);
        given(repository.countByMemberIdAndTargetDrawNoAndDeletedAtIsNull(MEMBER, 1256)).willReturn(98L, 99L);

        for (int drawNo : List.of(1257, 1256)) {
            assertThat(service.scan(MEMBER, ticket(drawNo)).numbers()).hasSize(2);
            assertError(() -> service.scan(MEMBER, ticket(drawNo)), ErrorCode.LOTTO_NUMBER_LIMIT_EXCEEDED);
        }
    }

    /** 2게임을 산 용지 */
    private static String ticket(int drawNo) {
        return "https://qr.dhlottery.co.kr/?v=" + drawNo + "q070914222737q041024252629"
                + "n000000000000".repeat(3) + "000000000000000000";
    }

    private MemberLottoNumber stored(UUID memberId, Integer targetDrawNo) {
        MemberLottoNumber number = new MemberLottoNumber(memberId, "번호", NUMBERS, targetDrawNo, null, 1250);
        ReflectionTestUtils.setField(number, "id", 1L);
        given(repository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(number));
        return number;
    }

    private static LottoNumberRequest weekly(List<Integer> numbers, Integer targetDrawNo) {
        return new LottoNumberRequest("매주 쓰는 번호", numbers, targetDrawNo, true, null);
    }

    private static LottoNumberRequest once(Integer targetDrawNo) {
        return new LottoNumberRequest("한 번 쓰는 번호", NUMBERS, targetDrawNo, false, null);
    }

    private static void assertError(ThrowingCallable call, ErrorCode expected) {
        assertThatThrownBy(call).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.errorCode()).isEqualTo(expected));
    }
}
