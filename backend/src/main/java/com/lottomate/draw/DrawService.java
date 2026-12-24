package com.lottomate.draw;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lottomate.common.api.PageResponse;
import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.dto.DrawResponse;
import com.lottomate.draw.external.FetchedDraw;

@Service
@Transactional(readOnly = true)
public class DrawService {

    private final LottoDrawRepository lottoDrawRepository;

    public DrawService(LottoDrawRepository lottoDrawRepository) {
        this.lottoDrawRepository = lottoDrawRepository;
    }

    /** 추첨이 끝난 회차 중 가장 최근 회차 */
    public DrawResponse getLatest() {
        return lottoDrawRepository.findFirstByDrawStatusOrderByDrawNoDesc(DrawStatus.PRIZE_CONFIRMED)
                .map(DrawResponse::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.DRAW_NOT_FOUND));
    }

    /** 추첨이 끝난 회차 목록. 최신 회차부터 돌려준다. */
    public PageResponse<DrawResponse> getDraws(int page, int size) {
        return PageResponse.from(lottoDrawRepository
                .findByDrawStatusOrderByDrawNoDesc(DrawStatus.PRIZE_CONFIRMED, PageRequest.of(page, size))
                .map(DrawResponse::from));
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
