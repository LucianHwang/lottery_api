-- 판매점 마스터. 지도 기능에 필요한 컬럼(location, 누적 당첨 횟수 등)은 그때 추가한다.
CREATE TABLE lottery_stores (
    id BIGSERIAL PRIMARY KEY,
    source_store_id VARCHAR(100) NOT NULL,
    store_name VARCHAR(200) NOT NULL,
    phone_number VARCHAR(50) NULL,
    region VARCHAR(50) NOT NULL,
    address VARCHAR(500) NOT NULL,
    latitude NUMERIC(10, 7) NULL,
    longitude NUMERIC(10, 7) NULL,
    is_online BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX ux_lottery_stores_source_store_id
    ON lottery_stores (source_store_id);

-- 회차별 1등, 2등 당첨 판매점. 같은 판매점이 같은 방식으로 여러 번 당첨되면 win_count에 합친다.
CREATE TABLE winning_stores (
    id BIGSERIAL PRIMARY KEY,
    draw_no INTEGER NOT NULL,
    store_id BIGINT NOT NULL,
    winning_rank SMALLINT NOT NULL,
    selection_type VARCHAR(30) NOT NULL,
    selection_type_code VARCHAR(10) NULL,
    selection_type_text VARCHAR(30) NULL,
    win_count INTEGER NOT NULL,
    store_name_snapshot VARCHAR(200) NOT NULL,
    store_address_snapshot VARCHAR(500) NOT NULL,
    raw_response JSONB NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_winning_stores_draw_no
        FOREIGN KEY (draw_no)
        REFERENCES lotto_draws (draw_no),

    CONSTRAINT fk_winning_stores_store
        FOREIGN KEY (store_id)
        REFERENCES lottery_stores (id),

    CONSTRAINT chk_winning_stores_rank
        CHECK (winning_rank IN (1, 2)),

    CONSTRAINT chk_winning_stores_selection_type
        CHECK (selection_type IN ('AUTO', 'MANUAL', 'SEMI_AUTO', 'UNKNOWN')),

    CONSTRAINT chk_winning_stores_win_count
        CHECK (win_count >= 1)
);

CREATE UNIQUE INDEX ux_winning_stores_draw_store_rank_type
    ON winning_stores (draw_no, store_id, winning_rank, selection_type);

CREATE INDEX idx_winning_stores_store_id
    ON winning_stores (store_id);
