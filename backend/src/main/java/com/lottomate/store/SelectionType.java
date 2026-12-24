package com.lottomate.store;

/** 번호를 고른 방식 */
public enum SelectionType {
    AUTO,
    MANUAL,
    SEMI_AUTO,
    /** 동행복권이 알려주지 않음. 예전 회차의 2등이 그렇다. */
    UNKNOWN;

    public static SelectionType fromCode(String code) {
        return switch (code == null ? "" : code) {
            case "Q" -> AUTO;
            case "M" -> MANUAL;
            case "B" -> SEMI_AUTO;
            default -> UNKNOWN;
        };
    }
}
