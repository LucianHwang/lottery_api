package com.lottomate.lottonumber;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lottomate.common.api.PageResponse;
import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.DrawCalendar;
import com.lottomate.draw.DrawService;
import com.lottomate.draw.LottoDraw;
import com.lottomate.lottonumber.dto.LottoResultResponse;
import com.lottomate.lottonumber.dto.MyDrawResultsResponse;
import com.lottomate.lottonumber.dto.ResultDrawResponse;
import com.lottomate.member.MemberService;

/** 저장한 번호를 당첨번호와 맞춰 보고 결과를 돌려준다. */
@Service
@Transactional(readOnly = true)
public class MemberLottoResultService {

    private static final Logger log = LoggerFactory.getLogger(MemberLottoResultService.class);

    private final MemberLottoResultRepository resultRepository;
    private final MemberLottoNumberRepository numberRepository;
    private final DrawService drawService;
    private final MemberService memberService;
    private final Clock clock;

    public MemberLottoResultService(MemberLottoResultRepository resultRepository,
            MemberLottoNumberRepository numberRepository, DrawService drawService, MemberService memberService,
            Clock clock) {
        this.resultRepository = resultRepository;
        this.numberRepository = numberRepository;
        this.drawService = drawService;
        this.memberService = memberService;
        this.clock = clock;
    }

    /**
     * 아직 계산하지 않은 모든 회원의 결과를 저장한다. 지난주를 놓쳤으면 그 회차도 함께 계산하고,
     * 이미 계산한 결과는 건드리지 않으므로 여러 번 실행해도 된다.
     */
    @Transactional
    public void checkAll() {
        List<Integer> drawNos = numberRepository.findDrawNosToCheck();
        OffsetDateTime now = OffsetDateTime.now(clock);
        for (LottoDraw draw : drawService.findAll(drawNos)) {
            List<MemberLottoResult> results = numberRepository.findAllToCheck(draw.getDrawNo()).stream()
                    .map(number -> new MemberLottoResult(number, draw, now))
                    .toList();
            resultRepository.saveAll(results);
            log.info("{}회 결과를 번호 {}개에 대해 계산했다.", draw.getDrawNo(), results.size());
        }
    }

    /**
     * 이미 추첨한 회차의 용지를 등록했을 때 바로 계산한다. 당첨번호가 아직 저장되지 않았으면 나중에 {@link #checkAll()}이 계산한다.
     *
     * @return 번호 ID별 결과
     */
    @Transactional
    Map<Long, MemberLottoResult> check(List<MemberLottoNumber> numbers, int drawNo) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        List<MemberLottoResult> results = drawService.findAll(List.of(drawNo)).stream()
                .flatMap(draw -> numbers.stream().map(number -> new MemberLottoResult(number, draw, now)))
                .toList();
        resultRepository.saveAll(results);
        return results.stream()
                .collect(Collectors.toMap(result -> result.getLottoNumber().getId(), Function.identity()));
    }

    /** 내 결과가 있는 회차. 최신 회차부터 돌려준다. */
    public List<ResultDrawResponse> getDraws(UUID memberId) {
        memberService.getActive(memberId);
        return resultRepository.summarizeByDraw(memberId).stream()
                .map(draw -> new ResultDrawResponse(draw.getDrawNo(), DrawCalendar.drawDateOf(draw.getDrawNo()),
                        draw.getCheckedCount(), draw.getWonCount()))
                .toList();
    }

    public MyDrawResultsResponse getByDraw(UUID memberId, int drawNo) {
        memberService.getActive(memberId);
        LottoDraw draw = drawService.findAll(List.of(drawNo)).stream().findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.DRAW_NOT_FOUND));
        return MyDrawResultsResponse.of(draw, resultRepository.findAllOf(memberId, drawNo));
    }

    /** 번호 하나의 회차별 결과. 내 번호인지는 부르는 쪽에서 먼저 확인한다. */
    PageResponse<LottoResultResponse> getByNumber(long lottoNumberId, int page, int size) {
        Page<MemberLottoResult> results = resultRepository
                .findByLottoNumberIdOrderByDrawNoDesc(lottoNumberId, PageRequest.of(page, size));
        Map<Integer, LottoDraw> draws = drawService
                .findAll(results.stream().map(MemberLottoResult::getDrawNo).toList()).stream()
                .collect(Collectors.toMap(LottoDraw::getDrawNo, Function.identity()));
        return PageResponse.from(results.map(result -> LottoResultResponse.of(result, draws.get(result.getDrawNo()))));
    }

    /** 번호 ID별 가장 최근 결과. 아직 결과가 없는 번호는 들어 있지 않다. */
    Map<Long, MemberLottoResult> findLatest(Collection<Long> lottoNumberIds) {
        return resultRepository.findLatestOf(lottoNumberIds).stream()
                .collect(Collectors.toMap(result -> result.getLottoNumber().getId(), Function.identity()));
    }
}
