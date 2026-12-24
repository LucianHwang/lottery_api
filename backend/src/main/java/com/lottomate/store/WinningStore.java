package com.lottomate.store;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.lottomate.store.external.FetchedWinningStore;

/** 한 회차에서 한 판매점이 같은 등수와 같은 방식으로 당첨된 기록 */
@Entity
@Table(name = "winning_stores")
public class WinningStore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private int drawNo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private LotteryStore store;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(nullable = false, updatable = false)
    private int winningRank;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 30)
    private SelectionType selectionType;

    @Column(updatable = false, length = 10)
    private String selectionTypeCode;

    @Column(updatable = false, length = 30)
    private String selectionTypeText;

    @Column(nullable = false, updatable = false)
    private int winCount;

    @Column(nullable = false, updatable = false, length = 200)
    private String storeNameSnapshot;

    @Column(nullable = false, updatable = false, length = 500)
    private String storeAddressSnapshot;

    /** 합친 당첨 건들의 원본 응답 배열 */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(updatable = false)
    private String rawResponse;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected WinningStore() {
    }

    /** @param wins 판매점, 등수, 방식이 모두 같은 당첨 건들. 한 건 이상이어야 한다. */
    public WinningStore(int drawNo, LotteryStore store, List<FetchedWinningStore> wins) {
        FetchedWinningStore first = wins.get(0);
        this.drawNo = drawNo;
        this.store = store;
        this.winningRank = first.rank();
        this.selectionType = first.selectionType();
        this.selectionTypeCode = first.selectionCode();
        this.selectionTypeText = first.selectionText();
        this.winCount = wins.size();
        this.storeNameSnapshot = first.storeName();
        this.storeAddressSnapshot = first.address();
        this.rawResponse = wins.stream().map(FetchedWinningStore::rawResponse).collect(Collectors.joining(",", "[", "]"));
    }

    public int getDrawNo() {
        return drawNo;
    }

    public LotteryStore getStore() {
        return store;
    }

    public int getWinningRank() {
        return winningRank;
    }

    public SelectionType getSelectionType() {
        return selectionType;
    }

    public int getWinCount() {
        return winCount;
    }

    public String getStoreNameSnapshot() {
        return storeNameSnapshot;
    }

    public String getStoreAddressSnapshot() {
        return storeAddressSnapshot;
    }
}
