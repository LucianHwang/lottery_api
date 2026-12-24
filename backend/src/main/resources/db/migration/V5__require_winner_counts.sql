-- 회차 결과 API는 당첨자 수를 항상 함께 주므로 빈 값을 허용하지 않는다.
ALTER TABLE lotto_draws
    ALTER COLUMN winner_count_1st SET NOT NULL,
    ALTER COLUMN winner_count_2nd SET NOT NULL,
    ALTER COLUMN winner_count_3rd SET NOT NULL;
