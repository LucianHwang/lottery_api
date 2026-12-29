package com.lottomate.batch;

import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 배치를 한 번 시도할 때마다 한 줄 */
@Entity
@Table(name = "batch_job_history")
public class BatchJobHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100, updatable = false)
    private BatchJobName jobName;

    @Column(updatable = false)
    private Integer drawNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BatchJobStatus status;

    @Column(nullable = false, updatable = false)
    private int attemptNo;

    @Column(nullable = false, updatable = false)
    private boolean forced;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime startedAt;

    private OffsetDateTime finishedAt;

    @Column(columnDefinition = "text")
    private String errorMessage;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected BatchJobHistory() {
    }

    private BatchJobHistory(BatchJobName jobName, Integer drawNo, int attemptNo, OffsetDateTime startedAt) {
        this.jobName = jobName;
        this.drawNo = drawNo;
        this.attemptNo = attemptNo;
        this.startedAt = startedAt;
        this.status = BatchJobStatus.RUNNING;
    }

    /** @param drawNo 회차와 상관없는 작업이면 null */
    public static BatchJobHistory start(BatchJobName jobName, Integer drawNo, int attemptNo, OffsetDateTime startedAt) {
        return new BatchJobHistory(jobName, drawNo, attemptNo, startedAt);
    }

    public void finish(BatchJobStatus status, OffsetDateTime finishedAt) {
        this.status = status;
        this.finishedAt = finishedAt;
    }

    public void fail(String errorMessage, OffsetDateTime finishedAt) {
        finish(BatchJobStatus.FAILED, finishedAt);
        this.errorMessage = errorMessage;
    }

    public BatchJobName getJobName() {
        return jobName;
    }

    public Integer getDrawNo() {
        return drawNo;
    }

    public BatchJobStatus getStatus() {
        return status;
    }

    public int getAttemptNo() {
        return attemptNo;
    }

    public OffsetDateTime getFinishedAt() {
        return finishedAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
