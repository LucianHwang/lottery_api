-- 등수별 당첨자 수. 당첨번호 API에 없는 값이라 조회 방법을 정할 때까지 0으로 둔다.
ALTER TABLE lotto_draws
    ADD COLUMN winner_count_1st INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN winner_count_2nd INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN winner_count_3rd INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN winner_count_4th INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN winner_count_5th INTEGER NOT NULL DEFAULT 0;
