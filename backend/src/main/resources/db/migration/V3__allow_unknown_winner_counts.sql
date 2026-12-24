-- 모르는 당첨자 수는 0이 아니라 NULL로 둔다. 0은 당첨자가 정말 없었다는 뜻으로만 쓴다.
ALTER TABLE lotto_draws
    ALTER COLUMN winner_count_1st DROP NOT NULL,
    ALTER COLUMN winner_count_1st DROP DEFAULT,
    ALTER COLUMN winner_count_2nd DROP NOT NULL,
    ALTER COLUMN winner_count_2nd DROP DEFAULT,
    ALTER COLUMN winner_count_3rd DROP NOT NULL,
    ALTER COLUMN winner_count_3rd DROP DEFAULT,
    ALTER COLUMN winner_count_4th DROP NOT NULL,
    ALTER COLUMN winner_count_4th DROP DEFAULT,
    ALTER COLUMN winner_count_5th DROP NOT NULL,
    ALTER COLUMN winner_count_5th DROP DEFAULT;

-- V2에서 임시로 넣은 0을 비운다.
UPDATE lotto_draws
SET winner_count_1st = NULL,
    winner_count_2nd = NULL,
    winner_count_3rd = NULL,
    winner_count_4th = NULL,
    winner_count_5th = NULL;
