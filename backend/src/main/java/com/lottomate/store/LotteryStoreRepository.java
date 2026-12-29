package com.lottomate.store;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LotteryStoreRepository extends JpaRepository<LotteryStore, Long> {

    /** 판매점마다 다시 조회하지 않도록 당첨 횟수를 한 번에 집계해 붙인다. */
    String JOIN_WINS = """
            LEFT JOIN (
                SELECT store_id,
                       SUM(win_count) FILTER (WHERE winning_rank = 1) AS first_wins,
                       SUM(win_count) FILTER (WHERE winning_rank = 2) AS second_wins,
                       MAX(draw_no) AS last_draw_no
                FROM winning_stores
                GROUP BY store_id
            ) w ON w.store_id = s.id
            """;

    String SUMMARY_COLUMNS = """
            s.id AS "storeId", s.store_name AS "storeName", s.address AS "address",
            s.latitude AS "latitude", s.longitude AS "longitude",
            COALESCE(w.first_wins, 0) AS "firstWinCount", COALESCE(w.second_wins, 0) AS "secondWinCount",
            w.last_draw_no AS "lastWinDrawNo"
            """;

    /** 읍/면/동은 도로명 주소에 없어 따로 붙인다. 검색어 하나하나가 이름, 주소, 읍/면/동 중 어디에든 있으면 된다. */
    String SEARCH_CONDITION = """
            s.is_active AND NOT s.is_online
            AND LOWER(CONCAT_WS(' ', s.store_name, s.address, s.eupmyeondong)) LIKE ALL (CAST(:patterns AS TEXT[]))
            """;

    List<LotteryStore> findBySourceStoreIdIn(Collection<String> sourceStoreIds);

    /**
     * 반경 안에서 지금 로또를 파는 판매점을 가까운 순서로 찾는다. 위도와 경도 범위로 먼저 거르고, 남은 곳만 거리를 계산한다.
     * 거리는 지구를 반지름 6,371km인 구로 보고 구한다(haversine).
     */
    @Query(nativeQuery = true, value = "SELECT s.distance AS \"distance\", " + SUMMARY_COLUMNS + """
            FROM (
                SELECT *, 2 * 6371000 * ASIN(SQRT(
                           POWER(SIN(RADIANS(latitude - :lat) / 2), 2)
                           + COS(RADIANS(:lat)) * COS(RADIANS(latitude))
                             * POWER(SIN(RADIANS(longitude - :lng) / 2), 2))) AS distance
                FROM lottery_stores
                WHERE is_active AND NOT is_online
                  AND latitude BETWEEN :lat - :latRange AND :lat + :latRange
                  AND longitude BETWEEN :lng - :lngRange AND :lng + :lngRange
            ) s
            """ + JOIN_WINS + """
            WHERE s.distance <= :radius
            ORDER BY s.distance, s.id
            """)
    List<StoreSummary> findNearby(double lat, double lng, int radius, double latRange, double lngRange);

    /** @param patterns 소문자로 바꾼 LIKE 패턴들. 모두 맞는 판매점만 찾는다. */
    @Query(nativeQuery = true, value = "SELECT CAST(NULL AS DOUBLE PRECISION) AS \"distance\", " + SUMMARY_COLUMNS
            + "FROM lottery_stores s " + JOIN_WINS + "WHERE " + SEARCH_CONDITION
            + "ORDER BY COALESCE(w.first_wins, 0) DESC, COALESCE(w.second_wins, 0) DESC, s.store_name, s.id",
            countQuery = "SELECT COUNT(*) FROM lottery_stores s WHERE " + SEARCH_CONDITION)
    Page<StoreSummary> search(String[] patterns, Pageable pageable);
}
