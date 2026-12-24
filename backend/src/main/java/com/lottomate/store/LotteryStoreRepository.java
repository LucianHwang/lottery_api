package com.lottomate.store;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LotteryStoreRepository extends JpaRepository<LotteryStore, Long> {

    List<LotteryStore> findBySourceStoreIdIn(Collection<String> sourceStoreIds);
}
