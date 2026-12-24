-- 회차별 당첨번호, 추첨 상태, 당첨금. 미추첨 회차는 번호와 당첨금이 0이다.
CREATE TABLE lotto_draws (
    id BIGSERIAL PRIMARY KEY,
    draw_no INTEGER NOT NULL,
    draw_date DATE NOT NULL,
    draw_status VARCHAR(30) NOT NULL,
    number_1 SMALLINT NOT NULL,
    number_2 SMALLINT NOT NULL,
    number_3 SMALLINT NOT NULL,
    number_4 SMALLINT NOT NULL,
    number_5 SMALLINT NOT NULL,
    number_6 SMALLINT NOT NULL,
    bonus_number SMALLINT NOT NULL,
    prize_1st BIGINT NOT NULL DEFAULT 0,
    prize_2nd BIGINT NOT NULL DEFAULT 0,
    prize_3rd BIGINT NOT NULL DEFAULT 0,
    prize_4th BIGINT NOT NULL DEFAULT 0,
    prize_5th BIGINT NOT NULL DEFAULT 0,
    expired_date DATE NULL,
    raw_response JSONB NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_lotto_draws_status
        CHECK (draw_status IN ('PRIZE_CONFIRMED', 'NOT_DRAWN')),

    CONSTRAINT chk_lotto_draws_number_range
        CHECK (
            number_1 BETWEEN 0 AND 45
            AND number_2 BETWEEN 0 AND 45
            AND number_3 BETWEEN 0 AND 45
            AND number_4 BETWEEN 0 AND 45
            AND number_5 BETWEEN 0 AND 45
            AND number_6 BETWEEN 0 AND 45
            AND bonus_number BETWEEN 0 AND 45
        ),

    CONSTRAINT chk_lotto_draws_confirmed_numbers
        CHECK (
            draw_status = 'NOT_DRAWN'
            OR (
                number_1 BETWEEN 1 AND 45
                AND number_2 BETWEEN 1 AND 45
                AND number_3 BETWEEN 1 AND 45
                AND number_4 BETWEEN 1 AND 45
                AND number_5 BETWEEN 1 AND 45
                AND number_6 BETWEEN 1 AND 45
                AND bonus_number BETWEEN 1 AND 45
                AND number_1 < number_2
                AND number_2 < number_3
                AND number_3 < number_4
                AND number_4 < number_5
                AND number_5 < number_6
                AND bonus_number NOT IN (
                    number_1,
                    number_2,
                    number_3,
                    number_4,
                    number_5,
                    number_6
                )
            )
        )
);

CREATE UNIQUE INDEX ux_lotto_draws_draw_no
    ON lotto_draws (draw_no);

CREATE INDEX idx_lotto_draws_draw_date
    ON lotto_draws (draw_date);

CREATE INDEX idx_lotto_draws_draw_status
    ON lotto_draws (draw_status);
