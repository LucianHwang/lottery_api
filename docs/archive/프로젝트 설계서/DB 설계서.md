# LottoMate DB 설계서 v0.2

## 1. 설계 개요

LottoMate는 PostgreSQL을 기본 DB로 사용한다.

위치 기반 판매점 검색과 관심 위치 반경 검색을 위해 PostGIS를 사용한다.

MVP 1차에서는 Redis를 사용하지 않는다.
배치 실행 이력, 알림 발송 이력, 중복 발송 방지는 PostgreSQL 테이블로 관리한다.

이번 버전에서는 사용자가 제공한 외부 API 응답 구조를 기준으로 다음 내용을 반영한다.

* `lotto_draws`에 `draw_status` 저장
* 1~5등 당첨금 개별 저장
* 미추첨 상태의 0번 값 허용
* 당첨번호 외부 API 원본 응답 저장
* `ltShpId`를 판매점 외부 고유 ID로 저장
* 자동/수동/반자동 원본 코드와 내부 변환값 동시 저장
* 당첨 판매점 원본 응답 저장
* 토요일 20:55 배치 이력 관리

---

## 2. 공통 설계 규칙

## 2.1 Primary Key

모든 주요 테이블은 `BIGSERIAL` 기반 `id`를 기본키로 사용한다.

## 2.2 시간 컬럼

주요 테이블은 다음 컬럼을 가진다.

* `created_at`
* `updated_at`

삭제 복구나 이력 관리가 필요한 테이블은 `deleted_at`을 가진다.

## 2.3 Soft Delete 대상

다음 테이블은 실제 삭제 대신 `deleted_at`을 기록한다.

* `users`
* `user_lotto_numbers`
* `user_locations`
* `lottery_stores`

## 2.4 위치 컬럼

위치 정보가 필요한 테이블은 다음 컬럼을 가진다.

* `latitude`
* `longitude`
* `location`

`latitude`, `longitude`는 화면 표시용이다.
`location`은 PostGIS 거리 계산용이다.

`location` 타입은 다음을 사용한다.

```sql
GEOGRAPHY(POINT, 4326)
```

좌표 생성 시 경도, 위도 순서로 입력한다.

```sql
ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
```

---

## 3. 테이블 목록

## 3.1 users

회원 기본 정보를 저장한다.

### 컬럼

| 컬럼명                |           타입 | 필수 | 설명              |
| ------------------ | -----------: | -: | --------------- |
| id                 |    BIGSERIAL |  Y | 회원 ID           |
| email              | VARCHAR(255) |  Y | 이메일             |
| password_hash      | VARCHAR(255) |  Y | 비밀번호 해시         |
| nickname           |  VARCHAR(50) |  Y | 닉네임             |
| status             |  VARCHAR(30) |  Y | 회원 상태           |
| terms_agreed_at    |  TIMESTAMPTZ |  Y | 이용약관 동의 시각      |
| privacy_agreed_at  |  TIMESTAMPTZ |  Y | 개인정보 처리방침 동의 시각 |
| location_agreed_at |  TIMESTAMPTZ |  N | 위치 기반 서비스 동의 시각 |
| push_agreed_at     |  TIMESTAMPTZ |  N | 푸시 알림 동의 시각     |
| created_at         |  TIMESTAMPTZ |  Y | 생성 시각           |
| updated_at         |  TIMESTAMPTZ |  Y | 수정 시각           |
| deleted_at         |  TIMESTAMPTZ |  N | 탈퇴 시각           |

### status 값

* ACTIVE
* WITHDRAWN
* SUSPENDED

### DDL

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    terms_agreed_at TIMESTAMPTZ NOT NULL,
    privacy_agreed_at TIMESTAMPTZ NOT NULL,
    location_agreed_at TIMESTAMPTZ NULL,
    push_agreed_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL,

    CONSTRAINT chk_users_status
        CHECK (status IN ('ACTIVE', 'WITHDRAWN', 'SUSPENDED'))
);

CREATE UNIQUE INDEX ux_users_email
    ON users (email);
```

---

## 3.2 refresh_tokens

Refresh Token 정보를 저장한다.

### 컬럼

| 컬럼명        |           타입 | 필수 | 설명               |
| ---------- | -----------: | -: | ---------------- |
| id         |    BIGSERIAL |  Y | 토큰 ID            |
| user_id    |       BIGINT |  Y | 회원 ID            |
| token_hash | VARCHAR(255) |  Y | Refresh Token 해시 |
| user_agent |         TEXT |  N | User-Agent       |
| ip_address |  VARCHAR(45) |  N | IP 주소            |
| expires_at |  TIMESTAMPTZ |  Y | 만료 시각            |
| revoked_at |  TIMESTAMPTZ |  N | 폐기 시각            |
| created_at |  TIMESTAMPTZ |  Y | 생성 시각            |

### DDL

```sql
CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    user_agent TEXT NULL,
    ip_address VARCHAR(45) NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
);

CREATE UNIQUE INDEX ux_refresh_tokens_token_hash
    ON refresh_tokens (token_hash);

CREATE INDEX idx_refresh_tokens_user_id
    ON refresh_tokens (user_id);
```

---

## 3.3 user_push_tokens

사용자 FCM 토큰을 저장한다.

### 컬럼

| 컬럼명          |           타입 | 필수 | 설명                                  |
| ------------ | -----------: | -: | ----------------------------------- |
| id           |    BIGSERIAL |  Y | 푸시 토큰 ID                            |
| user_id      |       BIGINT |  Y | 회원 ID                               |
| fcm_token    |         TEXT |  Y | FCM 토큰                              |
| platform     |  VARCHAR(30) |  Y | WEB, ANDROID, IOS                   |
| device_type  |  VARCHAR(30) |  Y | MOBILE, TABLET, DESKTOP, UNKNOWN    |
| app_type     |  VARCHAR(30) |  Y | MOBILE_WEB, WEBVIEW_APP, NATIVE_APP |
| browser_name | VARCHAR(100) |  N | 브라우저명                               |
| is_active    |      BOOLEAN |  Y | 활성 여부                               |
| last_used_at |  TIMESTAMPTZ |  N | 마지막 사용 시각                           |
| created_at   |  TIMESTAMPTZ |  Y | 생성 시각                               |
| updated_at   |  TIMESTAMPTZ |  Y | 수정 시각                               |

### DDL

```sql
CREATE TABLE user_push_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    fcm_token TEXT NOT NULL,
    platform VARCHAR(30) NOT NULL,
    device_type VARCHAR(30) NOT NULL,
    app_type VARCHAR(30) NOT NULL,
    browser_name VARCHAR(100) NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_used_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_user_push_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES users (id),

    CONSTRAINT chk_user_push_tokens_platform
        CHECK (platform IN ('WEB', 'ANDROID', 'IOS')),

    CONSTRAINT chk_user_push_tokens_device_type
        CHECK (device_type IN ('MOBILE', 'TABLET', 'DESKTOP', 'UNKNOWN')),

    CONSTRAINT chk_user_push_tokens_app_type
        CHECK (app_type IN ('MOBILE_WEB', 'WEBVIEW_APP', 'NATIVE_APP'))
);

CREATE UNIQUE INDEX ux_user_push_tokens_fcm_token
    ON user_push_tokens (fcm_token);

CREATE INDEX idx_user_push_tokens_user_id
    ON user_push_tokens (user_id);
```

---

## 3.4 user_notification_settings

사용자별 알림 설정을 저장한다.

### 컬럼

| 컬럼명                          |          타입 | 필수 | 설명            |
| ---------------------------- | ----------: | -: | ------------- |
| id                           |   BIGSERIAL |  Y | 알림 설정 ID      |
| user_id                      |      BIGINT |  Y | 회원 ID         |
| lotto_result_enabled         |     BOOLEAN |  Y | 내 번호 당첨 결과 알림 |
| latest_draw_enabled          |     BOOLEAN |  Y | 최신 회차 당첨번호 알림 |
| nearby_winning_store_enabled |     BOOLEAN |  Y | 주변 당첨 판매점 알림  |
| service_notice_enabled       |     BOOLEAN |  Y | 서비스 공지 알림     |
| created_at                   | TIMESTAMPTZ |  Y | 생성 시각         |
| updated_at                   | TIMESTAMPTZ |  Y | 수정 시각         |

### DDL

```sql
CREATE TABLE user_notification_settings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    lotto_result_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    latest_draw_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    nearby_winning_store_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    service_notice_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_user_notification_settings_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
);

CREATE UNIQUE INDEX ux_user_notification_settings_user_id
    ON user_notification_settings (user_id);
```

---

## 3.5 user_lotto_numbers

사용자가 저장한 로또 번호 세트를 저장한다.

### 컬럼

| 컬럼명                  |           타입 | 필수 | 설명          |
| -------------------- | -----------: | -: | ----------- |
| id                   |    BIGSERIAL |  Y | 번호 세트 ID    |
| user_id              |       BIGINT |  Y | 회원 ID       |
| title                | VARCHAR(100) |  Y | 번호 세트 이름    |
| number_1             |     SMALLINT |  Y | 번호 1        |
| number_2             |     SMALLINT |  Y | 번호 2        |
| number_3             |     SMALLINT |  Y | 번호 3        |
| number_4             |     SMALLINT |  Y | 번호 4        |
| number_5             |     SMALLINT |  Y | 번호 5        |
| number_6             |     SMALLINT |  Y | 번호 6        |
| target_draw_no       |      INTEGER |  N | 대상 회차       |
| repeat_weekly        |      BOOLEAN |  Y | 매주 반복 확인 여부 |
| memo                 | VARCHAR(500) |  N | 메모          |
| notification_enabled |      BOOLEAN |  Y | 이 번호의 알림 여부 |
| created_at           |  TIMESTAMPTZ |  Y | 생성 시각       |
| updated_at           |  TIMESTAMPTZ |  Y | 수정 시각       |
| deleted_at           |  TIMESTAMPTZ |  N | 삭제 시각       |

### DDL

```sql
CREATE TABLE user_lotto_numbers (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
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
    notification_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL,

    CONSTRAINT fk_user_lotto_numbers_user
        FOREIGN KEY (user_id)
        REFERENCES users (id),

    CONSTRAINT chk_user_lotto_numbers_range
        CHECK (
            number_1 BETWEEN 1 AND 45
            AND number_2 BETWEEN 1 AND 45
            AND number_3 BETWEEN 1 AND 45
            AND number_4 BETWEEN 1 AND 45
            AND number_5 BETWEEN 1 AND 45
            AND number_6 BETWEEN 1 AND 45
        ),

    CONSTRAINT chk_user_lotto_numbers_order
        CHECK (
            number_1 < number_2
            AND number_2 < number_3
            AND number_3 < number_4
            AND number_4 < number_5
            AND number_5 < number_6
        )
);

CREATE INDEX idx_user_lotto_numbers_user_id
    ON user_lotto_numbers (user_id);

CREATE INDEX idx_user_lotto_numbers_target_draw_no
    ON user_lotto_numbers (target_draw_no);

CREATE INDEX idx_user_lotto_numbers_repeat_weekly
    ON user_lotto_numbers (repeat_weekly);
```

---

## 3.6 lotto_draws

회차별 당첨번호, 추첨 상태, 당첨금을 저장한다.

외부 당첨번호 API의 응답을 기준으로 설계한다.

### 컬럼

| 컬럼명          |          타입 | 필수 | 설명                         |
| ------------ | ----------: | -: | -------------------------- |
| id           |   BIGSERIAL |  Y | 회차 ID                      |
| draw_no      |     INTEGER |  Y | 회차 번호                      |
| draw_date    |        DATE |  Y | 추첨일                        |
| draw_status  | VARCHAR(30) |  Y | PRIZE_CONFIRMED, NOT_DRAWN |
| number_1     |    SMALLINT |  Y | 당첨번호 1                     |
| number_2     |    SMALLINT |  Y | 당첨번호 2                     |
| number_3     |    SMALLINT |  Y | 당첨번호 3                     |
| number_4     |    SMALLINT |  Y | 당첨번호 4                     |
| number_5     |    SMALLINT |  Y | 당첨번호 5                     |
| number_6     |    SMALLINT |  Y | 당첨번호 6                     |
| bonus_number |    SMALLINT |  Y | 보너스 번호                     |
| prize_1st    |      BIGINT |  Y | 1등 당첨금                     |
| prize_2nd    |      BIGINT |  Y | 2등 당첨금                     |
| prize_3rd    |      BIGINT |  Y | 3등 당첨금                     |
| prize_4th    |      BIGINT |  Y | 4등 당첨금                     |
| prize_5th    |      BIGINT |  Y | 5등 당첨금                     |
| expired_date |        DATE |  N | 만료일                        |
| raw_response |       JSONB |  N | 외부 API 원본 응답               |
| created_at   | TIMESTAMPTZ |  Y | 생성 시각                      |
| updated_at   | TIMESTAMPTZ |  Y | 수정 시각                      |

### 외부 API 매핑

| 외부 필드          | 내부 컬럼        |
| -------------- | ------------ |
| round          | draw_no      |
| drawDate       | draw_date    |
| drawStatus     | draw_status  |
| drawNo1        | number_1     |
| drawNo2        | number_2     |
| drawNo3        | number_3     |
| drawNo4        | number_4     |
| drawNo5        | number_5     |
| drawNo6        | number_6     |
| bonusNo        | bonus_number |
| prize.prize1st | prize_1st    |
| prize.prize2nd | prize_2nd    |
| prize.prize3rd | prize_3rd    |
| prize.prize4th | prize_4th    |
| prize.prize5th | prize_5th    |
| expiredDate    | expired_date |

### DDL

```sql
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
```

---

## 3.7 user_lotto_results

사용자 번호별 당첨 결과를 저장한다.

### 컬럼

| 컬럼명                  |          타입 | 필수 | 설명           |
| -------------------- | ----------: | -: | ------------ |
| id                   |   BIGSERIAL |  Y | 결과 ID        |
| user_id              |      BIGINT |  Y | 회원 ID        |
| user_lotto_number_id |      BIGINT |  Y | 사용자 번호 세트 ID |
| draw_no              |     INTEGER |  Y | 회차           |
| matched_count        |    SMALLINT |  Y | 일치 번호 수      |
| bonus_matched        |     BOOLEAN |  Y | 보너스 번호 일치 여부 |
| result_rank          |    SMALLINT |  N | 당첨 등수        |
| prize_amount         |      BIGINT |  Y | 당첨금          |
| checked_at           | TIMESTAMPTZ |  Y | 확인 시각        |
| created_at           | TIMESTAMPTZ |  Y | 생성 시각        |

### result_rank 값

|    값 | 의미 |
| ---: | -- |
|    1 | 1등 |
|    2 | 2등 |
|    3 | 3등 |
|    4 | 4등 |
|    5 | 5등 |
| NULL | 낙첨 |

### DDL

```sql
CREATE TABLE user_lotto_results (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    user_lotto_number_id BIGINT NOT NULL,
    draw_no INTEGER NOT NULL,
    matched_count SMALLINT NOT NULL,
    bonus_matched BOOLEAN NOT NULL DEFAULT FALSE,
    result_rank SMALLINT NULL,
    prize_amount BIGINT NOT NULL DEFAULT 0,
    checked_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_user_lotto_results_user
        FOREIGN KEY (user_id)
        REFERENCES users (id),

    CONSTRAINT fk_user_lotto_results_lotto_number
        FOREIGN KEY (user_lotto_number_id)
        REFERENCES user_lotto_numbers (id),

    CONSTRAINT fk_user_lotto_results_draw_no
        FOREIGN KEY (draw_no)
        REFERENCES lotto_draws (draw_no),

    CONSTRAINT chk_user_lotto_results_matched_count
        CHECK (matched_count BETWEEN 0 AND 6),

    CONSTRAINT chk_user_lotto_results_rank
        CHECK (result_rank IS NULL OR result_rank BETWEEN 1 AND 5),

    CONSTRAINT chk_user_lotto_results_prize_amount
        CHECK (prize_amount >= 0)
);

CREATE UNIQUE INDEX ux_user_lotto_results_number_draw
    ON user_lotto_results (user_lotto_number_id, draw_no);

CREATE INDEX idx_user_lotto_results_user_draw
    ON user_lotto_results (user_id, draw_no);
```

---

## 3.8 lottery_stores

로또 판매점 마스터 정보를 저장한다.

당첨 판매점 API에서 내려오는 `ltShpId`를 `source_store_id`로 저장한다.

### 컬럼

| 컬럼명              |                     타입 | 필수 | 설명                 |
| ---------------- | ---------------------: | -: | ------------------ |
| id               |              BIGSERIAL |  Y | 판매점 ID             |
| source_store_id  |           VARCHAR(100) |  N | 외부 판매점 ID, ltShpId |
| store_name       |           VARCHAR(200) |  Y | 판매점명               |
| phone_number     |            VARCHAR(50) |  N | 전화번호               |
| region           |            VARCHAR(50) |  N | 원본 region          |
| sido             |            VARCHAR(50) |  N | 시/도                |
| sigungu          |            VARCHAR(80) |  N | 시/군/구              |
| eupmyeondong     |           VARCHAR(100) |  N | 읍/면/동              |
| address_part_1   |           VARCHAR(100) |  N | 주소 1단계             |
| address_part_2   |           VARCHAR(100) |  N | 주소 2단계             |
| address_part_3   |           VARCHAR(200) |  N | 주소 3단계             |
| address_part_4   |           VARCHAR(200) |  N | 주소 4단계             |
| address          |           VARCHAR(500) |  Y | 전체 주소              |
| road_address     |           VARCHAR(500) |  N | 도로명 주소             |
| latitude         |         NUMERIC(10, 7) |  Y | 위도                 |
| longitude        |         NUMERIC(10, 7) |  Y | 경도                 |
| location         | GEOGRAPHY(POINT, 4326) |  Y | 위치                 |
| first_win_count  |                INTEGER |  Y | 누적 1등 당첨 횟수        |
| second_win_count |                INTEGER |  Y | 누적 2등 당첨 횟수        |
| last_win_draw_no |                INTEGER |  N | 최근 당첨 회차           |
| is_active        |                BOOLEAN |  Y | 활성 여부              |
| raw_response     |                  JSONB |  N | 외부 API 원본 응답       |
| created_at       |            TIMESTAMPTZ |  Y | 생성 시각              |
| updated_at       |            TIMESTAMPTZ |  Y | 수정 시각              |
| deleted_at       |            TIMESTAMPTZ |  N | 삭제 시각              |

### 외부 API 매핑

| 외부 필드          | 내부 컬럼                   |
| -------------- | ----------------------- |
| ltShpId        | source_store_id         |
| shpNm          | store_name              |
| shpTelno       | phone_number            |
| region         | region, sido            |
| tm1ShpLctnAddr | address_part_1          |
| tm2ShpLctnAddr | address_part_2, sigungu |
| tm3ShpLctnAddr | address_part_3          |
| tm4ShpLctnAddr | address_part_4          |
| shpAddr        | address                 |
| shpLat         | latitude                |
| shpLot         | longitude               |

### DDL

```sql
CREATE TABLE lottery_stores (
    id BIGSERIAL PRIMARY KEY,
    source_store_id VARCHAR(100) NULL,
    store_name VARCHAR(200) NOT NULL,
    phone_number VARCHAR(50) NULL,
    region VARCHAR(50) NULL,
    sido VARCHAR(50) NULL,
    sigungu VARCHAR(80) NULL,
    eupmyeondong VARCHAR(100) NULL,
    address_part_1 VARCHAR(100) NULL,
    address_part_2 VARCHAR(100) NULL,
    address_part_3 VARCHAR(200) NULL,
    address_part_4 VARCHAR(200) NULL,
    address VARCHAR(500) NOT NULL,
    road_address VARCHAR(500) NULL,
    latitude NUMERIC(10, 7) NOT NULL,
    longitude NUMERIC(10, 7) NOT NULL,
    location GEOGRAPHY(POINT, 4326) NOT NULL,
    first_win_count INTEGER NOT NULL DEFAULT 0,
    second_win_count INTEGER NOT NULL DEFAULT 0,
    last_win_draw_no INTEGER NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    raw_response JSONB NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL,

    CONSTRAINT chk_lottery_stores_win_count
        CHECK (first_win_count >= 0 AND second_win_count >= 0)
);

CREATE UNIQUE INDEX ux_lottery_stores_source_store_id
    ON lottery_stores (source_store_id)
    WHERE source_store_id IS NOT NULL;

CREATE INDEX idx_lottery_stores_location
    ON lottery_stores
    USING GIST (location);

CREATE INDEX idx_lottery_stores_region
    ON lottery_stores (sido, sigungu, eupmyeondong);

CREATE INDEX idx_lottery_stores_store_name
    ON lottery_stores (store_name);
```

---

## 3.9 winning_stores

회차별 당첨 판매점 정보를 저장한다.

### 컬럼

| 컬럼명                    |           타입 | 필수 | 설명                               |
| ---------------------- | -----------: | -: | -------------------------------- |
| id                     |    BIGSERIAL |  Y | 당첨 판매점 ID                        |
| draw_no                |      INTEGER |  Y | 회차                               |
| store_id               |       BIGINT |  Y | 판매점 ID                           |
| winning_rank           |     SMALLINT |  Y | 1등 또는 2등                         |
| selection_type         |  VARCHAR(30) |  Y | AUTO, MANUAL, SEMI_AUTO, UNKNOWN |
| selection_type_code    |  VARCHAR(10) |  N | Q, M, B                          |
| selection_type_text    |  VARCHAR(30) |  N | 자동, 수동, 반자동                      |
| external_row_no        |      INTEGER |  N | 외부 rnum                          |
| win_count              |      INTEGER |  Y | 같은 판매점 당첨 건수                     |
| store_name_snapshot    | VARCHAR(200) |  N | 당첨 당시 판매점명                       |
| store_address_snapshot | VARCHAR(500) |  N | 당첨 당시 주소                         |
| raw_response           |        JSONB |  N | 외부 API 원본 응답                     |
| created_at             |  TIMESTAMPTZ |  Y | 생성 시각                            |

### 외부 API 매핑

| 외부 필드        | 내부 컬럼                  |
| ------------ | ---------------------- |
| srchLtEpsd   | draw_no                |
| ltShpId      | store_id 매핑 기준         |
| wnShpRnk     | winning_rank           |
| atmtPsvYn    | selection_type_code    |
| atmtPsvYnTxt | selection_type_text    |
| rnum         | external_row_no        |
| shpNm        | store_name_snapshot    |
| shpAddr      | store_address_snapshot |

### DDL

```sql
CREATE TABLE winning_stores (
    id BIGSERIAL PRIMARY KEY,
    draw_no INTEGER NOT NULL,
    store_id BIGINT NOT NULL,
    winning_rank SMALLINT NOT NULL,
    selection_type VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    selection_type_code VARCHAR(10) NULL,
    selection_type_text VARCHAR(30) NULL,
    external_row_no INTEGER NULL,
    win_count INTEGER NOT NULL DEFAULT 1,
    store_name_snapshot VARCHAR(200) NULL,
    store_address_snapshot VARCHAR(500) NULL,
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
    ON winning_stores (
        draw_no,
        store_id,
        winning_rank,
        selection_type
    );

CREATE INDEX idx_winning_stores_draw_rank
    ON winning_stores (draw_no, winning_rank);

CREATE INDEX idx_winning_stores_store_id
    ON winning_stores (store_id);
```

---

## 3.10 user_locations

사용자의 관심 위치를 저장한다.

### 컬럼

| 컬럼명                  |                     타입 | 필수 | 설명              |
| -------------------- | ---------------------: | -: | --------------- |
| id                   |              BIGSERIAL |  Y | 관심 위치 ID        |
| user_id              |                 BIGINT |  Y | 회원 ID           |
| location_name        |           VARCHAR(100) |  Y | 위치 이름           |
| address              |           VARCHAR(500) |  Y | 주소              |
| sido                 |            VARCHAR(50) |  N | 시/도             |
| sigungu              |            VARCHAR(80) |  N | 시/군/구           |
| eupmyeondong         |           VARCHAR(100) |  N | 읍/면/동           |
| latitude             |         NUMERIC(10, 7) |  Y | 위도              |
| longitude            |         NUMERIC(10, 7) |  Y | 경도              |
| location             | GEOGRAPHY(POINT, 4326) |  Y | 위치              |
| radius_meters        |                INTEGER |  Y | 알림 반경           |
| notification_enabled |                BOOLEAN |  Y | 주변 당첨 판매점 알림 여부 |
| created_at           |            TIMESTAMPTZ |  Y | 생성 시각           |
| updated_at           |            TIMESTAMPTZ |  Y | 수정 시각           |
| deleted_at           |            TIMESTAMPTZ |  N | 삭제 시각           |

### DDL

```sql
CREATE TABLE user_locations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    location_name VARCHAR(100) NOT NULL,
    address VARCHAR(500) NOT NULL,
    sido VARCHAR(50) NULL,
    sigungu VARCHAR(80) NULL,
    eupmyeondong VARCHAR(100) NULL,
    latitude NUMERIC(10, 7) NOT NULL,
    longitude NUMERIC(10, 7) NOT NULL,
    location GEOGRAPHY(POINT, 4326) NOT NULL,
    radius_meters INTEGER NOT NULL DEFAULT 1000,
    notification_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL,

    CONSTRAINT fk_user_locations_user
        FOREIGN KEY (user_id)
        REFERENCES users (id),

    CONSTRAINT chk_user_locations_radius
        CHECK (radius_meters BETWEEN 100 AND 10000)
);

CREATE INDEX idx_user_locations_user_id
    ON user_locations (user_id);

CREATE INDEX idx_user_locations_location
    ON user_locations
    USING GIST (location);

CREATE UNIQUE INDEX ux_user_locations_user_name_active
    ON user_locations (user_id, location_name)
    WHERE deleted_at IS NULL;
```

---

## 3.11 notification_history

푸시 알림 발송 이력을 저장한다.

### 컬럼

| 컬럼명               |            타입 | 필수 | 설명       |
| ----------------- | ------------: | -: | -------- |
| id                |     BIGSERIAL |  Y | 알림 ID    |
| user_id           |        BIGINT |  Y | 회원 ID    |
| notification_type |   VARCHAR(50) |  Y | 알림 유형    |
| title             |  VARCHAR(200) |  Y | 제목       |
| body              | VARCHAR(1000) |  Y | 내용       |
| draw_no           |       INTEGER |  N | 관련 회차    |
| target_type       |   VARCHAR(50) |  N | 대상 타입    |
| target_id         |        BIGINT |  N | 대상 ID    |
| deduplication_key |  VARCHAR(255) |  Y | 중복 방지 키  |
| send_status       |   VARCHAR(30) |  Y | 발송 상태    |
| sent_at           |   TIMESTAMPTZ |  N | 발송 성공 시각 |
| failed_reason     |          TEXT |  N | 실패 사유    |
| created_at        |   TIMESTAMPTZ |  Y | 생성 시각    |

### notification_type 값

* LOTTO_RESULT
* LATEST_DRAW
* NEARBY_WINNING_STORE
* SERVICE_NOTICE

### send_status 값

* PENDING
* SUCCESS
* FAILED
* SKIPPED

### deduplication_key 예시

```text
LOTTO_RESULT:{drawNo}:{userId}:{userLottoNumberId}
```

```text
NEARBY_WINNING_STORE:{drawNo}:{userId}:{userLocationId}:{storeId}
```

```text
LATEST_DRAW:{drawNo}:{userId}
```

### DDL

```sql
CREATE TABLE notification_history (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    body VARCHAR(1000) NOT NULL,
    draw_no INTEGER NULL,
    target_type VARCHAR(50) NULL,
    target_id BIGINT NULL,
    deduplication_key VARCHAR(255) NOT NULL,
    send_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    sent_at TIMESTAMPTZ NULL,
    failed_reason TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_notification_history_user
        FOREIGN KEY (user_id)
        REFERENCES users (id),

    CONSTRAINT chk_notification_history_type
        CHECK (
            notification_type IN (
                'LOTTO_RESULT',
                'LATEST_DRAW',
                'NEARBY_WINNING_STORE',
                'SERVICE_NOTICE'
            )
        ),

    CONSTRAINT chk_notification_history_send_status
        CHECK (
            send_status IN (
                'PENDING',
                'SUCCESS',
                'FAILED',
                'SKIPPED'
            )
        )
);

CREATE UNIQUE INDEX ux_notification_history_deduplication_key
    ON notification_history (deduplication_key);

CREATE INDEX idx_notification_history_user_id
    ON notification_history (user_id);

CREATE INDEX idx_notification_history_draw_type
    ON notification_history (draw_no, notification_type);
```

---

## 3.12 batch_job_history

배치 실행 이력을 저장한다.

### 컬럼

| 컬럼명           |           타입 | 필수 | 설명       |
| ------------- | -----------: | -: | -------- |
| id            |    BIGSERIAL |  Y | 배치 이력 ID |
| job_name      | VARCHAR(100) |  Y | 배치명      |
| draw_no       |      INTEGER |  N | 대상 회차    |
| status        |  VARCHAR(30) |  Y | 실행 상태    |
| attempt_no    |      INTEGER |  Y | 시도 횟수    |
| started_at    |  TIMESTAMPTZ |  Y | 시작 시각    |
| finished_at   |  TIMESTAMPTZ |  N | 종료 시각    |
| error_message |         TEXT |  N | 오류 메시지   |
| created_at    |  TIMESTAMPTZ |  Y | 생성 시각    |

### job_name 값

* WEEKLY_LOTTO_BATCH
* FETCH_LOTTO_DRAW
* FETCH_WINNING_STORES
* CHECK_USER_LOTTO_RESULT
* SEND_LOTTO_RESULT_NOTIFICATION
* SEND_NEARBY_WINNING_STORE_NOTIFICATION

### status 값

* RUNNING
* SUCCESS
* FAILED
* SKIPPED

### DDL

```sql
CREATE TABLE batch_job_history (
    id BIGSERIAL PRIMARY KEY,
    job_name VARCHAR(100) NOT NULL,
    draw_no INTEGER NULL,
    status VARCHAR(30) NOT NULL,
    attempt_no INTEGER NOT NULL DEFAULT 1,
    started_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    finished_at TIMESTAMPTZ NULL,
    error_message TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_batch_job_history_status
        CHECK (status IN ('RUNNING', 'SUCCESS', 'FAILED', 'SKIPPED')),

    CONSTRAINT chk_batch_job_history_attempt
        CHECK (attempt_no >= 1)
);

CREATE INDEX idx_batch_job_history_job_draw
    ON batch_job_history (job_name, draw_no);

CREATE INDEX idx_batch_job_history_status
    ON batch_job_history (status);

CREATE UNIQUE INDEX ux_batch_job_history_success
    ON batch_job_history (job_name, draw_no)
    WHERE status = 'SUCCESS';
```

---

## 4. 핵심 관계

## 4.1 회원 관계

* users 1 : N refresh_tokens
* users 1 : N user_push_tokens
* users 1 : 1 user_notification_settings
* users 1 : N user_lotto_numbers
* users 1 : N user_locations
* users 1 : N notification_history

## 4.2 로또 결과 관계

* lotto_draws 1 : N user_lotto_results
* user_lotto_numbers 1 : N user_lotto_results

## 4.3 판매점 관계

* lottery_stores 1 : N winning_stores
* lotto_draws 1 : N winning_stores

---

## 5. 주요 쿼리

## 5.1 최신 확정 회차 조회

```sql
SELECT *
FROM lotto_draws
WHERE draw_status = 'PRIZE_CONFIRMED'
ORDER BY draw_no DESC
LIMIT 1;
```

---

## 5.2 특정 회차 당첨번호 조회

```sql
SELECT *
FROM lotto_draws
WHERE draw_no = :drawNo;
```

---

## 5.3 당첨 결과 계산 대상 번호 조회

```sql
SELECT *
FROM user_lotto_numbers
WHERE deleted_at IS NULL
  AND (
      repeat_weekly = TRUE
      OR target_draw_no = :drawNo
  );
```

---

## 5.4 내 주변 판매점 조회

```sql
SELECT
    id,
    store_name,
    address,
    phone_number,
    latitude,
    longitude,
    first_win_count,
    second_win_count,
    last_win_draw_no,
    ST_Distance(
        location,
        ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography
    ) AS distance_meters
FROM lottery_stores
WHERE deleted_at IS NULL
  AND is_active = TRUE
  AND ST_DWithin(
        location,
        ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
        :radiusMeters
  )
ORDER BY distance_meters ASC
LIMIT :limit OFFSET :offset;
```

---

## 5.5 지역/키워드 판매점 검색

```sql
SELECT
    id,
    store_name,
    address,
    phone_number,
    latitude,
    longitude,
    first_win_count,
    second_win_count,
    last_win_draw_no
FROM lottery_stores
WHERE deleted_at IS NULL
  AND is_active = TRUE
  AND (
      store_name ILIKE CONCAT('%', :keyword, '%')
      OR address ILIKE CONCAT('%', :keyword, '%')
      OR region ILIKE CONCAT('%', :keyword, '%')
      OR sido ILIKE CONCAT('%', :keyword, '%')
      OR sigungu ILIKE CONCAT('%', :keyword, '%')
      OR eupmyeondong ILIKE CONCAT('%', :keyword, '%')
      OR address_part_1 ILIKE CONCAT('%', :keyword, '%')
      OR address_part_2 ILIKE CONCAT('%', :keyword, '%')
      OR address_part_3 ILIKE CONCAT('%', :keyword, '%')
  )
ORDER BY first_win_count DESC, second_win_count DESC, last_win_draw_no DESC NULLS LAST
LIMIT :limit OFFSET :offset;
```

---

## 5.6 이번 회차 당첨 판매점 조회

```sql
SELECT
    ws.id AS winning_store_id,
    ws.draw_no,
    ws.winning_rank,
    ws.selection_type,
    ws.selection_type_code,
    ws.selection_type_text,
    ws.win_count,
    s.id AS store_id,
    s.store_name,
    s.address,
    s.phone_number,
    s.region,
    s.latitude,
    s.longitude
FROM winning_stores ws
JOIN lottery_stores s
    ON ws.store_id = s.id
WHERE ws.draw_no = :drawNo
  AND (:rank IS NULL OR ws.winning_rank = :rank)
  AND (:region IS NULL OR s.region = :region)
ORDER BY ws.winning_rank ASC, s.region ASC, ws.id ASC
LIMIT :limit OFFSET :offset;
```

---

## 5.7 관심 위치 반경 내 당첨 판매점 조회

```sql
SELECT
    ul.user_id,
    ul.id AS user_location_id,
    ul.location_name,
    ul.radius_meters,
    ws.draw_no,
    ws.winning_rank,
    ws.store_id,
    s.store_name,
    s.address,
    ST_Distance(ul.location, s.location) AS distance_meters
FROM user_locations ul
JOIN users u
    ON ul.user_id = u.id
JOIN user_notification_settings uns
    ON ul.user_id = uns.user_id
JOIN winning_stores ws
    ON ws.draw_no = :drawNo
JOIN lottery_stores s
    ON ws.store_id = s.id
WHERE u.status = 'ACTIVE'
  AND u.deleted_at IS NULL
  AND ul.deleted_at IS NULL
  AND ul.notification_enabled = TRUE
  AND uns.nearby_winning_store_enabled = TRUE
  AND s.deleted_at IS NULL
  AND s.is_active = TRUE
  AND ST_DWithin(ul.location, s.location, ul.radius_meters);
```

---

## 6. 외부 API 저장 로직

## 6.1 당첨번호 upsert 기준

기준 컬럼은 `draw_no`이다.

같은 회차가 이미 존재하면 다음 컬럼을 갱신한다.

* draw_date
* draw_status
* number_1 ~ number_6
* bonus_number
* prize_1st ~ prize_5th
* expired_date
* raw_response
* updated_at

### upsert 예시

```sql
INSERT INTO lotto_draws (
    draw_no,
    draw_date,
    draw_status,
    number_1,
    number_2,
    number_3,
    number_4,
    number_5,
    number_6,
    bonus_number,
    prize_1st,
    prize_2nd,
    prize_3rd,
    prize_4th,
    prize_5th,
    expired_date,
    raw_response
)
VALUES (
    :drawNo,
    :drawDate,
    :drawStatus,
    :number1,
    :number2,
    :number3,
    :number4,
    :number5,
    :number6,
    :bonusNumber,
    :prize1st,
    :prize2nd,
    :prize3rd,
    :prize4th,
    :prize5th,
    :expiredDate,
    CAST(:rawResponse AS JSONB)
)
ON CONFLICT (draw_no)
DO UPDATE SET
    draw_date = EXCLUDED.draw_date,
    draw_status = EXCLUDED.draw_status,
    number_1 = EXCLUDED.number_1,
    number_2 = EXCLUDED.number_2,
    number_3 = EXCLUDED.number_3,
    number_4 = EXCLUDED.number_4,
    number_5 = EXCLUDED.number_5,
    number_6 = EXCLUDED.number_6,
    bonus_number = EXCLUDED.bonus_number,
    prize_1st = EXCLUDED.prize_1st,
    prize_2nd = EXCLUDED.prize_2nd,
    prize_3rd = EXCLUDED.prize_3rd,
    prize_4th = EXCLUDED.prize_4th,
    prize_5th = EXCLUDED.prize_5th,
    expired_date = EXCLUDED.expired_date,
    raw_response = EXCLUDED.raw_response,
    updated_at = NOW();
```

---

## 6.2 판매점 upsert 기준

우선 기준 컬럼은 `source_store_id`이다.

`source_store_id`가 존재하면 해당 값으로 판매점을 식별한다.

같은 판매점이 이미 존재하면 다음 정보를 갱신한다.

* store_name
* phone_number
* region
* address
* latitude
* longitude
* location
* raw_response
* updated_at

---

## 6.3 당첨 판매점 upsert 기준

기준 조합은 다음과 같다.

* draw_no
* store_id
* winning_rank
* selection_type

동일 조합이 이미 존재하면 중복 저장하지 않는다.

---

## 7. 배치별 DB 처리

## 7.1 FETCH_LOTTO_DRAW

### 처리

1. 외부 당첨번호 API 호출
2. 응답 JSON 검증
3. `lotto_draws` upsert
4. `batch_job_history` 기록

### 성공 조건

* 외부 API 호출 성공
* `round`와 요청 회차 일치
* `drawStatus` 저장 완료

---

## 7.2 FETCH_WINNING_STORES

### 처리

1. 1등 당첨 판매점 API 호출
2. 2등 당첨 판매점 API 호출
3. `ltShpId` 기준 `lottery_stores` upsert
4. `winning_stores` upsert
5. 판매점별 누적 1등/2등 당첨 횟수 갱신
6. `batch_job_history` 기록

### 누적 당첨 횟수 갱신

`winning_stores` 기준으로 집계해 `lottery_stores`를 갱신한다.

```sql
UPDATE lottery_stores s
SET
    first_win_count = COALESCE(x.first_count, 0),
    second_win_count = COALESCE(x.second_count, 0),
    last_win_draw_no = x.last_draw_no,
    updated_at = NOW()
FROM (
    SELECT
        store_id,
        SUM(CASE WHEN winning_rank = 1 THEN win_count ELSE 0 END) AS first_count,
        SUM(CASE WHEN winning_rank = 2 THEN win_count ELSE 0 END) AS second_count,
        MAX(draw_no) AS last_draw_no
    FROM winning_stores
    GROUP BY store_id
) x
WHERE s.id = x.store_id;
```

---

## 7.3 CHECK_USER_LOTTO_RESULT

### 처리

1. `lotto_draws`에서 회차 조회
2. `draw_status = PRIZE_CONFIRMED` 확인
3. 계산 대상 번호 조회
4. 당첨번호 비교
5. 등수 계산
6. 당첨금 매핑
7. `user_lotto_results` upsert
8. `batch_job_history` 기록

---

## 7.4 SEND_LOTTO_RESULT_NOTIFICATION

### 처리

1. 당첨 결과 조회
2. 사용자 알림 설정 확인
3. FCM 활성 토큰 확인
4. `deduplication_key` 생성
5. 알림 발송
6. `notification_history` 저장

---

## 7.5 SEND_NEARBY_WINNING_STORE_NOTIFICATION

### 처리

1. 회차별 당첨 판매점 조회
2. 사용자 관심 위치와 거리 비교
3. 사용자 알림 설정 확인
4. `deduplication_key` 생성
5. 알림 발송
6. `notification_history` 저장

---

## 8. PostGIS 설정

### Extension

```sql
CREATE EXTENSION IF NOT EXISTS postgis;
```

### 판매점 location 생성

```sql
ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
```

### 관심 위치 location 생성

```sql
ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
```

---

## 9. Flyway 마이그레이션 구성

권장 파일 구성은 다음과 같다.

```text
db/migration
├── V1__create_extensions.sql
├── V2__create_users.sql
├── V3__create_auth_tables.sql
├── V4__create_notification_settings.sql
├── V5__create_user_lotto_numbers.sql
├── V6__create_lotto_draws.sql
├── V7__create_user_lotto_results.sql
├── V8__create_lottery_stores.sql
├── V9__create_winning_stores.sql
├── V10__create_user_locations.sql
├── V11__create_notification_history.sql
├── V12__create_batch_job_history.sql
```

---

## 10. MVP 단계별 테이블 사용 범위

## 10.1 MVP 1차

* users
* refresh_tokens
* user_notification_settings
* user_push_tokens
* user_lotto_numbers
* lotto_draws
* user_lotto_results
* notification_history
* batch_job_history

## 10.2 MVP 2차

* lottery_stores

## 10.3 MVP 3차

* winning_stores
* user_locations

## 10.4 MVP 4차

초기에는 별도 테이블 없이 구현한다.

확장 시 추가 후보:

* lotto_number_scan_histories

---

## 11. 향후 확장 테이블 후보

## 11.1 lotto_number_scan_histories

QR/OCR/텍스트 번호 입력 이력을 저장한다.

예상 컬럼:

* id
* user_id
* input_type
* original_text
* parsed_numbers
* parse_status
* failed_reason
* created_at

## 11.2 favorite_stores

사용자가 즐겨찾기한 판매점을 저장한다.

예상 컬럼:

* id
* user_id
* store_id
* created_at

## 11.3 store_visit_notes

사용자가 판매점에 남긴 개인 메모를 저장한다.

예상 컬럼:

* id
* user_id
* store_id
* memo
* created_at
* updated_at

---

## 12. 구현 체크포인트

## 12.1 당첨번호 저장

* `drawStatus = NOT_DRAWN`이면 번호 0 저장 가능
* `drawStatus = PRIZE_CONFIRMED`이면 번호 1~45 검증
* 확정 상태에서는 보너스 번호 중복 불가
* 확정 상태에서만 사용자 결과 계산 가능

## 12.2 당첨 판매점 저장

* `ltShpId`를 `source_store_id`로 저장
* `shpLat`, `shpLot`으로 PostGIS `location` 생성
* `atmtPsvYn` 원본 코드 저장
* 내부 `selection_type` 변환값 저장
* 원본 응답 JSON 저장

## 12.3 알림 중복 방지

* `deduplication_key`를 생성한다.
* `notification_history.deduplication_key` 유니크 인덱스로 중복 발송을 방지한다.

## 12.4 배치 중복 방지

* `batch_job_history`에서 동일 `job_name`, `draw_no`, `SUCCESS` 이력을 확인한다.
* 성공 이력이 있으면 같은 작업을 다시 실행하지 않는다.
* 관리자 강제 재실행 시 성공 이력을 무시하고 재처리할 수 있다.

## 12.5 전체 판매점 마스터 확장

당첨 판매점 API로 수집되는 데이터는 당첨 이력이 있는 판매점 중심으로 쌓인다.

내 주변 전체 로또 판매점 조회까지 구현하려면 다음 중 하나를 추가하면 된다.

* 전체 판매점 목록 수동 적재
* 별도 판매점 조회 API 연동
* 관리자 CSV 업로드
* 판매점 데이터 배치 수집 기능
