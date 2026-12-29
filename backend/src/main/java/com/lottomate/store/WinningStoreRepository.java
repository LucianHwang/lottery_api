package com.lottomate.store;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface WinningStoreRepository extends JpaRepository<WinningStore, Long> {

    /** 판매점을 함께 가져와 판매점마다 다시 조회하지 않게 한다. 인터넷 판매는 등수별로 맨 뒤에 둔다. */
    @Query("""
            select w from WinningStore w join fetch w.store s
            where w.drawNo = :drawNo
            order by w.winningRank, s.online, w.id
            """)
    List<WinningStore> findWithStoreByDrawNo(int drawNo);

    @Query("select distinct w.drawNo from WinningStore w where w.drawNo in :drawNos")
    Set<Integer> findDrawNosWithStores(Collection<Integer> drawNos);

    /** 주어진 판매점 중 {@code drawNo}보다 뒤 회차의 당첨 기록이 있는 판매점의 동행복권 ID */
    @Query("""
            select distinct s.sourceStoreId from WinningStore w join w.store s
            where s.sourceStoreId in :sourceStoreIds and w.drawNo > :drawNo
            """)
    Set<String> findSourceStoreIdsWonAfter(Collection<String> sourceStoreIds, int drawNo);

    List<WinningStore> findByStoreIdOrderByDrawNoDescWinningRankAsc(Long storeId);

    /** 당첨점이 저장된 첫 회차 */
    @Query("select min(w.drawNo) from WinningStore w")
    Optional<Integer> findFirstDrawNo();

    @Modifying
    @Query("delete from WinningStore w where w.drawNo = :drawNo")
    void deleteByDrawNo(int drawNo);
}
