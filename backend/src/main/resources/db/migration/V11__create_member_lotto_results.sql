-- 번호를 몇 회부터 확인하는지. 저장하거나 번호, 회차를 고친 다음 첫 추첨이다.
ALTER TABLE member_lotto_numbers ADD COLUMN check_from_draw_no INTEGER;

-- 이미 저장한 번호는 저장 시각 다음의 첫 추첨부터 확인한다. 1회는 2002-12-07이고 매주 토요일 20:35에 추첨한다.
UPDATE member_lotto_numbers
SET check_from_draw_no =
    FLOOR(EXTRACT(EPOCH FROM created_at - TIMESTAMPTZ '2002-12-07 20:35:00+09') / (7 * 24 * 60 * 60))::INTEGER + 2;

ALTER TABLE member_lotto_numbers ALTER COLUMN check_from_draw_no SET NOT NULL;

-- 번호별 당첨 결과. 번호를 고쳐도 지난 결과가 바뀌지 않게 계산할 때 쓴 번호를 함께 남긴다.
CREATE TABLE member_lotto_results (
    id BIGSERIAL PRIMARY KEY,
    member_id UUID NOT NULL,
    member_lotto_number_id BIGINT NOT NULL,
    draw_no INTEGER NOT NULL,
    number_1 SMALLINT NOT NULL,
    number_2 SMALLINT NOT NULL,
    number_3 SMALLINT NOT NULL,
    number_4 SMALLINT NOT NULL,
    number_5 SMALLINT NOT NULL,
    number_6 SMALLINT NOT NULL,
    matched_count SMALLINT NOT NULL,
    bonus_matched BOOLEAN NOT NULL DEFAULT FALSE,
    result_rank SMALLINT NULL,
    prize_amount BIGINT NOT NULL DEFAULT 0,
    checked_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_member_lotto_results_member
        FOREIGN KEY (member_id)
        REFERENCES members (id),

    CONSTRAINT fk_member_lotto_results_lotto_number
        FOREIGN KEY (member_lotto_number_id)
        REFERENCES member_lotto_numbers (id),

    CONSTRAINT fk_member_lotto_results_draw_no
        FOREIGN KEY (draw_no)
        REFERENCES lotto_draws (draw_no),

    CONSTRAINT chk_member_lotto_results_matched_count
        CHECK (matched_count BETWEEN 0 AND 6),

    CONSTRAINT chk_member_lotto_results_rank
        CHECK (result_rank IS NULL OR result_rank BETWEEN 1 AND 5),

    CONSTRAINT chk_member_lotto_results_prize_amount
        CHECK (prize_amount >= 0)
);

CREATE UNIQUE INDEX ux_member_lotto_results_number_draw
    ON member_lotto_results (member_lotto_number_id, draw_no);

CREATE INDEX idx_member_lotto_results_member_draw
    ON member_lotto_results (member_id, draw_no);
