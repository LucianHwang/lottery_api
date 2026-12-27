package com.lottomate.lottonumber;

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
}
