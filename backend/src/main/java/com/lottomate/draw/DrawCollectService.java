package com.lottomate.draw;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.lottomate.draw.external.DrawApiClient;
import com.lottomate.draw.external.FetchedDraw;

/** 외부 API에서 회차 결과를 가져와 저장한다. 외부 호출이 끝난 뒤에 저장하므로 DB 연결을 오래 잡지 않는다. */
@Service
public class DrawCollectService {

    /** 저장하는 첫 회차. 당첨점을 볼 수 있는 첫 회차와 맞춘다(docs/decisions.md P4). */
    static final int FIRST_DRAW_NO = 262;

    private static final Logger log = LoggerFactory.getLogger(DrawCollectService.class);

    private final DrawApiClient drawApiClient;
    private final DrawService drawService;
    private final Clock clock;

    public DrawCollectService(DrawApiClient drawApiClient, DrawService drawService, Clock clock) {
        this.drawApiClient = drawApiClient;
        this.drawService = drawService;
        this.clock = clock;
    }

    /** 262회부터 최신 회차까지 모두 가져와 저장한다. 이미 저장된 회차는 같은 줄을 갱신하므로 여러 번 실행해도 된다. */
    public void collectAll() {
        int lastDrawNo = DrawCalendar.lastDrawNoOn(LocalDate.now(clock));
        List<FetchedDraw> fetched = drawApiClient.fetch(FIRST_DRAW_NO, lastDrawNo);
        drawService.saveAll(fetched);
        log.info("{}~{}회를 조회해 {}개 회차를 저장했다.", FIRST_DRAW_NO, lastDrawNo, fetched.size());
    }

    /**
     * 저장된 마지막 회차의 다음 회차부터 {@code targetDrawNo}회까지 저장한다. 지난주를 놓쳤으면 그 회차도 함께 채운다.
     *
     * @return {@code targetDrawNo}회의 결과를 저장했으면 true, 결과가 아직 없으면 false
     */
    public boolean collectUpTo(int targetDrawNo) {
        int fromDrawNo = drawService.findLatestDrawNo()
                .map(latest -> Math.min(latest + 1, targetDrawNo))
                .orElse(FIRST_DRAW_NO);
        List<FetchedDraw> fetched = drawApiClient.fetch(fromDrawNo, targetDrawNo);
        drawService.saveAll(fetched);
        return fetched.stream().anyMatch(draw -> draw.drawNo() == targetDrawNo);
    }
}
