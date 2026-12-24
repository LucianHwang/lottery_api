package com.lottomate.draw.external;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.PrizeAmounts;
import com.lottomate.draw.WinnerCounts;

import tools.jackson.databind.json.JsonMapper;

class DrawApiClientTest {

    private static final String URL = "https://lotto.test/lt645/selectPstLt645Info.do?srchStrLtEpsd=1254&srchEndLtEpsd=1255";

    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://lotto.test");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final DrawApiClient client = new DrawApiClient(builder.build(), JsonMapper.builder().build());

    @Test
    @DisplayName("회차 결과를 읽고 회차별 원본을 남긴다")
    void readsDraws() {
        respond("[" + item(1255, 1456484) + "]");

        List<FetchedDraw> draws = client.fetch(1254, 1255);

        assertThat(draws).singleElement().satisfies(draw -> {
            assertThat(draw.drawNo()).isEqualTo(1255);
            assertThat(draw.drawDate()).isEqualTo(LocalDate.of(2026, 12, 19));
            assertThat(draw.numbers()).containsExactly(4, 14, 16, 23, 31, 45);
            assertThat(draw.bonusNumber()).isEqualTo(27);
            assertThat(draw.prizes()).isEqualTo(new PrizeAmounts(2038660849L, 65162676L, 1456484L));
            assertThat(draw.winnerCounts()).isEqualTo(new WinnerCounts(14, 73, 3266));
            assertThat(draw.rawResponse()).startsWith("{").contains("\"ltEpsd\":1255", "\"rnk4WnNope\":165982");
        });
    }

    @Test
    @DisplayName("당첨금이 아직 정해지지 않은 회차는 뺀다")
    void skipsDrawWithoutPrize() {
        respond("[" + item(1254, 1596973) + "," + item(1255, 0) + "]");

        assertThat(client.fetch(1254, 1255)).extracting(FetchedDraw::drawNo).containsExactly(1254);
    }

    @Test
    @DisplayName("추첨 전 회차만 조회하면 빈 목록이다")
    void returnsEmptyBeforeDraw() {
        respond("[]");

        assertThat(client.fetch(1254, 1255)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"<html></html>", "{\"data\":null}", "{\"data\":{\"list\":[{\"ltEpsd\":1255,\"ltRflYmd\":\"2026\"}]}}"})
    @DisplayName("형식이 다른 응답은 DRAW_EXTERNAL_API_FAILED로 알린다")
    void wrapsUnexpectedBody(String body) {
        server.expect(requestTo(URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        assertFailed();
    }

    @Test
    @DisplayName("서버 오류는 DRAW_EXTERNAL_API_FAILED로 알린다")
    void wrapsServerError() {
        server.expect(requestTo(URL)).andRespond(withServerError());

        assertFailed();
    }

    private void assertFailed() {
        assertThatThrownBy(() -> client.fetch(1254, 1255)).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.errorCode()).isEqualTo(ErrorCode.DRAW_EXTERNAL_API_FAILED));
    }

    private void respond(String list) {
        server.expect(requestTo(URL)).andRespond(withSuccess(
                "{\"resultCode\":null,\"resultMessage\":null,\"data\":{\"list\":" + list + "}}",
                MediaType.APPLICATION_JSON));
    }

    private static String item(int drawNo, long rank3Prize) {
        return """
                {"ltEpsd":%d,"tm1WnNo":4,"tm2WnNo":14,"tm3WnNo":16,"tm4WnNo":23,"tm5WnNo":31,"tm6WnNo":45,"bnsWnNo":27,
                "ltRflYmd":"20261219","rnk1WnNope":14,"rnk1WnAmt":2038660849,"rnk2WnNope":73,"rnk2WnAmt":65162676,
                "rnk3WnNope":3266,"rnk3WnAmt":%d,"rnk4WnNope":165982,"rnk4WnAmt":50000}""".formatted(drawNo, rank3Prize);
    }
}
