-- 회차 정보에서 4등과 5등을 보여주지 않기로 해서 컬럼을 없앤다.
-- 당첨금은 5만 원, 5천 원으로 고정이고, 외부 API 원본은 raw_response에 남아 있다.
ALTER TABLE lotto_draws
    DROP COLUMN prize_4th,
    DROP COLUMN prize_5th,
    DROP COLUMN winner_count_4th,
    DROP COLUMN winner_count_5th;
