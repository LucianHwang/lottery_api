-- QR로 등록한 용지를 구분하는 값. 같은 용지를 두 번 등록하지 않게 한다. 직접 입력한 번호는 비어 있다.
-- QR 원문은 저장하지 않고 SHA-256 값(16진수 64자)만 남긴다.
ALTER TABLE member_lotto_numbers ADD COLUMN ticket_hash VARCHAR(64) NULL;
