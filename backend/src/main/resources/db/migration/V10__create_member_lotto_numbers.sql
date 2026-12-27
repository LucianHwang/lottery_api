-- 회원이 저장한 로또 번호
CREATE TABLE member_lotto_numbers (
    id BIGSERIAL PRIMARY KEY,
    member_id UUID NOT NULL,
    title VARCHAR(100) NOT NULL,
    number_1 SMALLINT NOT NULL,
    number_2 SMALLINT NOT NULL,
    number_3 SMALLINT NOT NULL,
    number_4 SMALLINT NOT NULL,
    number_5 SMALLINT NOT NULL,
    number_6 SMALLINT NOT NULL,
    target_draw_no INTEGER NULL,
    repeat_weekly BOOLEAN NOT NULL DEFAULT FALSE,
    memo VARCHAR(500) NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL,

    CONSTRAINT fk_member_lotto_numbers_member
        FOREIGN KEY (member_id)
        REFERENCES members (id),

    CONSTRAINT chk_member_lotto_numbers_range
        CHECK (
            number_1 BETWEEN 1 AND 45
            AND number_2 BETWEEN 1 AND 45
            AND number_3 BETWEEN 1 AND 45
            AND number_4 BETWEEN 1 AND 45
            AND number_5 BETWEEN 1 AND 45
            AND number_6 BETWEEN 1 AND 45
        ),

    CONSTRAINT chk_member_lotto_numbers_order
        CHECK (
            number_1 < number_2
            AND number_2 < number_3
            AND number_3 < number_4
            AND number_4 < number_5
            AND number_5 < number_6
        ),

    -- 매주 확인하거나 한 회차를 정하거나, 둘 중 하나만 한다.
    CONSTRAINT chk_member_lotto_numbers_target
        CHECK (repeat_weekly = (target_draw_no IS NULL))
);

CREATE INDEX idx_member_lotto_numbers_member_id
    ON member_lotto_numbers (member_id);

CREATE INDEX idx_member_lotto_numbers_target_draw_no
    ON member_lotto_numbers (target_draw_no);

CREATE INDEX idx_member_lotto_numbers_repeat_weekly
    ON member_lotto_numbers (repeat_weekly);
