package com.lottomate.batch;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BatchJobHistoryRepository extends JpaRepository<BatchJobHistory, Long> {

    boolean existsByJobNameAndDrawNoAndStatus(BatchJobName jobName, int drawNo, BatchJobStatus status);

    int countByJobNameAndDrawNo(BatchJobName jobName, int drawNo);
}
