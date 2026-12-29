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

import com.lottomate.store.external.FetchedStore;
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

    /** 읍/면/동. 전국 판매점 목록에만 있어서 당첨 기록으로만 저장된 판매점은 비어 있다. */
    @Column(length = 100)
    private String eupmyeondong;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "is_online", nullable = false, updatable = false)
    private boolean online;

    /** 지금 로또를 파는지. 전국 판매점을 수집할 때만 바뀐다. */
    @Column(name = "is_active", nullable = false)
    private boolean active;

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

    /** 당첨 기록에 담긴 판매점 정보로 바꾼다. 폐점한 판매점은 당첨 당시 주소라서 가장 최근 회차의 정보로만 호출한다. */
    public void update(FetchedWinningStore fetched) {
        this.storeName = fetched.storeName();
        this.phoneNumber = fetched.phoneNumber();
        this.region = fetched.region();
        this.address = fetched.address();
        this.latitude = fetched.latitude();
        this.longitude = fetched.longitude();
    }

    /** 전국 판매점 목록에 있는 판매점의 정보로 바꾼다. */
    public void activate(FetchedStore fetched) {
        this.storeName = fetched.storeName();
        this.phoneNumber = fetched.phoneNumber();
        this.region = fetched.region();
        this.eupmyeondong = fetched.eupmyeondong();
        this.address = fetched.address();
        this.latitude = fetched.latitude();
        this.longitude = fetched.longitude();
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public Long getId() {
        return id;
    }

    public String getSourceStoreId() {
        return sourceStoreId;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getRegion() {
        return region;
    }

    public String getAddress() {
        return address;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public boolean isOnline() {
        return online;
    }

    public boolean isActive() {
        return active;
    }
}
