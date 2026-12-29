package com.lottomate.store.external;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** 동행복권 회차별 당첨 판매점 API */
@Component
public class WinningStoreApiClient {

    private final RestClient restClient;
    private final JsonMapper jsonMapper;

    public WinningStoreApiClient(RestClient restClient, JsonMapper jsonMapper) {
        this.restClient = restClient;
        this.jsonMapper = jsonMapper;
    }

    /**
     * 한 회차의 1등과 2등 당첨점을 가져온다. 당첨 한 건마다 한 줄이라 같은 판매점이 여러 번 나올 수 있다.
     * 조회 등수에 all을 넣으면 1등과 2등이 함께 와서 한 번만 호출하고, 등수는 응답의 {@code wnShpRnk}로 나눈다.
     */
    public List<FetchedWinningStore> fetch(int drawNo) {
        try {
            String body = restClient.get()
                    .uri("/wnprchsplcsrch/selectLtWnShp.do?srchWnShpRnk=all&srchLtEpsd={drawNo}", drawNo)
                    .retrieve()
                    .body(String.class);
            JsonNode list = body == null ? null : jsonMapper.readTree(body).path("data").path("list");
            if (list == null || !list.isArray()) {
                throw new BusinessException(ErrorCode.STORE_EXTERNAL_API_FAILED);
            }
            return list.valueStream().map(this::toFetchedWinningStore).toList();
        } catch (RestClientException | JacksonException ex) {
            throw new BusinessException(ErrorCode.STORE_EXTERNAL_API_FAILED, ex);
        }
    }

    private FetchedWinningStore toFetchedWinningStore(JsonNode node) {
        WinningStoreApiItem item = jsonMapper.treeToValue(node, WinningStoreApiItem.class);
        return new FetchedWinningStore(item.ltShpId(), item.shpNm(), item.shpTelno(), item.storeRegion(), item.storeAddress(),
                item.shpLat(), item.shpLot(), item.wnShpRnk(), item.atmtPsvYn(), item.atmtPsvYnTxt(), node.toString());
    }

    /**
     * 폐점한 판매점은 {@code region}이 공백이고 {@code shpAddr}도 공백이거나 상세 주소만 온다. 지역은 있는데 주소만 없는 판매점도 있다.
     * 이때는 당첨 당시 주소를 쓴다.
     *
     * @param ltShpId 판매점 ID
     * @param befAddr 시/도부터 적힌 당첨 당시 주소
     * @param wnShpRnk 등수
     * @param atmtPsvYn 구매 방식 코드
     * @param shpLot 경도
     */
    record WinningStoreApiItem(
            String ltShpId,
            String shpNm,
            String shpTelno,
            String region,
            String shpAddr,
            String befAddr,
            BigDecimal shpLat,
            BigDecimal shpLot,
            int wnShpRnk,
            String atmtPsvYn,
            String atmtPsvYnTxt) {

        String storeRegion() {
            return StringUtils.hasText(region) ? region : storeAddress().split(" ", 2)[0];
        }

        String storeAddress() {
            return hasCurrentAddress() ? shpAddr : befAddr.strip().replaceAll("\\s+", " ");
        }

        private boolean hasCurrentAddress() {
            return StringUtils.hasText(region) && StringUtils.hasText(shpAddr) || !StringUtils.hasText(befAddr);
        }
    }
}
