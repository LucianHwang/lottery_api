package com.lottomate.store;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.lottomate.store.external.FetchedWinningStore;

/** 판매점 */
@Entity
@Table(name = "lottery_stores")
public class LotteryStore {

    /** 인터넷으로 산 복권의 판매점 ID. 좌표가 있지만 실제 점포가 아니다. */
    private static final String ONLINE_STORE_ID = "51100000";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 동행복권의 판매점 ID */
    @Column(nullable = false, updatable = false, length = 100)
    private String sourceStoreId;

    @Column(nullable = false, length = 200)
    private String storeName;

    @Column(length = 50)
    private String phoneNumber;

    @Column(nullable = false, length = 50)
    private String region;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "is_online", nullable = false, updatable = false)
    private boolean online;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    protected LotteryStore() {
    }

    public LotteryStore(String sourceStoreId) {
        this.sourceStoreId = sourceStoreId;
        this.online = ONLINE_STORE_ID.equals(sourceStoreId);
    }

    /** 동행복권은 예전 회차를 조회해도 판매점의 지금 정보를 주므로, 회차와 상관없이 덮어쓴다. */
    public void update(FetchedWinningStore fetched) {
        this.storeName = fetched.storeName();
        this.phoneNumber = fetched.phoneNumber();
        this.region = fetched.region();
        this.address = fetched.address();
        this.latitude = fetched.latitude();
        this.longitude = fetched.longitude();
    }

    public Long getId() {
        return id;
    }

    public String getSourceStoreId() {
        return sourceStoreId;
    }

    public String getRegion() {
        return region;
    }

    public boolean isOnline() {
        return online;
    }
}
