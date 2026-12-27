package com.lottomate.lottonumber;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** 삭제한 번호의 결과는 데이터만 남기고 화면에는 보여주지 않는다. */
public interface MemberLottoResultRepository extends JpaRepository<MemberLottoResult, Long> {

    /** 번호마다 가장 최근 회차의 결과. 번호 하나씩 묻지 않고 한 번에 조회한다. */
    @Query("""
            select r from MemberLottoResult r
            where r.lottoNumber.id in :lottoNumberIds
              and r.drawNo = (select max(other.drawNo) from MemberLottoResult other
                              where other.lottoNumber = r.lottoNumber)""")
    List<MemberLottoResult> findLatestOf(Collection<Long> lottoNumberIds);

    Page<MemberLottoResult> findByLottoNumberIdOrderByDrawNoDesc(long lottoNumberId, Pageable pageable);

    /** 한 회차의 내 결과. 높은 등수, 많이 맞은 번호 순서 */
    @Query("""
            select r from MemberLottoResult r join fetch r.lottoNumber n
            where r.memberId = :memberId and r.drawNo = :drawNo and n.deletedAt is null
            order by case when r.rank is null then 9 else r.rank end, r.matchedCount desc, n.id desc""")
    List<MemberLottoResult> findAllOf(UUID memberId, int drawNo);

    /** 내 결과가 있는 회차와 회차별 개수. 최신 회차부터 */
    @Query("""
            select r.drawNo as drawNo, count(r) as checkedCount, count(r.rank) as wonCount
            from MemberLottoResult r join r.lottoNumber n
            where r.memberId = :memberId and n.deletedAt is null
            group by r.drawNo
            order by r.drawNo desc""")
    List<DrawSummary> summarizeByDraw(UUID memberId);

    interface DrawSummary {
        int getDrawNo();

        long getCheckedCount();

        long getWonCount();
    }
}
