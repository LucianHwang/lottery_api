# 엔티티와 테이블

- 원문: [DB 설계서 v0.2](<archive/프로젝트 설계서/DB 설계서.md>), [패키지 구조 및 도메인별 클래스 설계서](<archive/프로젝트 설계서/패키지 구조 및 도메인별 클래스 설계서.md>)
- **[변경]** 은 확정된 결정에 따라 원문과 달라진 곳, **[제안 P번호]** 는 확인이 필요한 곳이다. 내용은 [decisions.md](decisions.md)에 있다. 제안은 아래 테이블에 아직 반영하지 않았다.
- 1차 테이블은 DDL까지, 이후 단계 테이블은 컬럼과 바뀐 점만 적었다.

## 전체 목록

| 테이블 | 엔티티 | 설명 | 단계 | 원문 이름 |
|---|---|---|---|---|
| members | Member | 회원 정보 | 1차 | users |
| member_lotto_numbers | MemberLottoNumber | 저장한 로또 번호 | 1차 | user_lotto_numbers |
| lotto_draws | LottoDraw | 회차별 당첨번호와 당첨금 | 1차 | 같음 |
| member_lotto_results | MemberLottoResult | 번호별 당첨 결과 | 1차 | user_lotto_results |
| batch_job_history | BatchJobHistory | 배치 실행 이력 | 1차 | 같음 |
| lottery_stores | LotteryStore | 판매점 마스터 | 1차 **[변경]** | 같음 |
| winning_stores | WinningStore | 회차별 당첨 판매점 | 1차 **[변경]** | 같음 |
| member_locations | MemberLocation | 관심 위치 | 3차 | user_locations |
| member_push_tokens | MemberPushToken | FCM 토큰 | 푸시 도입 시점 **[변경]** | user_push_tokens |
| member_notification_settings | MemberNotificationSetting | 알림 설정 | 푸시 도입 시점 **[변경]** | user_notification_settings |
| notification_history | NotificationHistory | 알림 발송 이력 | 푸시 도입 시점 **[변경]** | 같음 |

**[변경]** `refresh_tokens`는 Supabase Auth가 대신하므로 만들지 않는다.

**[변경]** 회원 이름을 `members`로 통일하면서 `user_*` 테이블은 `member_*`로, `user_id` 컬럼은 `member_id`로 바꿨다.

## 관계

* members 1 : N member_lotto_numbers
* members 1 : N member_lotto_results
* members 1 : N member_locations
* members 1 : N member_push_tokens
* members 1 : 1 member_notification_settings
* members 1 : N notification_history
* lotto_draws 1 : N member_lotto_results
* member_lotto_numbers 1 : N member_lotto_results
* lottery_stores 1 : N winning_stores
* lotto_draws 1 : N winning_stores

## 공통 규칙

* 기본키는 `BIGSERIAL` 기반 `id`를 쓴다. **[변경]** `members.id`만 예외로, Supabase 토큰의 `sub`와 같은 UUID를 쓴다.
* **[변경]** `auth.users`에는 외래키를 걸지 않는다.
* 주요 테이블은 `created_at`, `updated_at`을 가진다.
* `members`, `member_lotto_numbers`, `member_locations`는 실제 삭제 대신 `deleted_at`을 기록한다.
* 스키마는 Flyway로만 바꾸고, `ddl-auto`는 `validate`로 둔다.

---

# 1차 테이블

## members

**[변경]** 원문의 `password_hash`와 `email`을 없앴다. 비밀번호와 이메일은 Supabase Auth만 가진다. 위치 기반 서비스 동의와 푸시 알림 동의 시각은 해당 기능을 만들 때 추가한다.

| 컬럼 | 타입 | 필수 | 설명 |
|---|---|:-:|---|
| id | UUID | Y | 회원 ID. 토큰의 `sub` |
| nickname | VARCHAR(50) | Y | 닉네임 |
| status | VARCHAR(30) | Y | ACTIVE, WITHDRAWN, SUSPENDED |
| terms_agreed_at | TIMESTAMPTZ | Y | 이용약관 동의 시각 |
| privacy_agreed_at | TIMESTAMPTZ | Y | 개인정보 처리방침 동의 시각 |
| created_at | TIMESTAMPTZ | Y | 생성 시각 |
| updated_at | TIMESTAMPTZ | Y | 수정 시각 |
| deleted_at | TIMESTAMPTZ | N | 탈퇴 시각 |

**[변경]** 탈퇴해도 닉네임, 저장한 번호, 결과는 남긴다. 탈퇴한 회원의 번호는 매주 결과를 계산할 때 뺀다.

```sql
CREATE TABLE members (
    id UUID PRIMARY KEY,
    nickname VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    terms_agreed_at TIMESTAMPTZ NOT NULL,
    privacy_agreed_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL,

    CONSTRAINT chk_members_status
        CHECK (status IN ('ACTIVE', 'WITHDRAWN', 'SUSPENDED'))
);
```

## member_lotto_numbers

**[변경]** 번호별 알림 여부(`notification_enabled`)는 푸시를 도입할 때 추가한다.

| 컬럼 | 타입 | 필수 | 설명 |
|---|---|:-:|---|
| id | BIGSERIAL | Y | 번호 세트 ID |
| member_id | UUID | Y | 회원 ID |
| title | VARCHAR(100) | Y | 번호 세트 이름 |
| number_1 ~ number_6 | SMALLINT | Y | 번호. 오름차순 |
| target_draw_no | INTEGER | N | 대상 회차. `repeat_weekly`가 false면 필수 **[변경]** |
| repeat_weekly | BOOLEAN | Y | 매주 반복 확인 여부 |
| check_from_draw_no | INTEGER | Y | 이 회차부터 확인. 저장하거나 번호, 회차를 고친 다음 첫 추첨. V11에서 추가 **[변경]** |
| memo | VARCHAR(500) | N | 메모 |
| ticket_hash | VARCHAR(64) | N | QR로 등록한 용지의 QR 값(SHA-256). 직접 입력하면 NULL. V13에서 추가 **[변경]** |
| created_at | TIMESTAMPTZ | Y | 생성 시각 |
| updated_at | TIMESTAMPTZ | Y | 수정 시각 |
| deleted_at | TIMESTAMPTZ | N | 삭제 시각 |

```sql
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

    CONSTRAINT chk_member_lotto_numbers_target
        CHECK (repeat_weekly = (target_draw_no IS NULL))
);

CREATE INDEX idx_member_lotto_numbers_member_id
    ON member_lotto_numbers (member_id);

CREATE INDEX idx_member_lotto_numbers_target_draw_no
    ON member_lotto_numbers (target_draw_no);

CREATE INDEX idx_member_lotto_numbers_repeat_weekly
    ON member_lotto_numbers (repeat_weekly);
```

## lotto_draws

**[변경]** 원문에 1~3등 당첨자 수를 추가하고 4등과 5등 당첨금을 뺐다. 아래 SQL은 V1이다. 당첨자 수 컬럼은 V2에서 추가했고(V3과 V5에서 NULL 허용 여부만 바꿈), 4등과 5등 컬럼은 V4에서 없앴다.

| 컬럼 | 타입 | 필수 | 설명 | 외부 필드 |
|---|---|:-:|---|---|
| id | BIGSERIAL | Y | 회차 ID | |
| draw_no | INTEGER | Y | 회차 번호 | ltEpsd |
| draw_date | DATE | Y | 추첨일 | ltRflYmd |
| draw_status | VARCHAR(30) | Y | PRIZE_CONFIRMED, NOT_DRAWN | 없음. 결과가 있는 회차만 PRIZE_CONFIRMED로 저장 **[변경]** |
| number_1 ~ number_6 | SMALLINT | Y | 당첨번호 | tm1WnNo ~ tm6WnNo |
| bonus_number | SMALLINT | Y | 보너스 번호 | bnsWnNo |
| prize_1st ~ prize_3rd | BIGINT | Y | 1~3등 당첨금 **[변경]** | rnk1WnAmt ~ rnk3WnAmt |
| winner_count_1st ~ winner_count_3rd | INTEGER | Y | 1~3등 당첨자 수 **[변경]** | rnk1WnNope ~ rnk3WnNope |
| expired_date | DATE | N | 만료일 | 없음. 1200~1255회만 값이 있음 **[변경]** |
| raw_response | JSONB | N | 외부 API 원본 응답 | |
| created_at | TIMESTAMPTZ | Y | 생성 시각 | |
| updated_at | TIMESTAMPTZ | Y | 수정 시각 | |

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

같은 회차를 다시 수집하면 `draw_no` 기준으로 덮어쓴다(upsert). **[변경]** 추첨 전 회차는 저장하지 않는다.

내 번호의 4등과 5등 당첨 판정은 그대로 한다. 당첨금은 5만 원과 5천 원으로 고정이다.

회차와 당첨점을 262회부터 최신 회차까지 채우려면 `backend/`에서 아래 명령을 실행한다. 이미 저장된 회차는 갱신하고, 당첨점은 없는 회차만 최근 회차부터 채운다. 당첨점은 2초에 한 회차씩 받으므로 처음에는 30분 넘게 걸린다. 도중에 접속이 막혀 멈추면 나중에 다시 실행한다.

```bash
./gradlew bootRun --args='--app.draw-backfill.enabled=true'
```

## member_lotto_results

**[변경]** 계산할 때 쓴 번호 6개를 함께 저장한다. 번호를 고쳐도 지난 결과가 바뀌지 않는다.

당첨번호를 저장한 직후, 삭제하지 않았고 `check_from_draw_no`가 그 회차 이하인 번호 중 매주 확인하거나 대상 회차가 같은 번호를 계산한다. 이미 결과가 있으면 건너뛰므로 다시 실행해도 되고, 지난주를 놓쳤으면 그 회차도 함께 계산한다.

추첨(20:35)과 결과 저장(20:55 이후) 사이에 번호나 회차를 고치거나 번호를 삭제하면 그 회차의 결과는 남지 않는다.

| 컬럼 | 타입 | 필수 | 설명 |
|---|---|:-:|---|
| id | BIGSERIAL | Y | 결과 ID |
| member_id | UUID | Y | 회원 ID |
| member_lotto_number_id | BIGINT | Y | 번호 세트 ID |
| draw_no | INTEGER | Y | 회차 |
| number_1 ~ number_6 | SMALLINT | Y | 계산할 때의 번호 **[변경]** |
| matched_count | SMALLINT | Y | 일치 번호 수 |
| bonus_matched | BOOLEAN | Y | 보너스 번호 일치 여부 |
| result_rank | SMALLINT | N | 1~5등. 낙첨이면 NULL |
| prize_amount | BIGINT | Y | 당첨금 |
| checked_at | TIMESTAMPTZ | Y | 확인 시각 |
| created_at | TIMESTAMPTZ | Y | 생성 시각 |

```sql
CREATE TABLE member_lotto_results (
    id BIGSERIAL PRIMARY KEY,
    member_id UUID NOT NULL,
    member_lotto_number_id BIGINT NOT NULL,
    draw_no INTEGER NOT NULL,
    number_1 SMALLINT NOT NULL,
    number_2 SMALLINT NOT NULL,
    number_3 SMALLINT NOT NULL,
    number_4 SMALLINT NOT NULL,
    number_5 SMALLINT NOT NULL,
    number_6 SMALLINT NOT NULL,
    matched_count SMALLINT NOT NULL,
    bonus_matched BOOLEAN NOT NULL DEFAULT FALSE,
    result_rank SMALLINT NULL,
    prize_amount BIGINT NOT NULL DEFAULT 0,
    checked_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_member_lotto_results_member
        FOREIGN KEY (member_id)
        REFERENCES members (id),

    CONSTRAINT fk_member_lotto_results_lotto_number
        FOREIGN KEY (member_lotto_number_id)
        REFERENCES member_lotto_numbers (id),

    CONSTRAINT fk_member_lotto_results_draw_no
        FOREIGN KEY (draw_no)
        REFERENCES lotto_draws (draw_no),

    CONSTRAINT chk_member_lotto_results_matched_count
        CHECK (matched_count BETWEEN 0 AND 6),

    CONSTRAINT chk_member_lotto_results_rank
        CHECK (result_rank IS NULL OR result_rank BETWEEN 1 AND 5),

    CONSTRAINT chk_member_lotto_results_prize_amount
        CHECK (prize_amount >= 0)
);

CREATE UNIQUE INDEX ux_member_lotto_results_number_draw
    ON member_lotto_results (member_lotto_number_id, draw_no);

CREATE INDEX idx_member_lotto_results_member_draw
    ON member_lotto_results (member_id, draw_no);
```

## batch_job_history

**[변경]** `forced` 컬럼을 추가하고 성공 유니크 인덱스에서 강제 실행을 뺐다. 원문대로면 `force = true`로 다시 성공했을 때 유니크 인덱스에 걸린다.

| 컬럼 | 타입 | 필수 | 설명 |
|---|---|:-:|---|
| id | BIGSERIAL | Y | 배치 이력 ID |
| job_name | VARCHAR(100) | Y | 배치명 |
| draw_no | INTEGER | N | 대상 회차 |
| status | VARCHAR(30) | Y | RUNNING, SUCCESS, FAILED, SKIPPED. 추첨 결과가 아직 없으면 SKIPPED **[변경]** |
| attempt_no | INTEGER | Y | 시도 횟수 |
| forced | BOOLEAN | Y | 강제 재실행 여부 **[변경]** |
| started_at | TIMESTAMPTZ | Y | 시작 시각 |
| finished_at | TIMESTAMPTZ | N | 종료 시각 |
| error_message | TEXT | N | 오류 메시지 |
| created_at | TIMESTAMPTZ | Y | 생성 시각 |

| job_name | 단계 |
|---|---|
| WEEKLY_LOTTO_BATCH | 1차 |
| FETCH_LOTTO_DRAW | 1차 |
| CHECK_USER_LOTTO_RESULT | 1차 |
| FETCH_WINNING_STORES | 1차 **[변경]** |
| FETCH_LOTTERY_STORES. 회차와 상관없어 `draw_no`를 비워 둔다 | 2차 **[변경]** |
| SEND_LOTTO_RESULT_NOTIFICATION | 푸시 도입 시점 |
| SEND_NEARBY_WINNING_STORE_NOTIFICATION | 3차 |

```sql
CREATE TABLE batch_job_history (
    id BIGSERIAL PRIMARY KEY,
    job_name VARCHAR(100) NOT NULL,
    draw_no INTEGER NULL,
    status VARCHAR(30) NOT NULL,
    attempt_no INTEGER NOT NULL DEFAULT 1,
    forced BOOLEAN NOT NULL DEFAULT FALSE,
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
    WHERE status = 'SUCCESS' AND forced = FALSE;
```

## lottery_stores

**[변경]** 회차 화면에 당첨점을 보여주려고 1차로 앞당겼다. 2차에서 `eupmyeondong`과 `is_active`를 추가했다.

| 컬럼 | 타입 | 필수 | 설명 | 외부 필드 |
|---|---|:-:|---|---|
| id | BIGSERIAL | Y | 판매점 ID | |
| source_store_id | VARCHAR(100) | Y | 외부 판매점 ID | ltShpId |
| store_name | VARCHAR(200) | Y | 판매점명 | shpNm, conmNm |
| phone_number | VARCHAR(50) | N | 전화번호 | shpTelno |
| region | VARCHAR(50) | Y | 시/도 | region, tm1BplcLctnAddr |
| eupmyeondong | VARCHAR(100) | N | 읍/면/동. 도로명 주소에는 없어 동 이름으로 검색할 때 쓴다 | tm3BplcLctnAddr |
| address | VARCHAR(500) | Y | 도로명 주소. 없으면 지번 주소. 폐점해서 주소가 없으면 당첨 당시 주소 | shpAddr, befAddr, bplcRdnmDaddr |
| latitude | NUMERIC(10, 7) | N | 위도. 예전 회차에 빠진 값이 있을 수 있어 비워 둘 수 있게 함 **[변경]** | shpLat |
| longitude | NUMERIC(10, 7) | N | 경도 | shpLot |
| is_online | BOOLEAN | Y | 온라인 판매처 여부 **[변경]** | |
| is_active | BOOLEAN | Y | 지금 로또를 파는지. 전국 판매점 목록에 있으면 참이고, 참인 판매점만 지도에 보여준다 **[변경]** | |
| created_at, updated_at | TIMESTAMPTZ | Y | 생성, 수정 시각 | |

* **[변경]** 실제 응답에 값이 없는 `address_part_1`~`address_part_4`를 없앴다.
* **[변경]** 원문의 `location`, 누적 당첨 횟수, 최근 당첨 회차 컬럼은 두지 않는다. 거리는 위도와 경도로, 횟수는 `winning_stores`에서 조회할 때 계산한다. `sido`와 `sigungu`는 `region`과 `address`에 있고, `deleted_at`은 `is_active`가 대신한다.
* **[변경]** `is_online`이 참인 판매점은 지도, 주변 조회, 주변 알림에서 제외한다. 당첨 판매점 목록에는 보여준다.

```sql
-- V12에서 eupmyeondong, is_active를 추가했다.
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
```

전국 판매점은 매달 1일 04:00에 수집한다. 처음 채우거나 바로 갱신하려면 `backend/`에서 아래 명령을 실행한다. 2초에 10곳씩 받아 30분 넘게 걸린다. 모두 받은 다음 한 번에 저장하므로, 도중에 멈추면 저장된 것이 없고 다시 실행해야 한다.

```bash
./gradlew bootRun --args='--app.store-backfill.enabled=true'
```

## winning_stores

| 컬럼 | 타입 | 필수 | 설명 | 외부 필드 |
|---|---|:-:|---|---|
| id | BIGSERIAL | Y | 당첨 판매점 ID | |
| draw_no | INTEGER | Y | 회차 | srchLtEpsd |
| store_id | BIGINT | Y | 판매점 ID | ltShpId로 매핑 |
| winning_rank | SMALLINT | Y | 1등 또는 2등 | wnShpRnk |
| selection_type | VARCHAR(30) | Y | AUTO, MANUAL, SEMI_AUTO, UNKNOWN | 변환값 |
| selection_type_code | VARCHAR(10) | N | Q, M, B | atmtPsvYn |
| selection_type_text | VARCHAR(30) | N | 자동, 수동, 반자동 | atmtPsvYnTxt |
| win_count | INTEGER | Y | 같은 판매점 당첨 건수 | 같은 조합의 행 수 **[변경]** |
| store_name_snapshot | VARCHAR(200) | Y | 저장할 때의 판매점명 **[변경]** | shpNm |
| store_address_snapshot | VARCHAR(500) | Y | 저장할 때의 주소. 폐점해서 없으면 당첨 당시 주소 **[변경]** | shpAddr, befAddr |
| raw_response | JSONB | N | 외부 API 원본 응답. 합친 행을 배열로 저장 **[변경]** | |
| created_at | TIMESTAMPTZ | Y | 생성 시각 | |

* 유니크 기준은 원문대로 `draw_no, store_id, winning_rank, selection_type`이다.
* **[변경]** 같은 조합이 여러 번 나오면 버리지 않고 `win_count`에 행 수를 저장한다. 다시 수집할 때는 더하지 않고 새 값으로 덮어쓴다.
* **[변경]** 여러 행이 하나로 합쳐지므로 `external_row_no`를 없앴다.
* **[변경]** 262회부터 저장한다. 당첨 건수가 `lotto_draws`의 1등, 2등 당첨자 수와 같을 때만 저장한다. 동행복권 목록에 2등 한 건이 빠져 있는 572회는 예외로 52건만 저장한다.

```sql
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
```

---

# 이후 단계 테이블

제약조건과 인덱스는 원문 DDL을 바탕으로 해당 단계에서 다시 정리한다.

## member_locations (3차)

| 컬럼 | 타입 | 필수 | 설명 |
|---|---|:-:|---|
| id | BIGSERIAL | Y | 관심 위치 ID |
| member_id | UUID | Y | 회원 ID |
| location_name | VARCHAR(100) | Y | 위치 이름. 회원별로 중복 불가 |
| address | VARCHAR(500) | Y | 주소 |
| sido, sigungu, eupmyeondong | VARCHAR | N | 시/도, 시/군/구, 읍/면/동 |
| latitude, longitude | NUMERIC(10, 7) | Y | 위도, 경도 |
| location | GEOGRAPHY(POINT, 4326) | Y | 위치 |
| radius_meters | INTEGER | Y | 알림 반경. 기본 1000, 100~10000 |
| notification_enabled | BOOLEAN | Y | 주변 당첨 판매점 알림 여부 |
| created_at, updated_at | TIMESTAMPTZ | Y | 생성, 수정 시각 |
| deleted_at | TIMESTAMPTZ | N | 삭제 시각 |

## member_push_tokens (푸시 도입 시점)

| 컬럼 | 타입 | 필수 | 설명 |
|---|---|:-:|---|
| id | BIGSERIAL | Y | 푸시 토큰 ID |
| member_id | UUID | Y | 회원 ID |
| fcm_token | TEXT | Y | FCM 토큰. 중복 불가 |
| platform | VARCHAR(30) | Y | WEB, ANDROID, IOS |
| device_type | VARCHAR(30) | Y | MOBILE, TABLET, DESKTOP, UNKNOWN |
| app_type | VARCHAR(30) | Y | MOBILE_WEB, WEBVIEW_APP, NATIVE_APP |
| browser_name | VARCHAR(100) | N | 브라우저명 |
| is_active | BOOLEAN | Y | 활성 여부 |
| last_used_at | TIMESTAMPTZ | N | 마지막 사용 시각 |
| created_at, updated_at | TIMESTAMPTZ | Y | 생성, 수정 시각 |

`app_type` 값은 Capacitor 기준으로 푸시 도입 시점에 다시 정한다.

## member_notification_settings (푸시 도입 시점)

| 컬럼 | 타입 | 필수 | 설명 |
|---|---|:-:|---|
| id | BIGSERIAL | Y | 알림 설정 ID |
| member_id | UUID | Y | 회원 ID. 중복 불가 |
| lotto_result_enabled | BOOLEAN | Y | 내 번호 당첨 결과 알림 |
| latest_draw_enabled | BOOLEAN | Y | 최신 회차 당첨번호 알림 |
| nearby_winning_store_enabled | BOOLEAN | Y | 주변 당첨 판매점 알림 |
| service_notice_enabled | BOOLEAN | Y | 서비스 공지 알림 |
| created_at, updated_at | TIMESTAMPTZ | Y | 생성, 수정 시각 |

도입할 때 이미 가입한 회원의 기본 설정도 함께 만들어야 한다.

## notification_history (푸시 도입 시점)

| 컬럼 | 타입 | 필수 | 설명 |
|---|---|:-:|---|
| id | BIGSERIAL | Y | 알림 ID |
| member_id | UUID | Y | 회원 ID |
| notification_type | VARCHAR(50) | Y | LOTTO_RESULT, LATEST_DRAW, NEARBY_WINNING_STORE, SERVICE_NOTICE |
| title | VARCHAR(200) | Y | 제목 |
| body | VARCHAR(1000) | Y | 내용 |
| draw_no | INTEGER | N | 관련 회차 |
| target_type | VARCHAR(50) | N | 대상 타입 |
| target_id | BIGINT | N | 대상 ID |
| deduplication_key | VARCHAR(255) | Y | 중복 방지 키. 중복 불가 |
| send_status | VARCHAR(30) | Y | PENDING, SUCCESS, FAILED, SKIPPED |
| sent_at | TIMESTAMPTZ | N | 발송 성공 시각 |
| failed_reason | TEXT | N | 실패 사유 |
| created_at | TIMESTAMPTZ | Y | 생성 시각 |

중복 방지 키:

```text
LOTTO_RESULT:{drawNo}:{memberId}:{memberLottoNumberId}
NEARBY_WINNING_STORE:{drawNo}:{memberId}:{memberLocationId}:{storeId}
LATEST_DRAW:{drawNo}:{memberId}
```

---

# Flyway 파일 계획

**[변경]** 원문은 V1~V12를 한 번에 만들지만, 적용된 파일은 수정할 수 없으므로 필요한 시점에 하나씩 추가한다.

| 파일 | 만드는 시점 |
|---|---|
| `V1__create_lotto_draws.sql` | 뼈대 생성 |
| `V2__add_winner_counts_to_lotto_draws.sql` | 회차 화면 |
| `V3__allow_unknown_winner_counts.sql` | 회차 화면 |
| `V4__drop_rank4_and_rank5_from_lotto_draws.sql` | 회차 화면 |
| `V5__require_winner_counts.sql` | 회차 화면 |
| `V6__create_batch_job_history.sql` | 회차 자동 저장 배치 |
| `V7__create_winning_stores.sql` | 회차 화면의 당첨점 |
| `V8__create_members.sql` | 로그인 |
| `V9__revoke_supabase_api_access.sql` | 개발 DB를 Supabase로 변경 |
| `V10__create_member_lotto_numbers.sql` | 내 번호 |
| `V11__create_member_lotto_results.sql` | 당첨 결과 |
| `V12__add_sales_info_to_lottery_stores.sql` | 전국 판매점 수집 |
| `V13__add_ticket_hash_to_member_lotto_numbers.sql` | QR로 등록한 용지 구분 |

# JPA로 옮길 때 주의할 점

* 원문 엔티티는 `SMALLINT` 컬럼을 `Integer`로 매핑한다. `ddl-auto: validate`에서는 타입이 달라 기동에 실패할 수 있으므로 `@JdbcTypeCode(SqlTypes.SMALLINT)`를 붙이거나 `Short`를 쓴다.
* `members.id`는 직접 넣는 값이라, Spring Data의 `save()`가 새 회원을 수정으로 판단해 조회를 먼저 실행한다. `Persistable`을 구현하면 피할 수 있다.
* 원문은 다른 엔티티를 `@ManyToOne` 대신 ID 값으로 들고 있다. 이 방식을 유지하고, 연관관계가 필요하면 LAZY로 둔다. 내 당첨 결과 목록은 번호 세트 이름과 번호도 필요하므로 조인으로 한 번에 조회한다.
