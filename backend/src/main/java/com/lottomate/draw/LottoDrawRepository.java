package com.lottomate.draw;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LottoDrawRepository extends JpaRepository<LottoDraw, Long> {

    List<LottoDraw> findByDrawNoIn(Collection<Integer> drawNos);

    List<LottoDraw> findByDrawNoInAndDrawStatus(Collection<Integer> drawNos, DrawStatus drawStatus);

    List<LottoDraw> findByDrawNoBetweenAndDrawStatus(int from, int to, DrawStatus drawStatus);

    Optional<LottoDraw> findFirstByDrawStatusOrderByDrawNoDesc(DrawStatus drawStatus);

    Page<LottoDraw> findByDrawStatusOrderByDrawNoDesc(DrawStatus drawStatus, Pageable pageable);
}
