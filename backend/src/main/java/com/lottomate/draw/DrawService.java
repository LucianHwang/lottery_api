package com.lottomate.draw;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lottomate.common.api.PageResponse;
import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.dto.DrawDetailResponse;
import com.lottomate.draw.dto.DrawResponse;
import com.lottomate.draw.dto.UpcomingDrawResponse;
import com.lottomate.draw.external.FetchedDraw;
import com.lottomate.store.WinningStoreService;

@Service
@Transactional(readOnly = true)
public class DrawService {

    /** 번호를 저장할 때 고를 수 있는 앞으로의 회차 수 */
    public static final int UPCOMING_DRAWS = 5;

    private final LottoDrawRepository lottoDrawRepository;
    private final WinningStoreService winningStoreService;
    private final Clock clock;

    public DrawService(LottoDrawRepository lottoDrawRepository, WinningStoreService winningStoreService, Clock clock) {
        this.lottoDrawRepository = lottoDrawRepository;
        this.winningStoreService = winningStoreService;
        this.clock = clock;
    }

    /** 추첨이 끝난 회차 중 가장 최근 회차 */
    public DrawResponse getLatest() {
        return lottoDrawRepository.findFirstByDrawStatusOrderByDrawNoDesc(DrawStatus.PRIZE_CONFIRMED)
                .map(this::toResponse)
                .orElseThrow(() -> new BusinessException(ErrorCode.DRAW_NOT_FOUND));
    }

    /** 회차 하나. 아직 추첨하지 않은 회차면 번호와 당첨금 없이 추첨일만 돌려준다. */
    public DrawDetailResponse getDraw(int drawNo) {
        Optional<LottoDraw> stored = findAll(List.of(drawNo)).stream().findFirst();
        if (stored.isPresent()) {
            return DrawDetailResponse.from(toResponse(stored.get()));
        }
        if (drawNo < DrawCalendar.nextDrawNo(LocalDateTime.now(clock))) {
            throw new BusinessException(ErrorCode.DRAW_NOT_FOUND);
        }
        return DrawDetailResponse.notDrawn(drawNo, DrawCalendar.drawDateOf(drawNo));
    }

    /** 추첨이 끝난 회차 목록. 최신 회차부터 돌려준다. */
    public PageResponse<DrawResponse> getDraws(int page, int size) {
        Page<LottoDraw> draws = lottoDrawRepository
                .findByDrawStatusOrderByDrawNoDesc(DrawStatus.PRIZE_CONFIRMED, PageRequest.of(page, size));
        Set<Integer> withStores = findDrawNosWithStores(draws.getContent());
        return PageResponse.from(draws.map(draw -> DrawResponse.from(draw, withStores.contains(draw.getDrawNo()))));
    }

    /** 아직 추첨하지 않은 회차. 가까운 회차부터 돌려준다. */
    public List<UpcomingDrawResponse> getUpcoming() {
        int nextDrawNo = DrawCalendar.nextDrawNo(LocalDateTime.now(clock));
        return IntStream.range(nextDrawNo, nextDrawNo + UPCOMING_DRAWS)
                .mapToObj(drawNo -> new UpcomingDrawResponse(drawNo, DrawCalendar.drawDateOf(drawNo)))
                .toList();
    }

    private DrawResponse toResponse(LottoDraw draw) {
        return DrawResponse.from(draw, !findDrawNosWithStores(List.of(draw)).isEmpty());
    }

    /** 회차마다 묻지 않고 한 번에 조회한다. */
    private Set<Integer> findDrawNosWithStores(List<LottoDraw> draws) {
        return winningStoreService.findDrawNosWithStores(draws.stream().map(LottoDraw::getDrawNo).toList());
    }

    /** 범위 안에 저장된 회차의 당첨자 수 */
    public Map<Integer, WinnerCounts> findWinnerCounts(int fromDrawNo, int toDrawNo) {
        return lottoDrawRepository
                .findByDrawNoBetweenAndDrawStatus(fromDrawNo, toDrawNo, DrawStatus.PRIZE_CONFIRMED).stream()
                .collect(Collectors.toMap(LottoDraw::getDrawNo, LottoDraw::getWinnerCounts));
    }

    /** 추첨 결과가 저장된 회차를 번호로 찾는다. 없는 회차는 빠진다. */
    public List<LottoDraw> findAll(Collection<Integer> drawNos) {
        return lottoDrawRepository.findByDrawNoInAndDrawStatus(drawNos, DrawStatus.PRIZE_CONFIRMED);
    }

    /** 저장된 가장 최근 회차 번호 */
    public Optional<Integer> findLatestDrawNo() {
        return lottoDrawRepository.findFirstByDrawStatusOrderByDrawNoDesc(DrawStatus.PRIZE_CONFIRMED)
                .map(LottoDraw::getDrawNo);
    }

    /** 회차 번호를 기준으로 새로 저장하거나 갱신한다. */
    @Transactional
    public void saveAll(List<FetchedDraw> fetchedDraws) {
        Map<Integer, LottoDraw> stored = lottoDrawRepository
                .findByDrawNoIn(fetchedDraws.stream().map(FetchedDraw::drawNo).toList()).stream()
                .collect(Collectors.toMap(LottoDraw::getDrawNo, Function.identity()));
        List<LottoDraw> draws = fetchedDraws.stream().map(fetched -> {
            LottoDraw draw = stored.getOrDefault(fetched.drawNo(), new LottoDraw(fetched.drawNo()));
            draw.applyResult(fetched.drawDate(), fetched.numbers(), fetched.bonusNumber(), fetched.prizes(),
                    fetched.winnerCounts(), fetched.rawResponse());
            return draw;
        }).toList();
        lottoDrawRepository.saveAll(draws);
    }
}
