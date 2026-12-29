-- 지도에는 지금 로또를 파는 판매점만 보여준다. 당첨 기록으로만 저장된 판매점은 문을 닫았을 수 있어 FALSE로 시작하고,
-- 전국 판매점을 수집할 때 목록에 있으면 TRUE로 바꾼다.
ALTER TABLE lottery_stores
    ADD COLUMN eupmyeondong VARCHAR(100) NULL,
    ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT FALSE;
