package com.lottomate.member.external;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.response.DefaultResponseCreator;
import org.springframework.web.client.RestClient;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;

class SupabaseAuthClientTest {

    private static final UUID ID = UUID.fromString("3f2b8c1e-5d4a-4c7b-9e21-6a0f5b7d8c90");
    private static final String BASE_URL = "https://supabase.test";

    private final RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

    @Test
    @DisplayName("관리자 키를 apikey 헤더로만 보내 계정을 삭제한다")
    void deletesUser() {
        server.expect(requestTo(BASE_URL + "/auth/v1/admin/users/" + ID))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(header("apikey", "test-key"))
                .andExpect(headerDoesNotExist("Authorization"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        client("test-key").deleteUser(ID);

        server.verify();
    }

    @Test
    @DisplayName("이미 없는 계정이면 삭제된 것으로 본다")
    void acceptsMissingUser() {
        respond(withStatus(HttpStatus.NOT_FOUND).body("{\"code\":404,\"error_code\":\"user_not_found\"}"));

        client("test-key").deleteUser(ID);

        server.verify();
    }

    @ParameterizedTest
    @ValueSource(ints = {401, 403, 404, 500})
    @DisplayName("키가 틀리거나 주소가 틀리거나 Supabase가 실패하면 알린다")
    void reportsFailure(int status) {
        respond(withStatus(HttpStatus.valueOf(status)).body("{\"message\":\"failed\"}"));

        assertFailed("test-key");
        server.verify();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    @DisplayName("관리자 키가 없으면 호출하지 않고 실패한다")
    void requiresSecretKey(String secretKey) {
        assertFailed(secretKey);
    }

    @Test
    @DisplayName("설정을 문자열로 바꿔도 관리자 키가 나오지 않는다")
    void hidesSecretKey() {
        assertThat(new SupabaseProperties(BASE_URL, "test-key").toString()).doesNotContain("test-key");
    }

    private void respond(DefaultResponseCreator response) {
        server.expect(requestTo(BASE_URL + "/auth/v1/admin/users/" + ID))
                .andRespond(response.contentType(MediaType.APPLICATION_JSON));
    }

    private void assertFailed(String secretKey) {
        assertThatThrownBy(() -> client(secretKey).deleteUser(ID)).isInstanceOfSatisfying(BusinessException.class,
                ex -> assertThat(ex.errorCode()).isEqualTo(ErrorCode.AUTH_EXTERNAL_API_FAILED));
    }

    private SupabaseAuthClient client(String secretKey) {
        return new SupabaseAuthClient(builder.build(), new SupabaseProperties(BASE_URL, secretKey));
    }
}
