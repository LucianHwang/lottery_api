package com.lottomate.store.external;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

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
import com.lottomate.store.SelectionType;

import tools.jackson.databind.json.JsonMapper;

class WinningStoreApiClientTest {

    private static final String URL =
            "https://lotto.test/wnprchsplcsrch/selectLtWnShp.do?srchWnShpRnk=all&srchLtEpsd=1255";

    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://lotto.test");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final WinningStoreApiClient client = new WinningStoreApiClient(builder.build(), JsonMapper.builder().build());

    @Test
    @DisplayName("1등과 2등 당첨점을 함께 읽고, 구매 방식이 비어 있으면 UNKNOWN으로 둔다")
    void readsStores() {
        respond("{\"data\":{\"total\":2,\"list\":[" + item(1, "\"Q\"", "\"자동\"") + "," + item(2, "\"N\"", "null") + "]}}");

        List<FetchedWinningStore> stores = client.fetch(1255);

        assertThat(stores).extracting(FetchedWinningStore::rank).containsExactly(1, 2);
        assertThat(stores).extracting(FetchedWinningStore::selectionType)
                .containsExactly(SelectionType.AUTO, SelectionType.UNKNOWN);
        assertThat(stores.get(0)).satisfies(store -> {
            assertThat(store.sourceStoreId()).isEqualTo("12600095");
            assertThat(store.storeName()).isEqualTo("삼월쇼핑");
            assertThat(store.region()).isEqualTo("부산");
            assertThat(store.address()).isEqualTo("부산 부산진구 가야대로784번길 33");
            assertThat(store.phoneNumber()).isNull();
            assertThat(store.latitude()).isEqualByComparingTo("35.157");
            assertThat(store.longitude()).isEqualByComparingTo("129.056");
            assertThat(store.rawResponse()).startsWith("{").contains("\"ltShpId\":\"12600095\"");
        });
    }

    @Test
    @DisplayName("폐점해서 지금 주소가 없는 판매점은 당첨 당시 주소와 그 시/도를 쓴다")
    void usesAddressAtWinForClosedStore() {
        respond("""
                {"data":{"total":1,"list":[{"shpNm":"울트라복권방","shpAddr":"    김밥천국 내","region":" ",
                "befAddr":"울산 남구 삼산동  192-1","atmtPsvYn":"N","ltShpId":"1","wnShpRnk":2,
                "shpLat":35.523354,"shpLot":129.3}]}}""");

        assertThat(client.fetch(1255)).singleElement().satisfies(store -> {
            assertThat(store.region()).isEqualTo("울산");
            assertThat(store.address()).isEqualTo("울산 남구 삼산동 192-1");
        });
    }

    @Test
    @DisplayName("지역은 있는데 주소만 없는 판매점도 당첨 당시 주소를 쓴다")
    void usesAddressAtWinWhenOnlyAddressIsMissing() {
        respond("""
                {"data":{"total":1,"list":[{"shpNm":"GS25(삼익)","shpAddr":null,"region":"대구",
                "befAddr":"대구 서구 내당동  300-1","atmtPsvYn":"N","ltShpId":"1","wnShpRnk":2,
                "shpLat":35.862475,"shpLot":128.550627}]}}""");

        assertThat(client.fetch(1255)).singleElement().satisfies(store -> {
            assertThat(store.region()).isEqualTo("대구");
            assertThat(store.address()).isEqualTo("대구 서구 내당동 300-1");
        });
    }

    @Test
    @DisplayName("아직 올라오지 않은 회차는 빈 목록이다")
    void returnsEmpty() {
        respond("{\"data\":{\"total\":0,\"list\":[]}}");

        assertThat(client.fetch(1255)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"<html></html>", "{\"data\":null}"})
    @DisplayName("형식이 다른 응답은 STORE_EXTERNAL_API_FAILED로 알린다")
    void wrapsUnexpectedBody(String body) {
        respond(body);

        assertFailed();
    }

    @Test
    @DisplayName("서버 오류는 STORE_EXTERNAL_API_FAILED로 알린다")
    void wrapsServerError() {
        server.expect(requestTo(URL)).andRespond(withServerError());

        assertFailed();
    }

    private void assertFailed() {
        assertThatThrownBy(() -> client.fetch(1255)).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.errorCode()).isEqualTo(ErrorCode.STORE_EXTERNAL_API_FAILED));
    }

    private void respond(String body) {
        server.expect(requestTo(URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }

    private static String item(int rank, String code, String text) {
        return """
                {"rnum":1,"draw":1255,"shpNm":"삼월쇼핑","shpAddr":"부산 부산진구 가야대로784번길 33","shpTelno":null,
                "region":"부산","atmtPsvYn":%s,"atmtPsvYnTxt":%s,"ltShpId":"12600095","wnShpRnk":%d,
                "shpLat":35.157,"shpLot":129.056}""".formatted(code, text, rank);
    }
}
