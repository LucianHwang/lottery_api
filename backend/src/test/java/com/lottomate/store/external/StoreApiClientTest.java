package com.lottomate.store.external;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;

import tools.jackson.databind.json.JsonMapper;

class StoreApiClientTest {

    private static final String URL = "https://lotto.test/prchsplcsrch/selectLtShp.do?l645LtNtslYn=Y&pageNum=2";

    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://lotto.test");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final StoreApiClient client = new StoreApiClient(builder.build(), JsonMapper.builder().build());

    @Test
    @DisplayName("판매점을 읽고 이름과 주소의 앞뒤 공백을 없앤다")
    void readsStores() {
        respond(page("\"대전 유성구 학하복용서로 31 \"", "36.339911", "127.309"));

        StorePage page = client.fetchPage(2);

        assertThat(page.total()).isEqualTo(9015);
        assertThat(page.stores()).singleElement().satisfies(store -> {
            assertThat(store.sourceStoreId()).isEqualTo("13020004");
            assertThat(store.storeName()).isEqualTo("힐링로또");
            assertThat(store.phoneNumber()).isNull();
            assertThat(store.region()).isEqualTo("대전");
            assertThat(store.eupmyeondong()).isEqualTo("학하동");
            assertThat(store.address()).isEqualTo("대전 유성구 학하복용서로 31");
            assertThat(store.latitude()).isEqualByComparingTo("36.339911");
            assertThat(store.longitude()).isEqualByComparingTo("127.309");
        });
    }

    @Test
    @DisplayName("도로명 주소가 없으면 지번 주소를 쓰고, 좌표 0은 없는 것으로 본다")
    void fallsBackToLotAddress() {
        respond(page("null", "0", "0.0"));

        assertThat(client.fetchPage(2).stores()).singleElement().satisfies(store -> {
            assertThat(store.address()).isEqualTo("대전 유성구 학하동 723-2");
            assertThat(store.latitude()).isNull();
            assertThat(store.longitude()).isNull();
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"<html></html>", "{\"data\":null}", "{\"data\":{\"list\":[]}}"})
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
        assertThatThrownBy(() -> client.fetchPage(2)).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.errorCode()).isEqualTo(ErrorCode.STORE_EXTERNAL_API_FAILED));
    }

    private void respond(String body) {
        server.expect(requestTo(URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }

    private static String page(String roadAddress, String latitude, String longitude) {
        return """
                {"data":{"total":9015,"list":[{"ltShpId":"13020004","conmNm":" 힐링로또","shpTelno":null,
                "tm1BplcLctnAddr":"대전","tm2BplcLctnAddr":"유성구","tm3BplcLctnAddr":"학하동 ","tm4BplcLctnAddr":null,
                "bplcLctnDaddr":"723-2","bplcRdnmDaddr":%s,"l645LtNtslYn":"Y","shpLat":%s,"shpLot":%s}]}}"""
                .formatted(roadAddress, latitude, longitude);
    }
}
