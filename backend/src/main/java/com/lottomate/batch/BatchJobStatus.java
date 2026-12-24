package com.lottomate.batch;

public enum BatchJobStatus {
    RUNNING,
    SUCCESS,
    /** 오류로 끝남 */
    FAILED,
    /** 추첨 결과가 아직 올라오지 않아 할 일이 없었음 */
    SKIPPED
}
