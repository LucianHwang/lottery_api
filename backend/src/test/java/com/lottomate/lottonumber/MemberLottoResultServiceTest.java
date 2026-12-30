package com.lottomate.lottonumber;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.util.ReflectionTestUtils;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.DrawService;
import com.lottomate.lottonumber.dto.LottoResultResponse;
import com.lottomate.lottonumber.dto.MyDrawResultsResponse;
import com.lottomate.member.MemberService;

class MemberLottoResultServiceTest {

    private static final UUID MEMBER = UUID.fromString("3f2b8c1e-5d4a-4c7b-9e21-6a0f5b7d8c90");

    private final MemberLottoResultRepository resultRepository = mock(MemberLottoResultRepository.class);
    private final MemberLottoNumberRepository numberRepository = mock(MemberLottoNumberRepository.class);
    private final DrawService drawService = mock(DrawService.class);
    private final MemberLottoResultService service = new MemberLottoResultService(resultRepository, numberRepository,
            drawService, mock(MemberService.class), Clock.systemUTC());

    @Test
    @DisplayName("아직 계산하지 않은 회차마다 번호의 결과를 저장한다")
    @SuppressWarnings("unchecked")
    void checksNumbers() {
        given(numberRepository.findDrawNosToCheck()).willReturn(List.of(1256));
        given(drawService.findAll(List.of(1256))).willReturn(List.of(TestDraws.draw1256()));
        given(numberRepository.findAllToCheck(1256)).willReturn(List.of(number(7, 10, 18, 23, 33, 40)));

        service.checkAll();

        ArgumentCaptor<List<MemberLottoResult>> saved = ArgumentCaptor.forClass(List.class);
        verify(resultRepository).saveAll(saved.capture());
        assertThat(saved.getValue()).singleElement().satisfies(result -> {
            assertThat(result.getDrawNo()).isEqualTo(1256);
            assertThat(result.getRank()).isEqualTo(5);
            assertThat(result.getPrizeAmount()).isEqualTo(5_000);
        });
    }

    @Test
    @DisplayName("용지를 등록하면 그 회차의 결과를 바로 계산하고, 당첨번호가 아직 없으면 넘어간다")
    void checksTicket() {
        MemberLottoNumber number = number(7, 10, 18, 23, 33, 40);
        ReflectionTestUtils.setField(number, "id", 3L);
        given(drawService.findAll(List.of(1256))).willReturn(List.of(TestDraws.draw1256()));

        Map<Long, MemberLottoResult> results = service.check(List.of(number), 1256);

        assertThat(results).containsOnlyKeys(3L);
        assertThat(results.get(3L).getRank()).isEqualTo(5);
        assertThat(service.check(List.of(number), 1257)).isEmpty();
    }

    @Test
    @DisplayName("번호를 고쳐도 지난 결과에는 당시 번호가 남는다")
    void keepsNumbersOfThatTime() {
        MemberLottoNumber number = number(7, 10, 18, 23, 33, 40);
        MemberLottoResult result = new MemberLottoResult(number, TestDraws.draw1256(), null);
        number.change("번호", List.of(1, 2, 3, 4, 5, 6), null, null, 1257);
        given(resultRepository.findByLottoNumberIdOrderByDrawNoDesc(anyLong(), any()))
                .willReturn(new PageImpl<>(List.of(result)));
        given(drawService.findAll(any())).willReturn(List.of(TestDraws.draw1256()));

        assertThat(service.getByNumber(1, 0, 10).content()).singleElement().satisfies(response -> {
            assertThat(response.numbers()).containsExactly(7, 10, 18, 23, 33, 40);
            assertThat(response.matchedNumbers()).containsExactly(10, 23, 40);
        });
    }

    @Test
    @DisplayName("맞은 번호에 보너스 번호는 2등일 때만 넣는다")
    void marksBonusOnlyForSecondPlace() {
        given(drawService.findAll(List.of(1256))).willReturn(List.of(TestDraws.draw1256()));
        given(resultRepository.findAllOf(MEMBER, 1256)).willReturn(List.of(
                new MemberLottoResult(number(9, 10, 15, 21, 23, 28), TestDraws.draw1256(), null),
                new MemberLottoResult(number(9, 10, 28, 33, 41, 44), TestDraws.draw1256(), null)));

        assertThat(service.getByDraw(MEMBER, 1256).results()).extracting(MyDrawResultsResponse.Item::result)
                .extracting(LottoResultResponse::matchedNumbers)
                .containsExactly(List.of(9, 10, 15, 21, 23, 28), List.of(9, 10));
    }

    @Test
    @DisplayName("저장되지 않은 회차의 결과는 DRAW_NOT_FOUND")
    void rejectsUnknownDraw() {
        assertThatThrownBy(() -> service.getByDraw(MEMBER, 9999)).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.errorCode()).isEqualTo(ErrorCode.DRAW_NOT_FOUND));
    }

    private static MemberLottoNumber number(Integer... numbers) {
        MemberLottoNumber number = new MemberLottoNumber(MEMBER, "번호", List.of(numbers), null, null, 1256);
        ReflectionTestUtils.setField(number, "id", 1L);
        return number;
    }
}
