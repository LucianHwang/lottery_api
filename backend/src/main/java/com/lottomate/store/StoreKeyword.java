package com.lottomate.store;

import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/** 사용자가 입력한 검색어를 LIKE 패턴으로 바꾼다. */
final class StoreKeyword {

    /**
     * 주소는 "경기 수원시"처럼 시/도를 줄여 쓰지만 "경기도 수원시"로 검색하는 사람이 많다.
     * "광주시"는 경기도에도 있으므로 바꾸지 않는다.
     */
    private static final Map<String, String> SHORT_REGIONS = Map.ofEntries(
            Map.entry("서울시", "서울"), Map.entry("서울특별시", "서울"),
            Map.entry("부산시", "부산"), Map.entry("부산광역시", "부산"),
            Map.entry("대구시", "대구"), Map.entry("대구광역시", "대구"),
            Map.entry("인천시", "인천"), Map.entry("인천광역시", "인천"),
            Map.entry("대전시", "대전"), Map.entry("대전광역시", "대전"),
            Map.entry("울산시", "울산"), Map.entry("울산광역시", "울산"),
            Map.entry("광주광역시", "전남광주"), Map.entry("전남광주통합특별시", "전남광주"),
            Map.entry("전라남도", "전남"), Map.entry("전남도", "전남"),
            Map.entry("세종시", "세종"), Map.entry("세종특별자치시", "세종"),
            Map.entry("경기도", "경기"),
            Map.entry("강원도", "강원"), Map.entry("강원특별자치도", "강원"),
            Map.entry("충청북도", "충북"), Map.entry("충청남도", "충남"),
            Map.entry("전라북도", "전북"), Map.entry("전북특별자치도", "전북"),
            Map.entry("경상북도", "경북"), Map.entry("경상남도", "경남"),
            Map.entry("제주도", "제주"), Map.entry("제주특별자치도", "제주"));

    private StoreKeyword() {
    }

    /** 띄어 쓴 단어마다 패턴 하나 */
    static String[] toPatterns(String keyword) {
        return Stream.of(keyword.strip().split("\\s+"))
                .map(word -> SHORT_REGIONS.getOrDefault(word, word))
                .map(word -> "%" + escape(word.toLowerCase(Locale.ROOT)) + "%")
                .toArray(String[]::new);
    }

    /** %와 _를 아무 글자가 아니라 글자 그대로 찾게 한다. */
    private static String escape(String word) {
        return word.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
