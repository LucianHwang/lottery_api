package com.lottomate.draw.external;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.PrizeAmounts;
import com.lottomate.draw.WinnerCounts;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** 동행복권 회차 결과 API */
@Component
public class DrawApiClient {

    private final RestClient restClient;
    private final JsonMapper jsonMapper;

    public DrawApiClient(RestClient restClient, JsonMapper jsonMapper) {
        this.restClient = restClient;
        this.jsonMapper = jsonMapper;
    }

    /**
     * 범위 안의 회차 결과를 한 번에 가져온다. 추첨 전 회차는 결과에 없다.
     * 추첨은 했지만 당첨금이 아직 정해지지 않은 회차도 뺀다.
     */
    public List<FetchedDraw> fetch(int fromDrawNo, int toDrawNo) {
        try {
            String body = restClient.get()
                    .uri("/lt645/selectPstLt645Info.do?srchStrLtEpsd={from}&srchEndLtEpsd={to}", fromDrawNo, toDrawNo)
                    .retrieve()
                    .body(String.class);
            JsonNode list = body == null ? null : jsonMapper.readTree(body).path("data").path("list");
            if (list == null || !list.isArray()) {
                throw new BusinessException(ErrorCode.DRAW_EXTERNAL_API_FAILED);
            }
            return list.valueStream()
                    .map(this::toFetchedDraw)
                    .filter(draw -> draw.prizes().rank3() > 0)
                    .toList();
        } catch (RestClientException | JacksonException | DateTimeException ex) {
            throw new BusinessException(ErrorCode.DRAW_EXTERNAL_API_FAILED, ex);
        }
    }

    private FetchedDraw toFetchedDraw(JsonNode node) {
        DrawApiItem item = jsonMapper.treeToValue(node, DrawApiItem.class);
        return new FetchedDraw(item.ltEpsd(),
                LocalDate.parse(item.ltRflYmd(), DateTimeFormatter.BASIC_ISO_DATE),
                List.of(item.tm1WnNo(), item.tm2WnNo(), item.tm3WnNo(), item.tm4WnNo(), item.tm5WnNo(), item.tm6WnNo()),
                item.bnsWnNo(),
                new PrizeAmounts(item.rnk1WnAmt(), item.rnk2WnAmt(), item.rnk3WnAmt()),
                new WinnerCounts(item.rnk1WnNope(), item.rnk2WnNope(), item.rnk3WnNope()),
                node.toString());
    }

    /**
     * @param ltEpsd 회차
     * @param ltRflYmd 추첨일(yyyyMMdd)
     * @param rnk1WnAmt 1등 한 명당 당첨금
     * @param rnk1WnNope 1등 당첨자 수
     */
    record DrawApiItem(
            int ltEpsd,
            String ltRflYmd,
            int tm1WnNo,
            int tm2WnNo,
            int tm3WnNo,
            int tm4WnNo,
            int tm5WnNo,
            int tm6WnNo,
            int bnsWnNo,
            long rnk1WnAmt,
            long rnk2WnAmt,
            long rnk3WnAmt,
            int rnk1WnNope,
            int rnk2WnNope,
            int rnk3WnNope) {
    }
}
