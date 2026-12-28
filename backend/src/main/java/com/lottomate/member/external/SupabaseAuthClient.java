package com.lottomate.member.external;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;

/** Supabase Auth 관리자 API */
@Component
public class SupabaseAuthClient {

    private static final Logger log = LoggerFactory.getLogger(SupabaseAuthClient.class);

    private final RestClient restClient;
    private final String secretKey;

    SupabaseAuthClient(@Qualifier("supabase") RestClient restClient, SupabaseProperties properties) {
        this.restClient = restClient;
        this.secretKey = properties.secretKey();
    }

    /** 로그인 계정을 완전히 삭제한다. 이미 없는 계정이면 삭제된 것으로 본다. */
    public void deleteUser(UUID userId) {
        if (!StringUtils.hasText(secretKey)) {
            log.error("SUPABASE_SECRET_KEY가 없어 계정을 삭제할 수 없다.");
            throw new BusinessException(ErrorCode.AUTH_EXTERNAL_API_FAILED);
        }
        try {
            restClient.delete()
                    .uri("/auth/v1/admin/users/{userId}", userId)
                    // Secret key는 JWT가 아니라서 Authorization이 아닌 apikey 헤더로 보낸다.
                    .header("apikey", secretKey)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ex) {
            // 주소가 틀려서 난 404와 구분한다.
            if (!ex.getResponseBodyAsString().contains("user_not_found")) {
                throw new BusinessException(ErrorCode.AUTH_EXTERNAL_API_FAILED, ex);
            }
        } catch (RestClientException ex) {
            throw new BusinessException(ErrorCode.AUTH_EXTERNAL_API_FAILED, ex);
        }
    }
}
