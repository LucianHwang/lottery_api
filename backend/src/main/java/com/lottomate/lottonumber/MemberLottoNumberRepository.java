package com.lottomate.lottonumber;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MemberLottoNumberRepository extends JpaRepository<MemberLottoNumber, Long> {

    Optional<MemberLottoNumber> findByIdAndDeletedAtIsNull(Long id);

    /** 매주 확인하는 번호, 추첨이 가까운 번호, 추첨이 끝난 번호 순서 */
    @Query("""
            select n from MemberLottoNumber n
            where n.memberId = :memberId and n.deletedAt is null
            order by case when n.repeatWeekly = true then 0 when n.targetDrawNo >= :nextDrawNo then 1 else 2 end,
                     case when n.targetDrawNo >= :nextDrawNo then n.targetDrawNo else 0 end,
                     n.targetDrawNo desc,
                     n.id desc""")
    Page<MemberLottoNumber> findAllOf(UUID memberId, int nextDrawNo, Pageable pageable);

    /** 앞으로 확인할 번호의 수. 추첨이 끝난 회차의 번호와 삭제한 번호는 세지 않는다. */
    @Query("""
            select count(n) from MemberLottoNumber n
            where n.memberId = :memberId and n.deletedAt is null
              and (n.repeatWeekly = true or n.targetDrawNo >= :nextDrawNo)""")
    long countToCheck(UUID memberId, int nextDrawNo);

    /** 한 회차만 확인하는 번호의 수. 삭제한 번호는 세지 않는다. */
    long countByMemberIdAndTargetDrawNoAndDeletedAtIsNull(UUID memberId, int targetDrawNo);

    boolean existsByMemberIdAndTicketHashAndDeletedAtIsNull(UUID memberId, String ticketHash);

    /** 결과가 저장됐지만 아직 맞춰 보지 않은 번호가 있는 회차. 탈퇴한 회원의 번호는 뺀다. */
    @Query("""
            select distinct d.drawNo from LottoDraw d, MemberLottoNumber n
            where d.drawStatus = com.lottomate.draw.DrawStatus.PRIZE_CONFIRMED
              and n.deletedAt is null and n.checkFromDrawNo <= d.drawNo
              and (n.repeatWeekly = true or n.targetDrawNo = d.drawNo)
              and not exists (select m.id from Member m
                              where m.id = n.memberId and m.status = com.lottomate.member.MemberStatus.WITHDRAWN)
              and not exists (select r.id from MemberLottoResult r where r.lottoNumber = n and r.drawNo = d.drawNo)""")
    List<Integer> findDrawNosToCheck();

    /** 이 회차에 아직 맞춰 보지 않은 모든 회원의 번호. 탈퇴한 회원의 번호는 뺀다. */
    @Query("""
            select n from MemberLottoNumber n
            where n.deletedAt is null and n.checkFromDrawNo <= :drawNo
              and (n.repeatWeekly = true or n.targetDrawNo = :drawNo)
              and not exists (select m.id from Member m
                              where m.id = n.memberId and m.status = com.lottomate.member.MemberStatus.WITHDRAWN)
              and not exists (select r.id from MemberLottoResult r where r.lottoNumber = n and r.drawNo = :drawNo)""")
    List<MemberLottoNumber> findAllToCheck(int drawNo);
}
