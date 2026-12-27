package com.lottomate.lottonumber;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lottomate.common.api.PageResponse;
import com.lottomate.common.error.BusinessException;
import com.lottomate.common.error.ErrorCode;
import com.lottomate.draw.DrawCalendar;
import com.lottomate.draw.DrawService;
import com.lottomate.lottonumber.dto.LottoNumberRequest;
import com.lottomate.lottonumber.dto.LottoNumberResponse;
import com.lottomate.lottonumber.dto.LottoResultResponse;
import com.lottomate.member.MemberService;

@Service
@Transactional(readOnly = true)
public class MemberLottoNumberService {

    /** 한 사람이 앞으로 확인할 번호로 저장할 수 있는 개수 */
    static final int MAX_NUMBERS_TO_CHECK = 100;

    private final MemberLottoNumberRepository repository;
    private final MemberLottoResultService resultService;
    private final MemberService memberService;
    private final Clock clock;

    public MemberLottoNumberService(MemberLottoNumberRepository repository, MemberLottoResultService resultService,
            MemberService memberService, Clock clock) {
        this.repository = repository;
        this.resultService = resultService;
        this.memberService = memberService;
        this.clock = clock;
    }

    public PageResponse<LottoNumberResponse> getAll(UUID memberId, int page, int size) {
        memberService.getActive(memberId);
        int nextDrawNo = nextDrawNo();
        Page<MemberLottoNumber> numbers = repository.findAllOf(memberId, nextDrawNo, PageRequest.of(page, size));
        Map<Long, MemberLottoResult> latest = resultService
                .findLatest(numbers.stream().map(MemberLottoNumber::getId).toList());
        return PageResponse.from(numbers
                .map(number -> LottoNumberResponse.of(number, nextDrawNo, latest.get(number.getId()))));
    }

    public LottoNumberResponse get(UUID memberId, long id) {
        memberService.getActive(memberId);
        return toResponse(findOwn(memberId, id), nextDrawNo());
    }

    public PageResponse<LottoResultResponse> getResults(UUID memberId, long id, int page, int size) {
        memberService.getActive(memberId);
        findOwn(memberId, id);
        return resultService.getByNumber(id, page, size);
    }

    @Transactional
    public LottoNumberResponse create(UUID memberId, LottoNumberRequest request) {
        memberService.getActiveForUpdate(memberId);
        int nextDrawNo = nextDrawNo();
        checkNumbers(request.numbers());
        Integer targetDrawNo = targetDrawNo(request);
        checkSelectable(targetDrawNo, nextDrawNo);
        checkLimit(memberId, nextDrawNo);

        MemberLottoNumber number = new MemberLottoNumber(memberId, request.title(), request.numbers(), targetDrawNo,
                request.memo(), nextDrawNo);
        return LottoNumberResponse.of(repository.saveAndFlush(number), nextDrawNo, null);
    }

    @Transactional
    public LottoNumberResponse update(UUID memberId, long id, LottoNumberRequest request) {
        memberService.getActiveForUpdate(memberId);
        MemberLottoNumber number = findOwn(memberId, id);
        int nextDrawNo = nextDrawNo();
        checkNumbers(request.numbers());
        Integer targetDrawNo = targetDrawNo(request);
        // 추첨이 끝난 번호도 회차를 그대로 두면 이름과 메모를 고칠 수 있다.
        if (!Objects.equals(targetDrawNo, number.getTargetDrawNo())) {
            checkSelectable(targetDrawNo, nextDrawNo);
            // 추첨이 끝난 번호를 다시 확인할 번호로 바꾸면 개수가 하나 늘어난다.
            if (isDrawn(number.getTargetDrawNo(), nextDrawNo)) {
                checkLimit(memberId, nextDrawNo);
            }
        }

        number.change(request.title(), request.numbers(), targetDrawNo, request.memo(), nextDrawNo);
        return toResponse(repository.saveAndFlush(number), nextDrawNo);
    }

    @Transactional
    public void delete(UUID memberId, long id) {
        memberService.getActive(memberId);
        findOwn(memberId, id).delete(OffsetDateTime.now(clock));
    }

    private LottoNumberResponse toResponse(MemberLottoNumber number, int nextDrawNo) {
        return LottoNumberResponse.of(number, nextDrawNo,
                resultService.findLatest(List.of(number.getId())).get(number.getId()));
    }

    private MemberLottoNumber findOwn(UUID memberId, long id) {
        MemberLottoNumber number = repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOTTO_NUMBER_NOT_FOUND));
        if (!number.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.LOTTO_NUMBER_ACCESS_DENIED);
        }
        return number;
    }

    private void checkLimit(UUID memberId, int nextDrawNo) {
        if (repository.countToCheck(memberId, nextDrawNo) >= MAX_NUMBERS_TO_CHECK) {
            throw new BusinessException(ErrorCode.LOTTO_NUMBER_LIMIT_EXCEEDED);
        }
    }

    private int nextDrawNo() {
        return DrawCalendar.nextDrawNo(LocalDateTime.now(clock));
    }

    private static void checkNumbers(List<Integer> numbers) {
        if (numbers.size() != 6) {
            throw new BusinessException(ErrorCode.LOTTO_NUMBER_INVALID_COUNT);
        }
        if (numbers.stream().anyMatch(number -> number < 1 || number > 45)) {
            throw new BusinessException(ErrorCode.LOTTO_NUMBER_OUT_OF_RANGE);
        }
        if (new HashSet<>(numbers).size() != numbers.size()) {
            throw new BusinessException(ErrorCode.LOTTO_NUMBER_DUPLICATED);
        }
    }

    /** 확인할 회차. 매주 확인하면 {@code null}이다. */
    private static Integer targetDrawNo(LottoNumberRequest request) {
        if (request.repeatWeekly()) {
            return null;
        }
        if (request.targetDrawNo() == null) {
            throw new BusinessException(ErrorCode.COMMON_VALIDATION_ERROR);
        }
        return request.targetDrawNo();
    }

    private static void checkSelectable(Integer targetDrawNo, int nextDrawNo) {
        if (targetDrawNo != null
                && (targetDrawNo < nextDrawNo || targetDrawNo >= nextDrawNo + DrawService.UPCOMING_DRAWS)) {
            throw new BusinessException(ErrorCode.LOTTO_NUMBER_DRAW_NOT_SELECTABLE);
        }
    }

    private static boolean isDrawn(Integer targetDrawNo, int nextDrawNo) {
        return targetDrawNo != null && targetDrawNo < nextDrawNo;
    }
}
