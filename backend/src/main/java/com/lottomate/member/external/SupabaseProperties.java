package com.lottomate.member.external;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** @param secretKey 계정을 삭제할 수 있는 관리자 키. 로그나 응답에 남기지 않는다. */
@ConfigurationProperties("app.supabase")
record SupabaseProperties(String url, String secretKey) {

    @Override
    public String toString() {
        return "SupabaseProperties[url=" + url + "]";
    }
}
