package com.lottomate.store;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StoreKeywordTest {

    @Test
    @DisplayName("띄어 쓴 단어마다 패턴을 만들고 영문은 소문자로 바꾼다")
    void splitsWords() {
        assertThat(StoreKeyword.toPatterns("  강남구   GS25 ")).containsExactly("%강남구%", "%gs25%");
    }

    @Test
    @DisplayName("시/도 이름은 주소에 적힌 짧은 이름으로 바꾸고, 경기도에도 있는 광주시는 그대로 둔다")
    void shortensRegions() {
        assertThat(StoreKeyword.toPatterns("경기도 광주시")).containsExactly("%경기%", "%광주시%");
        assertThat(StoreKeyword.toPatterns("서울특별시")).containsExactly("%서울%");
    }

    @Test
    @DisplayName("%와 _는 글자 그대로 찾는다")
    void escapesWildcards() {
        assertThat(StoreKeyword.toPatterns("100%_\\")).containsExactly("%100\\%\\_\\\\%");
    }
}
