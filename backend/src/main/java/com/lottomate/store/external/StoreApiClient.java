package com.lottomate.store.external;

import java.math.BigDecimal;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** 동행복권 판매점 찾기 API */
@Component
public class StoreApiClient {

    private final RestClient restClient;
    private final JsonMapper jsonMapper;

    public StoreApiClient(RestClient restClient, JsonMapper jsonMapper) {
        this.restClient = restClient;
        this.jsonMapper = jsonMapper;
    }

    /**
     * 로또 6/45를 파는 전국 판매점을 한 페이지 가져온다. 한 페이지는 10곳이며 더 크게 요청해도 10곳만 온다.
     *
     * @param pageNo 1부터. 마지막 페이지를 넘으면 빈 목록이 온다.
     */
    public StorePage fetchPage(int pageNo) {
        try {
            String body = restClient.get()
                    .uri("/prchsplcsrch/selectLtShp.do?l645LtNtslYn=Y&pageNum={pageNo}", pageNo)
                    .retrieve()
                    .body(String.class);
            JsonNode data = body == null ? null : jsonMapper.readTree(body).path("data");
            if (data == null || !data.path("total").isInt() || !data.path("list").isArray()) {
                throw new BusinessException(ErrorCode.STORE_EXTERNAL_API_FAILED);
            }
            return new StorePage(data.path("total").intValue(),
                    data.path("list").valueStream().map(this::toFetchedStore).toList());
        } catch (RestClientException | JacksonException ex) {
            throw new BusinessException(ErrorCode.STORE_EXTERNAL_API_FAILED, ex);
        }
    }

    private FetchedStore toFetchedStore(JsonNode node) {
        StoreApiItem item = jsonMapper.treeToValue(node, StoreApiItem.class);
        return new FetchedStore(item.ltShpId(), trim(item.conmNm()), trim(item.shpTelno()),
                trim(item.tm1BplcLctnAddr()), trim(item.tm3BplcLctnAddr()), item.address(),
                coordinate(item.shpLat()), coordinate(item.shpLot()));
    }

    /** 이름과 주소 끝에 공백이 붙어 오는 일이 많다. 내용이 없으면 null로 통일한다. */
    private static String trim(String value) {
        return StringUtils.hasText(value) ? value.strip() : null;
    }

    /** 0은 좌표가 없다는 뜻으로 본다. 그대로 두면 지도에서 바다 한가운데에 찍힌다. */
    private static BigDecimal coordinate(BigDecimal value) {
        return value == null || value.signum() == 0 ? null : value;
    }

    /**
     * @param ltShpId 판매점 ID. 당첨 판매점 API와 같은 값이다.
     * @param conmNm 상호
     * @param tm1BplcLctnAddr 시/도
     * @param tm2BplcLctnAddr 시/군/구
     * @param tm3BplcLctnAddr 읍/면/동
     * @param bplcLctnDaddr 지번 상세 주소
     * @param bplcRdnmDaddr 시/도부터 적힌 도로명 주소
     * @param shpLot 경도
     */
    record StoreApiItem(
            String ltShpId,
            String conmNm,
            String shpTelno,
            String tm1BplcLctnAddr,
            String tm2BplcLctnAddr,
            String tm3BplcLctnAddr,
            String bplcLctnDaddr,
            String bplcRdnmDaddr,
            BigDecimal shpLat,
            BigDecimal shpLot) {

        String address() {
            if (StringUtils.hasText(bplcRdnmDaddr)) {
                return bplcRdnmDaddr.strip();
            }
            return Stream.of(tm1BplcLctnAddr, tm2BplcLctnAddr, tm3BplcLctnAddr, bplcLctnDaddr)
                    .filter(StringUtils::hasText)
                    .map(String::strip)
                    .collect(Collectors.joining(" "));
        }
    }
}
