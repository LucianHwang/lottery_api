package com.lottomate.lottonumber;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;

class LottoTicketTest {

    private static final String URL = "https://qr.dhlottery.co.kr/?v=";
    private static final String TAIL = "000000000000000000";
    private static final String EMPTY = "n000000000000";
    private static final String FIVE_GAMES = "1257q070914222737q041024252629q020511243141q011030353645q041215162036";

    @Test
    @DisplayName("회차와 5게임의 번호를 읽고, 뒤의 용지 정보는 번호로 읽지 않는다")
    void readsFiveGames() {
        LottoTicket ticket = LottoTicket.parse(URL + FIVE_GAMES + "123456789012345678");

        assertThat(ticket.drawNo()).isEqualTo(1257);
        assertThat(ticket.games()).containsExactly(
                List.of(7, 9, 14, 22, 27, 37),
                List.of(4, 10, 24, 25, 26, 29),
                List.of(2, 5, 11, 24, 31, 41),
                List.of(1, 10, 30, 35, 36, 45),
                List.of(4, 12, 15, 16, 20, 36));
    }

    @Test
    @DisplayName("4게임이나 1게임만 샀으면 산 게임만 읽는다")
    void readsFewerGames() {
        assertThat(LottoTicket.parse(URL + "1257q070914222737q041024252629m020511243141s011030353645" + EMPTY + TAIL)
                .games()).hasSize(4);
        assertThat(LottoTicket.parse(URL + "1257m070914222737" + EMPTY.repeat(4) + TAIL).games())
                .containsExactly(List.of(7, 9, 14, 22, 27, 37));
    }

    @Test
    @DisplayName("사지 않은 칸은 위치나 숫자와 상관없이 건너뛴다")
    void skipsEmptyGames() {
        LottoTicket ticket = LottoTicket
                .parse(URL + "1257n999999999999q041024252629" + EMPTY.repeat(3) + TAIL);

        assertThat(ticket.games()).containsExactly(List.of(4, 10, 24, 25, 26, 29));
    }

    @Test
    @DisplayName("예전 주소와 짧은 용지 정보도 읽는다")
    void readsOldFormat() {
        assertThat(LottoTicket.parse("http://m.dhlottery.co.kr/?v=" + FIVE_GAMES + "0000000000").games()).hasSize(5);
    }

    @Test
    @DisplayName("같은 용지면 주소가 달라도 구분하는 값이 같고, 번호가 같아도 다른 용지면 다르다")
    void identifiesTicket() {
        String hash = LottoTicket.parse(URL + FIVE_GAMES + TAIL).hash();

        assertThat(hash).hasSize(64)
                .isEqualTo(LottoTicket.parse("http://m.dhlottery.co.kr/?v=" + FIVE_GAMES + TAIL).hash())
                .isNotEqualTo(LottoTicket.parse(URL + FIVE_GAMES + "000000000000000001").hash());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "안녕하세요",
            "https://qr.dhlottery.co.kr/",
            "https://qr.dhlottery.co.kr/?v=",
            // 연금복권
            "https://qr.dhlottery.co.kr/?v=pd120123s1234567",
            // 다른 사이트
            "https://example.com/?v=" + FIVE_GAMES + TAIL,
            "https://dhlottery.co.kr.example.com/?v=" + FIVE_GAMES + TAIL,
            "https://fakedhlottery.co.kr/?v=" + FIVE_GAMES + TAIL,
            // 길이, 구분 글자
            URL + FIVE_GAMES,
            URL + FIVE_GAMES + TAIL + "0",
            URL + "1257x070914222737q041024252629q020511243141q011030353645q041215162036" + TAIL,
            // 범위 밖의 번호, 중복된 번호
            URL + "1257q070914222746" + "n000000000000n000000000000n000000000000n000000000000" + TAIL,
            URL + "1257q000914222737" + "n000000000000n000000000000n000000000000n000000000000" + TAIL,
            URL + "1257q070714222737" + "n000000000000n000000000000n000000000000n000000000000" + TAIL,
            // 산 게임이 없음
            URL + "1257n000000000000n000000000000n000000000000n000000000000n000000000000" + TAIL})
    @DisplayName("로또 6/45 용지의 QR이 아니면 거절한다")
    void rejectsOthers(String qrText) {
        assertThatThrownBy(() -> LottoTicket.parse(qrText)).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.errorCode()).isEqualTo(ErrorCode.LOTTO_QR_INVALID));
    }
}
