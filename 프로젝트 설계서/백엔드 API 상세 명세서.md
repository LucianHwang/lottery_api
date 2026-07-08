# LottoMate 백엔드 API 상세 명세서 v0.1

## 1. 문서 개요

이 문서는 LottoMate 백엔드 API의 상세 명세를 정의한다.

LottoMate 백엔드는 Spring Boot 기반 REST API 서버로 구성한다.
프론트엔드는 Next.js 모바일 웹이며, 향후 앱 웹뷰에서도 동일 API를 사용한다.

백엔드는 다음 역할을 담당한다.

* 이메일 회원가입 및 로그인
* JWT 인증
* 사용자 로또 번호 저장/조회/수정/삭제
* 로또 당첨번호 조회
* 사용자 번호 당첨 결과 조회
* 로또 판매점 조회
* 당첨 판매점 조회
* 관심 위치 관리
* FCM 푸시 토큰 관리
* 알림 설정 관리
* 매주 토요일 20:55 당첨번호 및 당첨 판매점 수집 배치
* 사용자 당첨 여부 계산 배치
* 관심 위치 주변 당첨 판매점 알림 배치

---

## 2. 외부 로또 API 연동 방식

## 2.1 특정 회차 당첨번호 조회 API

### Method

`GET`

### URL

```text
https://qr.dhlottery.co.kr/api/lottery/LOTTO/draw/{drawNo}
```

### Path Variable

| 이름     | 타입      | 설명    |
| ------ | ------- | ----- |
| drawNo | Integer | 추첨 회차 |

### 외부 응답 예시

```json
{
  "round": 1212,
  "prize": {
    "prize1st": 2654089032,
    "prize2nd": 67192128,
    "prize3rd": 1524463,
    "prize4th": 50000,
    "prize5th": 5000
  },
  "drawDate": "2026-02-21",
  "drawStatus": "PRIZE_CONFIRMED",
  "drawNo1": 5,
  "drawNo2": 8,
  "drawNo3": 25,
  "drawNo4": 31,
  "drawNo5": 41,
  "drawNo6": 44,
  "bonusNo": 45,
  "expiredDate": null
}
```

### drawStatus

| 값               | 의미    | 처리 방식                        |
| --------------- | ----- | ---------------------------- |
| PRIZE_CONFIRMED | 추첨 완료 | DB 저장 및 후속 배치 진행             |
| NOT_DRAWN       | 미추첨   | DB 저장 가능, 사용자 결과 계산은 진행하지 않음 |

### LottoMate 내부 저장 기준

외부 API 응답은 `lotto_draws` 테이블에 저장한다.

| 외부 필드          | 내부 컬럼        |
| -------------- | ------------ |
| round          | draw_no      |
| prize.prize1st | prize_1st    |
| prize.prize2nd | prize_2nd    |
| prize.prize3rd | prize_3rd    |
| prize.prize4th | prize_4th    |
| prize.prize5th | prize_5th    |
| drawDate       | draw_date    |
| drawStatus     | draw_status  |
| drawNo1        | number_1     |
| drawNo2        | number_2     |
| drawNo3        | number_3     |
| drawNo4        | number_4     |
| drawNo5        | number_5     |
| drawNo6        | number_6     |
| bonusNo        | bonus_number |
| expiredDate    | expired_date |

---

## 2.2 특정 회차 당첨 판매점 조회 API

### Method

`GET`

### URL

```text
https://www.dhlottery.co.kr/wnprchsplcsrch/selectLtWnShp.do?srchWnShpRnk={rank}&srchLtEpsd={drawNo}
```

### Query Parameter

| 이름           | 타입      | 설명            |
| ------------ | ------- | ------------- |
| srchWnShpRnk | Integer | 조회 등수. 1 또는 2 |
| srchLtEpsd   | Integer | 추첨 회차         |

### 외부 응답 예시

```json
{
  "resultCode": null,
  "resultMessage": null,
  "data": {
    "total": 12,
    "list": [
      {
        "rnum": 12,
        "shpNm": "지원물산",
        "shpTelno": "02-978-5479",
        "region": "서울",
        "tm1ShpLctnAddr": "서울",
        "tm2ShpLctnAddr": "노원구",
        "tm3ShpLctnAddr": "공릉로 108",
        "tm4ShpLctnAddr": null,
        "shpAddr": "서울 노원구 공릉로 108",
        "atmtPsvYn": "Q",
        "atmtPsvYnTxt": "자동",
        "ltShpId": "11101357",
        "wnShpRnk": 1,
        "shpLat": 37.619831,
        "shpLot": 127.078092
      }
    ]
  }
}
```

### atmtPsvYn 매핑

| 외부 코드 | 외부 텍스트 | 내부 selection_type |
| ----- | ------ | ----------------- |
| Q     | 자동     | AUTO              |
| M     | 수동     | MANUAL            |
| B     | 반자동    | SEMI_AUTO         |
| 그 외   | 알 수 없음 | UNKNOWN           |

### LottoMate 내부 저장 기준

판매점 기본 정보는 `lottery_stores`에 저장한다.

| 외부 필드           | 내부 컬럼                     |
| --------------- | ------------------------- |
| ltShpId         | source_store_id           |
| shpNm           | store_name                |
| shpTelno        | phone_number              |
| region          | sido                      |
| tm1ShpLctnAddr  | sido 또는 address_part_1    |
| tm2ShpLctnAddr  | sigungu 또는 address_part_2 |
| tm3ShpLctnAddr  | address_part_3            |
| tm4ShpLctnAddr  | address_part_4            |
| shpAddr         | address                   |
| shpLat          | latitude                  |
| shpLot          | longitude                 |
| shpLat + shpLot | location                  |

회차별 당첨 판매점 정보는 `winning_stores`에 저장한다.

| 외부 필드        | 내부 컬럼                          |
| ------------ | ------------------------------ |
| srchLtEpsd   | draw_no                        |
| ltShpId      | source_store_id 기반 store_id 매핑 |
| wnShpRnk     | winning_rank                   |
| atmtPsvYn    | selection_type_code            |
| atmtPsvYnTxt | selection_type_text            |
| 변환값          | selection_type                 |
| rnum         | external_row_no                |

---

## 3. DB 설계서 수정 사항

기존 DB 설계서에서 아래 테이블을 수정한다.

## 3.1 lotto_draws 수정

기존 `first_prize_amount` 중심 구조를 1~5등 당첨금 구조로 변경한다.

### 변경 후 주요 컬럼

| 컬럼명                 | 타입          | 설명           |
| ------------------- | ----------- | ------------ |
| draw_no             | INTEGER     | 회차 번호        |
| draw_date           | DATE        | 추첨일          |
| draw_status         | VARCHAR(30) | 추첨 상태        |
| number_1 ~ number_6 | SMALLINT    | 당첨번호         |
| bonus_number        | SMALLINT    | 보너스 번호       |
| prize_1st           | BIGINT      | 1등 당첨금       |
| prize_2nd           | BIGINT      | 2등 당첨금       |
| prize_3rd           | BIGINT      | 3등 당첨금       |
| prize_4th           | BIGINT      | 4등 당첨금       |
| prize_5th           | BIGINT      | 5등 당첨금       |
| expired_date        | DATE        | 만료일          |
| raw_response        | JSONB       | 외부 API 원본 응답 |

### draw_status 값

* `PRIZE_CONFIRMED`
* `NOT_DRAWN`

### 수정 DDL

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

    CONSTRAINT chk_lotto_draws_numbers_range
        CHECK (
            number_1 BETWEEN 0 AND 45
            AND number_2 BETWEEN 0 AND 45
            AND number_3 BETWEEN 0 AND 45
            AND number_4 BETWEEN 0 AND 45
            AND number_5 BETWEEN 0 AND 45
            AND number_6 BETWEEN 0 AND 45
            AND bonus_number BETWEEN 0 AND 45
        )
);

CREATE UNIQUE INDEX ux_lotto_draws_draw_no
    ON lotto_draws (draw_no);

CREATE INDEX idx_lotto_draws_draw_date
    ON lotto_draws (draw_date);

CREATE INDEX idx_lotto_draws_draw_status
    ON lotto_draws (draw_status);
```

미추첨 상태에서는 번호와 당첨금이 0으로 내려올 수 있으므로 `0~45` 범위를 허용한다.
사용자 당첨 결과 계산은 `draw_status = 'PRIZE_CONFIRMED'`일 때만 수행한다.

---

## 3.2 lottery_stores 수정

외부 당첨 판매점 API의 `ltShpId`를 `source_store_id`로 저장한다.

### 추가 권장 컬럼

| 컬럼명             | 타입           | 설명          |
| --------------- | ------------ | ----------- |
| source_store_id | VARCHAR(100) | 동행복권 판매점 ID |
| address_part_1  | VARCHAR(100) | 주소 1단계      |
| address_part_2  | VARCHAR(100) | 주소 2단계      |
| address_part_3  | VARCHAR(200) | 주소 3단계      |
| address_part_4  | VARCHAR(200) | 주소 4단계      |
| raw_response    | JSONB        | 판매점 원본 데이터  |

### 수정 DDL 핵심

```sql
ALTER TABLE lottery_stores
    ADD COLUMN IF NOT EXISTS address_part_1 VARCHAR(100) NULL,
    ADD COLUMN IF NOT EXISTS address_part_2 VARCHAR(100) NULL,
    ADD COLUMN IF NOT EXISTS address_part_3 VARCHAR(200) NULL,
    ADD COLUMN IF NOT EXISTS address_part_4 VARCHAR(200) NULL,
    ADD COLUMN IF NOT EXISTS raw_response JSONB NULL;

CREATE UNIQUE INDEX IF NOT EXISTS ux_lottery_stores_source_store_id
    ON lottery_stores (source_store_id)
    WHERE source_store_id IS NOT NULL;
```

---

## 3.3 winning_stores 수정

외부 응답의 자동/수동/반자동 원본값과 행 번호를 저장한다.

### 추가 권장 컬럼

| 컬럼명                    | 타입           | 설명               |
| ---------------------- | ------------ | ---------------- |
| external_row_no        | INTEGER      | 외부 API rnum      |
| selection_type_code    | VARCHAR(10)  | Q/M/B 원본 코드      |
| selection_type_text    | VARCHAR(30)  | 자동/수동/반자동 원본 텍스트 |
| store_name_snapshot    | VARCHAR(200) | 당첨 당시 판매점명       |
| store_address_snapshot | VARCHAR(500) | 당첨 당시 주소         |
| raw_response           | JSONB        | 원본 응답            |

### 수정 DDL 예시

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

## 4. 공통 API 규칙

## 4.1 Base URL

```text
/api/v1
```

## 4.2 인증 방식

로그인이 필요한 API는 HTTP Header에 Access Token을 전달한다.

```http
Authorization: Bearer {accessToken}
```

## 4.3 Content-Type

```http
Content-Type: application/json
```

## 4.4 공통 성공 응답 형식

```json
{
  "success": true,
  "data": {},
  "message": null
}
```

## 4.5 공통 실패 응답 형식

```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH_INVALID_TOKEN",
    "message": "유효하지 않은 인증 토큰입니다.",
    "details": {}
  }
}
```

## 4.6 페이지 응답 형식

```json
{
  "success": true,
  "data": {
    "content": [],
    "page": 0,
    "size": 20,
    "totalElements": 120,
    "totalPages": 6,
    "hasNext": true
  },
  "message": null
}
```

## 4.7 공통 에러 코드

| HTTP Status | Code                    | 설명         |
| ----------: | ----------------------- | ---------- |
|         400 | COMMON_INVALID_REQUEST  | 잘못된 요청     |
|         400 | COMMON_VALIDATION_ERROR | 입력값 검증 실패  |
|         401 | AUTH_INVALID_TOKEN      | 유효하지 않은 토큰 |
|         401 | AUTH_EXPIRED_TOKEN      | 만료된 토큰     |
|         403 | AUTH_FORBIDDEN          | 권한 없음      |
|         404 | COMMON_NOT_FOUND        | 리소스 없음     |
|         409 | COMMON_CONFLICT         | 중복 또는 충돌   |
|         500 | COMMON_INTERNAL_ERROR   | 서버 오류      |

---

# 5. Auth API

## 5.1 회원가입

### Endpoint

```http
POST /api/v1/auth/signup
```

### 인증

불필요

### Request Body

```json
{
  "email": "user@example.com",
  "password": "Password1234!",
  "nickname": "로또친구",
  "termsAgreed": true,
  "privacyAgreed": true,
  "locationAgreed": false,
  "pushAgreed": false
}
```

### Validation

| 필드             | 규칙                      |
| -------------- | ----------------------- |
| email          | 이메일 형식, 필수              |
| password       | 8자 이상, 영문/숫자/특수문자 조합 권장 |
| nickname       | 2~50자                   |
| termsAgreed    | true 필수                 |
| privacyAgreed  | true 필수                 |
| locationAgreed | boolean                 |
| pushAgreed     | boolean                 |

### Response

```json
{
  "success": true,
  "data": {
    "userId": 1,
    "email": "user@example.com",
    "nickname": "로또친구"
  },
  "message": "회원가입이 완료되었습니다."
}
```

### Error Codes

| Code                      | 설명         |
| ------------------------- | ---------- |
| AUTH_EMAIL_ALREADY_EXISTS | 이미 가입된 이메일 |
| COMMON_VALIDATION_ERROR   | 입력값 검증 실패  |

---

## 5.2 로그인

### Endpoint

```http
POST /api/v1/auth/login
```

### 인증

불필요

### Request Body

```json
{
  "email": "user@example.com",
  "password": "Password1234!"
}
```

### Response

```json
{
  "success": true,
  "data": {
    "accessToken": "access.token.value",
    "refreshToken": "refresh.token.value",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "user": {
      "id": 1,
      "email": "user@example.com",
      "nickname": "로또친구"
    }
  },
  "message": null
}
```

### Error Codes

| Code                     | 설명              |
| ------------------------ | --------------- |
| AUTH_INVALID_CREDENTIALS | 이메일 또는 비밀번호 불일치 |
| AUTH_WITHDRAWN_USER      | 탈퇴한 회원          |
| AUTH_SUSPENDED_USER      | 정지된 회원          |

---

## 5.3 토큰 재발급

### Endpoint

```http
POST /api/v1/auth/refresh
```

### 인증

불필요

### Request Body

```json
{
  "refreshToken": "refresh.token.value"
}
```

### Response

```json
{
  "success": true,
  "data": {
    "accessToken": "new.access.token.value",
    "refreshToken": "new.refresh.token.value",
    "tokenType": "Bearer",
    "expiresIn": 3600
  },
  "message": null
}
```

### Error Codes

| Code                       | 설명                    |
| -------------------------- | --------------------- |
| AUTH_INVALID_REFRESH_TOKEN | 유효하지 않은 Refresh Token |
| AUTH_EXPIRED_REFRESH_TOKEN | 만료된 Refresh Token     |
| AUTH_REVOKED_REFRESH_TOKEN | 폐기된 Refresh Token     |

---

## 5.4 로그아웃

### Endpoint

```http
POST /api/v1/auth/logout
```

### 인증

필요

### Request Body

```json
{
  "refreshToken": "refresh.token.value"
}
```

### Response

```json
{
  "success": true,
  "data": null,
  "message": "로그아웃되었습니다."
}
```

---

# 6. User API

## 6.1 내 정보 조회

### Endpoint

```http
GET /api/v1/users/me
```

### 인증

필요

### Response

```json
{
  "success": true,
  "data": {
    "id": 1,
    "email": "user@example.com",
    "nickname": "로또친구",
    "status": "ACTIVE",
    "locationAgreed": false,
    "pushAgreed": false,
    "createdAt": "2026-07-08T10:00:00+09:00"
  },
  "message": null
}
```

---

## 6.2 내 정보 수정

### Endpoint

```http
PATCH /api/v1/users/me
```

### 인증

필요

### Request Body

```json
{
  "nickname": "행운친구",
  "locationAgreed": true,
  "pushAgreed": true
}
```

### Response

```json
{
  "success": true,
  "data": {
    "id": 1,
    "email": "user@example.com",
    "nickname": "행운친구",
    "locationAgreed": true,
    "pushAgreed": true
  },
  "message": "내 정보가 수정되었습니다."
}
```

---

## 6.3 회원 탈퇴

### Endpoint

```http
DELETE /api/v1/users/me
```

### 인증

필요

### Request Body

```json
{
  "password": "Password1234!"
}
```

### Response

```json
{
  "success": true,
  "data": null,
  "message": "회원 탈퇴가 완료되었습니다."
}
```

---

# 7. My Lotto Number API

## 7.1 내 로또 번호 목록 조회

### Endpoint

```http
GET /api/v1/my/lotto-numbers
```

### 인증

필요

### Query Parameters

| 이름             | 타입      | 필수 | 설명                     |
| -------------- | ------- | -: | ---------------------- |
| page           | Integer |  N | 페이지 번호, 기본값 0          |
| size           | Integer |  N | 페이지 크기, 기본값 20         |
| includeDeleted | Boolean |  N | 삭제 항목 포함 여부, 기본값 false |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 10,
        "title": "매주 쓰는 번호",
        "numbers": [5, 8, 25, 31, 41, 44],
        "targetDrawNo": null,
        "repeatWeekly": true,
        "memo": "고정 번호",
        "notificationEnabled": true,
        "createdAt": "2026-07-08T10:00:00+09:00",
        "updatedAt": "2026-07-08T10:00:00+09:00"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "hasNext": false
  },
  "message": null
}
```

---

## 7.2 내 로또 번호 상세 조회

### Endpoint

```http
GET /api/v1/my/lotto-numbers/{lottoNumberId}
```

### 인증

필요

### Response

```json
{
  "success": true,
  "data": {
    "id": 10,
    "title": "매주 쓰는 번호",
    "numbers": [5, 8, 25, 31, 41, 44],
    "targetDrawNo": null,
    "repeatWeekly": true,
    "memo": "고정 번호",
    "notificationEnabled": true,
    "latestResult": {
      "drawNo": 1212,
      "matchedCount": 6,
      "bonusMatched": false,
      "rank": 1,
      "prizeAmount": 2654089032,
      "checkedAt": "2026-02-21T21:00:00+09:00"
    }
  },
  "message": null
}
```

---

## 7.3 내 로또 번호 저장

### Endpoint

```http
POST /api/v1/my/lotto-numbers
```

### 인증

필요

### Request Body

```json
{
  "title": "이번 주 번호",
  "numbers": [5, 8, 25, 31, 41, 44],
  "targetDrawNo": 1212,
  "repeatWeekly": false,
  "memo": "편의점에서 산 번호",
  "notificationEnabled": true
}
```

### Validation

| 필드                  | 규칙         |
| ------------------- | ---------- |
| title               | 필수, 1~100자 |
| numbers             | 필수, 정확히 6개 |
| numbers[]           | 1~45 정수    |
| numbers             | 중복 불가      |
| targetDrawNo        | 선택         |
| repeatWeekly        | 필수         |
| memo                | 최대 500자    |
| notificationEnabled | 필수         |

### 저장 규칙

* 서버는 번호를 오름차순으로 정렬하여 저장한다.
* `repeatWeekly = true`이면 매주 최신 회차 기준으로 당첨 여부 확인 대상이 된다.
* `repeatWeekly = false`이고 `targetDrawNo`가 있으면 해당 회차 확인 대상이 된다.

### Response

```json
{
  "success": true,
  "data": {
    "id": 10,
    "title": "이번 주 번호",
    "numbers": [5, 8, 25, 31, 41, 44],
    "targetDrawNo": 1212,
    "repeatWeekly": false,
    "memo": "편의점에서 산 번호",
    "notificationEnabled": true
  },
  "message": "로또 번호가 저장되었습니다."
}
```

### Error Codes

| Code                       | 설명         |
| -------------------------- | ---------- |
| LOTTO_NUMBER_INVALID_COUNT | 번호가 6개가 아님 |
| LOTTO_NUMBER_DUPLICATED    | 번호 중복      |
| LOTTO_NUMBER_OUT_OF_RANGE  | 번호 범위 오류   |
| LOTTO_NUMBER_NOT_FOUND     | 번호 세트 없음   |

---

## 7.4 내 로또 번호 수정

### Endpoint

```http
PATCH /api/v1/my/lotto-numbers/{lottoNumberId}
```

### 인증

필요

### Request Body

```json
{
  "title": "수정한 번호",
  "numbers": [1, 2, 3, 4, 5, 6],
  "targetDrawNo": 1213,
  "repeatWeekly": false,
  "memo": "수정 메모",
  "notificationEnabled": true
}
```

### Response

```json
{
  "success": true,
  "data": {
    "id": 10,
    "title": "수정한 번호",
    "numbers": [1, 2, 3, 4, 5, 6],
    "targetDrawNo": 1213,
    "repeatWeekly": false,
    "memo": "수정 메모",
    "notificationEnabled": true
  },
  "message": "로또 번호가 수정되었습니다."
}
```

---

## 7.5 내 로또 번호 삭제

### Endpoint

```http
DELETE /api/v1/my/lotto-numbers/{lottoNumberId}
```

### 인증

필요

### Response

```json
{
  "success": true,
  "data": null,
  "message": "로또 번호가 삭제되었습니다."
}
```

---

# 8. Draw API

## 8.1 최신 회차 당첨번호 조회

### Endpoint

```http
GET /api/v1/draws/latest
```

### 인증

불필요

### Response

```json
{
  "success": true,
  "data": {
    "drawNo": 1212,
    "drawDate": "2026-02-21",
    "drawStatus": "PRIZE_CONFIRMED",
    "numbers": [5, 8, 25, 31, 41, 44],
    "bonusNumber": 45,
    "prizes": {
      "rank1": 2654089032,
      "rank2": 67192128,
      "rank3": 1524463,
      "rank4": 50000,
      "rank5": 5000
    },
    "expiredDate": null
  },
  "message": null
}
```

---

## 8.2 특정 회차 당첨번호 조회

### Endpoint

```http
GET /api/v1/draws/{drawNo}
```

### 인증

불필요

### Response

```json
{
  "success": true,
  "data": {
    "drawNo": 1212,
    "drawDate": "2026-02-21",
    "drawStatus": "PRIZE_CONFIRMED",
    "numbers": [5, 8, 25, 31, 41, 44],
    "bonusNumber": 45,
    "prizes": {
      "rank1": 2654089032,
      "rank2": 67192128,
      "rank3": 1524463,
      "rank4": 50000,
      "rank5": 5000
    },
    "expiredDate": null
  },
  "message": null
}
```

### Error Codes

| Code               | 설명            |
| ------------------ | ------------- |
| DRAW_NOT_FOUND     | 회차 정보 없음      |
| DRAW_NOT_CONFIRMED | 아직 추첨되지 않은 회차 |

---

## 8.3 내 특정 회차 당첨 결과 조회

### Endpoint

```http
GET /api/v1/draws/{drawNo}/my-results
```

### 인증

필요

### Response

```json
{
  "success": true,
  "data": {
    "draw": {
      "drawNo": 1212,
      "drawDate": "2026-02-21",
      "drawStatus": "PRIZE_CONFIRMED",
      "numbers": [5, 8, 25, 31, 41, 44],
      "bonusNumber": 45
    },
    "results": [
      {
        "lottoNumberId": 10,
        "title": "이번 주 번호",
        "numbers": [5, 8, 25, 31, 41, 44],
        "matchedCount": 6,
        "bonusMatched": false,
        "rank": 1,
        "rankText": "1등",
        "prizeAmount": 2654089032,
        "checkedAt": "2026-02-21T20:58:00+09:00"
      }
    ]
  },
  "message": null
}
```

---

## 8.4 내 저장 번호 즉시 당첨 확인

### Endpoint

```http
POST /api/v1/draws/{drawNo}/check-my-numbers
```

### 인증

필요

### 설명

배치 실행 이후 결과가 없거나, 사용자가 직접 특정 회차 기준으로 저장 번호를 확인하고 싶을 때 사용한다.

### Response

```json
{
  "success": true,
  "data": {
    "drawNo": 1212,
    "checkedCount": 3,
    "results": [
      {
        "lottoNumberId": 10,
        "title": "이번 주 번호",
        "numbers": [5, 8, 25, 31, 41, 44],
        "matchedCount": 6,
        "bonusMatched": false,
        "rank": 1,
        "prizeAmount": 2654089032
      }
    ]
  },
  "message": "당첨 여부 확인이 완료되었습니다."
}
```

---

# 9. Store API

## 9.1 현재 위치 기준 주변 판매점 조회

### Endpoint

```http
GET /api/v1/stores/nearby
```

### 인증

불필요

### Query Parameters

| 이름     | 타입      | 필수 | 설명              |
| ------ | ------- | -: | --------------- |
| lat    | Decimal |  Y | 위도              |
| lng    | Decimal |  Y | 경도              |
| radius | Integer |  N | 반경 미터, 기본값 1000 |
| page   | Integer |  N | 페이지 번호          |
| size   | Integer |  N | 페이지 크기          |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "storeId": 100,
        "storeName": "지원물산",
        "address": "서울 노원구 공릉로 108",
        "roadAddress": null,
        "phoneNumber": "02-978-5479",
        "latitude": 37.619831,
        "longitude": 127.078092,
        "distanceMeters": 820,
        "firstWinCount": 2,
        "secondWinCount": 5,
        "lastWinDrawNo": 1212
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "hasNext": false
  },
  "message": null
}
```

---

## 9.2 지역/키워드 기반 판매점 검색

### Endpoint

```http
GET /api/v1/stores/search
```

### 인증

불필요

### Query Parameters

| 이름      | 타입      | 필수 | 설명            |
| ------- | ------- | -: | ------------- |
| keyword | String  |  Y | 지역명, 주소, 판매점명 |
| page    | Integer |  N | 페이지 번호        |
| size    | Integer |  N | 페이지 크기        |
| sort    | String  |  N | 정렬 방식         |

### sort 값

| 값               | 설명               |
| --------------- | ---------------- |
| WIN_COUNT_DESC  | 1등/2등 당첨 횟수 높은 순 |
| NAME_ASC        | 판매점명 가나다순        |
| LATEST_WIN_DESC | 최근 당첨 회차순        |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "storeId": 100,
        "storeName": "지원물산",
        "address": "서울 노원구 공릉로 108",
        "region": "서울",
        "sido": "서울",
        "sigungu": "노원구",
        "latitude": 37.619831,
        "longitude": 127.078092,
        "firstWinCount": 2,
        "secondWinCount": 5,
        "lastWinDrawNo": 1212
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "hasNext": false
  },
  "message": null
}
```

---

## 9.3 판매점 상세 조회

### Endpoint

```http
GET /api/v1/stores/{storeId}
```

### 인증

불필요

### Query Parameters

| 이름  | 타입      | 필수 | 설명        |
| --- | ------- | -: | --------- |
| lat | Decimal |  N | 거리 계산용 위도 |
| lng | Decimal |  N | 거리 계산용 경도 |

### Response

```json
{
  "success": true,
  "data": {
    "storeId": 100,
    "storeName": "지원물산",
    "address": "서울 노원구 공릉로 108",
    "roadAddress": null,
    "phoneNumber": "02-978-5479",
    "region": "서울",
    "sido": "서울",
    "sigungu": "노원구",
    "latitude": 37.619831,
    "longitude": 127.078092,
    "distanceMeters": 820,
    "firstWinCount": 2,
    "secondWinCount": 5,
    "lastWinDrawNo": 1212,
    "winningHistories": [
      {
        "drawNo": 1212,
        "rank": 1,
        "selectionType": "AUTO",
        "selectionTypeText": "자동",
        "winCount": 1
      }
    ]
  },
  "message": null
}
```

---

## 9.4 당첨 판매점 리스트 조회

### Endpoint

```http
GET /api/v1/stores/winning
```

### 인증

불필요

### Query Parameters

| 이름     | 타입      | 필수 | 설명               |
| ------ | ------- | -: | ---------------- |
| drawNo | Integer |  N | 회차 번호. 없으면 최신 회차 |
| rank   | Integer |  N | 1 또는 2           |
| region | String  |  N | 서울, 인천, 경기 등     |
| lat    | Decimal |  N | 가까운 순 정렬용 위도     |
| lng    | Decimal |  N | 가까운 순 정렬용 경도     |
| sort   | String  |  N | 정렬 방식            |
| page   | Integer |  N | 페이지 번호           |
| size   | Integer |  N | 페이지 크기           |

### sort 값

| 값            | 설명    |
| ------------ | ----- |
| RANK_ASC     | 등수순   |
| DISTANCE_ASC | 가까운 순 |
| REGION_ASC   | 지역순   |

### Response

```json
{
  "success": true,
  "data": {
    "drawNo": 1212,
    "content": [
      {
        "winningStoreId": 500,
        "storeId": 100,
        "storeName": "지원물산",
        "address": "서울 노원구 공릉로 108",
        "region": "서울",
        "rank": 1,
        "selectionType": "AUTO",
        "selectionTypeCode": "Q",
        "selectionTypeText": "자동",
        "winCount": 1,
        "latitude": 37.619831,
        "longitude": 127.078092,
        "distanceMeters": 820
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 12,
    "totalPages": 1,
    "hasNext": false
  },
  "message": null
}
```

---

# 10. User Location API

## 10.1 내 관심 위치 목록 조회

### Endpoint

```http
GET /api/v1/my/locations
```

### 인증

필요

### Response

```json
{
  "success": true,
  "data": [
    {
      "locationId": 1,
      "locationName": "집",
      "address": "서울 노원구 공릉로 108",
      "latitude": 37.619831,
      "longitude": 127.078092,
      "radiusMeters": 1000,
      "notificationEnabled": true
    }
  ],
  "message": null
}
```

---

## 10.2 관심 위치 저장

### Endpoint

```http
POST /api/v1/my/locations
```

### 인증

필요

### Request Body

```json
{
  "locationName": "집",
  "address": "서울 노원구 공릉로 108",
  "sido": "서울",
  "sigungu": "노원구",
  "eupmyeondong": "공릉동",
  "latitude": 37.619831,
  "longitude": 127.078092,
  "radiusMeters": 1000,
  "notificationEnabled": true
}
```

### Response

```json
{
  "success": true,
  "data": {
    "locationId": 1,
    "locationName": "집",
    "address": "서울 노원구 공릉로 108",
    "latitude": 37.619831,
    "longitude": 127.078092,
    "radiusMeters": 1000,
    "notificationEnabled": true
  },
  "message": "관심 위치가 저장되었습니다."
}
```

---

## 10.3 관심 위치 수정

### Endpoint

```http
PATCH /api/v1/my/locations/{locationId}
```

### 인증

필요

### Request Body

```json
{
  "locationName": "회사",
  "address": "서울 강남구 테헤란로 1",
  "latitude": 37.500000,
  "longitude": 127.030000,
  "radiusMeters": 1000,
  "notificationEnabled": true
}
```

### Response

```json
{
  "success": true,
  "data": {
    "locationId": 1,
    "locationName": "회사",
    "address": "서울 강남구 테헤란로 1",
    "latitude": 37.5,
    "longitude": 127.03,
    "radiusMeters": 1000,
    "notificationEnabled": true
  },
  "message": "관심 위치가 수정되었습니다."
}
```

---

## 10.4 관심 위치 삭제

### Endpoint

```http
DELETE /api/v1/my/locations/{locationId}
```

### 인증

필요

### Response

```json
{
  "success": true,
  "data": null,
  "message": "관심 위치가 삭제되었습니다."
}
```

---

# 11. Notification API

## 11.1 FCM 토큰 등록

### Endpoint

```http
POST /api/v1/notifications/push-token
```

### 인증

필요

### Request Body

```json
{
  "fcmToken": "fcm.token.value",
  "platform": "WEB",
  "deviceType": "MOBILE",
  "appType": "MOBILE_WEB",
  "browserName": "Chrome"
}
```

### Response

```json
{
  "success": true,
  "data": {
    "pushTokenId": 1,
    "platform": "WEB",
    "deviceType": "MOBILE",
    "appType": "MOBILE_WEB",
    "isActive": true
  },
  "message": "푸시 토큰이 등록되었습니다."
}
```

---

## 11.2 FCM 토큰 비활성화

### Endpoint

```http
DELETE /api/v1/notifications/push-token
```

### 인증

필요

### Request Body

```json
{
  "fcmToken": "fcm.token.value"
}
```

### Response

```json
{
  "success": true,
  "data": null,
  "message": "푸시 토큰이 비활성화되었습니다."
}
```

---

## 11.3 알림 설정 조회

### Endpoint

```http
GET /api/v1/notifications/settings
```

### 인증

필요

### Response

```json
{
  "success": true,
  "data": {
    "lottoResultEnabled": true,
    "latestDrawEnabled": true,
    "nearbyWinningStoreEnabled": true,
    "serviceNoticeEnabled": true
  },
  "message": null
}
```

---

## 11.4 알림 설정 수정

### Endpoint

```http
PATCH /api/v1/notifications/settings
```

### 인증

필요

### Request Body

```json
{
  "lottoResultEnabled": true,
  "latestDrawEnabled": false,
  "nearbyWinningStoreEnabled": true,
  "serviceNoticeEnabled": true
}
```

### Response

```json
{
  "success": true,
  "data": {
    "lottoResultEnabled": true,
    "latestDrawEnabled": false,
    "nearbyWinningStoreEnabled": true,
    "serviceNoticeEnabled": true
  },
  "message": "알림 설정이 변경되었습니다."
}
```

---

## 11.5 내 알림 이력 조회

### Endpoint

```http
GET /api/v1/notifications/history
```

### 인증

필요

### Query Parameters

| 이름   | 타입      | 필수 | 설명     |
| ---- | ------- | -: | ------ |
| type | String  |  N | 알림 유형  |
| page | Integer |  N | 페이지 번호 |
| size | Integer |  N | 페이지 크기 |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "notificationId": 1,
        "type": "LOTTO_RESULT",
        "title": "1212회 당첨 결과가 나왔어요",
        "body": "저장한 번호가 1등에 당첨되었습니다.",
        "drawNo": 1212,
        "sendStatus": "SUCCESS",
        "sentAt": "2026-02-21T20:59:00+09:00"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "hasNext": false
  },
  "message": null
}
```

---

# 12. Batch API / Internal API

배치 API는 외부 사용자에게 노출하지 않는다.
서버 내부 스케줄러, 관리자, 운영 도구에서만 호출할 수 있도록 보호한다.

보호 방식은 다음 중 하나를 사용한다.

* 내부망 접근 제한
* Admin JWT
* Batch Secret Header
* 서버 로컬 실행 전용

MVP에서는 `X-BATCH-SECRET` 헤더를 사용하는 방식으로 시작한다.

```http
X-BATCH-SECRET: {secret}
```

---

## 12.1 특정 회차 당첨번호 수집

### Endpoint

```http
POST /api/v1/internal/batches/draws/{drawNo}/fetch
```

### 인증

Batch Secret 필요

### 설명

동행복권 당첨번호 API를 호출하여 특정 회차 당첨번호를 저장한다.

### 처리 흐름

1. 외부 당첨번호 API 호출
2. `drawStatus` 확인
3. `lotto_draws` upsert
4. `batch_job_history` 저장
5. 응답 반환

### Response

```json
{
  "success": true,
  "data": {
    "jobName": "FETCH_LOTTO_DRAW",
    "drawNo": 1212,
    "drawStatus": "PRIZE_CONFIRMED",
    "saved": true
  },
  "message": "당첨번호 수집이 완료되었습니다."
}
```

---

## 12.2 특정 회차 당첨 판매점 수집

### Endpoint

```http
POST /api/v1/internal/batches/draws/{drawNo}/winning-stores/fetch
```

### 인증

Batch Secret 필요

### Request Body

```json
{
  "ranks": [1, 2]
}
```

### 처리 흐름

1. 1등 당첨 판매점 API 호출
2. 2등 당첨 판매점 API 호출
3. `ltShpId` 기준으로 판매점 upsert
4. `winning_stores` upsert
5. 판매점 누적 1등/2등 당첨 횟수 갱신
6. `batch_job_history` 저장

### Response

```json
{
  "success": true,
  "data": {
    "jobName": "FETCH_WINNING_STORES",
    "drawNo": 1212,
    "rank1Count": 12,
    "rank2Count": 86,
    "savedCount": 98
  },
  "message": "당첨 판매점 수집이 완료되었습니다."
}
```

---

## 12.3 사용자 당첨 결과 계산

### Endpoint

```http
POST /api/v1/internal/batches/draws/{drawNo}/check-user-results
```

### 인증

Batch Secret 필요

### 설명

특정 회차 당첨번호와 사용자 저장 번호를 비교하여 결과를 저장한다.

### 처리 조건

* `lotto_draws.draw_status = 'PRIZE_CONFIRMED'`
* 사용자 상태 `ACTIVE`
* 번호가 삭제되지 않음
* `repeat_weekly = true` 또는 `target_draw_no = drawNo`

### 처리 흐름

1. 회차 당첨번호 조회
2. 계산 대상 사용자 번호 조회
3. 번호 매칭
4. 등수 계산
5. 등수별 당첨금 매핑
6. `user_lotto_results` upsert
7. 당첨 결과 알림 대상 생성 또는 즉시 발송

### Response

```json
{
  "success": true,
  "data": {
    "jobName": "CHECK_USER_LOTTO_RESULT",
    "drawNo": 1212,
    "checkedNumberCount": 1500,
    "winnerCount": 120,
    "resultSavedCount": 1500
  },
  "message": "사용자 당첨 결과 계산이 완료되었습니다."
}
```

---

## 12.4 당첨 결과 알림 발송

### Endpoint

```http
POST /api/v1/internal/batches/draws/{drawNo}/notifications/lotto-results/send
```

### 인증

Batch Secret 필요

### 처리 조건

* 사용자 알림 설정 `lotto_result_enabled = true`
* 번호별 알림 설정 `notification_enabled = true`
* 활성 FCM 토큰 존재
* 동일 `deduplication_key` 알림 이력 없음

### Response

```json
{
  "success": true,
  "data": {
    "jobName": "SEND_LOTTO_RESULT_NOTIFICATION",
    "drawNo": 1212,
    "targetUserCount": 300,
    "successCount": 280,
    "failedCount": 20,
    "skippedCount": 0
  },
  "message": "당첨 결과 알림 발송이 완료되었습니다."
}
```

---

## 12.5 주변 당첨 판매점 알림 발송

### Endpoint

```http
POST /api/v1/internal/batches/draws/{drawNo}/notifications/nearby-winning-stores/send
```

### 인증

Batch Secret 필요

### 처리 조건

* 사용자 알림 설정 `nearby_winning_store_enabled = true`
* 관심 위치 알림 설정 `notification_enabled = true`
* 해당 회차 당첨 판매점이 관심 위치 반경 안에 존재
* 동일 `deduplication_key` 알림 이력 없음

### Response

```json
{
  "success": true,
  "data": {
    "jobName": "SEND_NEARBY_WINNING_STORE_NOTIFICATION",
    "drawNo": 1212,
    "matchedLocationCount": 45,
    "targetUserCount": 38,
    "successCount": 35,
    "failedCount": 3
  },
  "message": "주변 당첨 판매점 알림 발송이 완료되었습니다."
}
```

---

## 12.6 토요일 20:55 통합 배치 실행

### Endpoint

```http
POST /api/v1/internal/batches/weekly-lotto
```

### 인증

Batch Secret 필요

### Request Body

```json
{
  "drawNo": 1212
}
```

### 설명

매주 토요일 20:55에 실행되는 통합 배치 API다.
스케줄러는 이 API 또는 내부 Job Launcher를 호출한다.

### 처리 순서

1. `FETCH_LOTTO_DRAW`
2. `FETCH_WINNING_STORES`
3. `CHECK_USER_LOTTO_RESULT`
4. `SEND_LOTTO_RESULT_NOTIFICATION`
5. `SEND_NEARBY_WINNING_STORE_NOTIFICATION`

### drawStatus별 처리

| drawStatus      | 처리                 |
| --------------- | ------------------ |
| PRIZE_CONFIRMED | 전체 배치 진행           |
| NOT_DRAWN       | 당첨번호 저장 후 후속 배치 중단 |

### Response

```json
{
  "success": true,
  "data": {
    "drawNo": 1212,
    "drawStatus": "PRIZE_CONFIRMED",
    "steps": [
      {
        "jobName": "FETCH_LOTTO_DRAW",
        "status": "SUCCESS"
      },
      {
        "jobName": "FETCH_WINNING_STORES",
        "status": "SUCCESS"
      },
      {
        "jobName": "CHECK_USER_LOTTO_RESULT",
        "status": "SUCCESS"
      },
      {
        "jobName": "SEND_LOTTO_RESULT_NOTIFICATION",
        "status": "SUCCESS"
      },
      {
        "jobName": "SEND_NEARBY_WINNING_STORE_NOTIFICATION",
        "status": "SUCCESS"
      }
    ]
  },
  "message": "주간 로또 배치가 완료되었습니다."
}
```

---

# 13. Batch 스케줄 정책

## 13.1 기본 스케줄

매주 토요일 20:55에 배치를 실행한다.

```text
매주 토요일 20:55
```

Spring Scheduler Cron 예시:

```text
0 55 20 ? * SAT
```

## 13.2 배치 재시도 전략

20:55 실행 시 `drawStatus = NOT_DRAWN`이거나 외부 API 호출에 실패하면 다음 방식으로 재시도한다.

* 21:00 재시도
* 21:05 재시도
* 21:10 재시도

최대 재시도 후에도 실패하면 `batch_job_history`에 `FAILED`로 기록한다.

## 13.3 배치 중복 방지

MVP에서는 PostgreSQL의 `batch_job_history`를 사용한다.

동일 회차, 동일 Job이 이미 `SUCCESS`이면 재실행하지 않는다.

---

# 14. Admin / Monitoring API

운영 중 배치 상태 확인을 위해 관리자용 API를 둔다.

## 14.1 배치 실행 이력 조회

### Endpoint

```http
GET /api/v1/admin/batches/history
```

### 인증

Admin 필요

### Query Parameters

| 이름      | 타입      | 필수 | 설명                       |
| ------- | ------- | -: | ------------------------ |
| jobName | String  |  N | 배치명                      |
| drawNo  | Integer |  N | 회차                       |
| status  | String  |  N | RUNNING, SUCCESS, FAILED |
| page    | Integer |  N | 페이지 번호                   |
| size    | Integer |  N | 페이지 크기                   |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "batchJobHistoryId": 1,
        "jobName": "FETCH_LOTTO_DRAW",
        "drawNo": 1212,
        "status": "SUCCESS",
        "startedAt": "2026-02-21T20:55:00+09:00",
        "finishedAt": "2026-02-21T20:55:02+09:00",
        "errorMessage": null
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "hasNext": false
  },
  "message": null
}
```

---

## 14.2 배치 수동 재실행

### Endpoint

```http
POST /api/v1/admin/batches/draws/{drawNo}/rerun
```

### 인증

Admin 필요

### Request Body

```json
{
  "jobNames": [
    "FETCH_LOTTO_DRAW",
    "FETCH_WINNING_STORES",
    "CHECK_USER_LOTTO_RESULT"
  ],
  "force": false
}
```

### force 값

| 값     | 설명                 |
| ----- | ------------------ |
| false | 성공 이력이 있는 Job은 건너뜀 |
| true  | 성공 이력이 있어도 재실행     |

### Response

```json
{
  "success": true,
  "data": {
    "drawNo": 1212,
    "requestedJobs": [
      "FETCH_LOTTO_DRAW",
      "FETCH_WINNING_STORES",
      "CHECK_USER_LOTTO_RESULT"
    ],
    "accepted": true
  },
  "message": "배치 재실행 요청이 접수되었습니다."
}
```

---

# 15. 로또 당첨 결과 계산 상세

## 15.1 계산 입력값

### 당첨번호

```json
{
  "numbers": [5, 8, 25, 31, 41, 44],
  "bonusNumber": 45
}
```

### 사용자 번호

```json
{
  "numbers": [5, 8, 25, 31, 41, 44]
}
```

## 15.2 등수 계산 기준

| 등수 | 조건                     | prizeAmount |
| -: | ---------------------- | ----------: |
| 1등 | 당첨번호 6개 일치             |   prize_1st |
| 2등 | 당첨번호 5개 일치 + 보너스 번호 일치 |   prize_2nd |
| 3등 | 당첨번호 5개 일치             |   prize_3rd |
| 4등 | 당첨번호 4개 일치             |   prize_4th |
| 5등 | 당첨번호 3개 일치             |   prize_5th |
| 낙첨 | 그 외                    |           0 |

## 15.3 결과 저장 예시

```json
{
  "userId": 1,
  "userLottoNumberId": 10,
  "drawNo": 1212,
  "matchedCount": 6,
  "bonusMatched": false,
  "resultRank": 1,
  "prizeAmount": 2654089032
}
```

---

# 16. 알림 메시지 정책

## 16.1 내 번호 당첨 결과 알림

### 1~5등 당첨

```text
1212회 로또 당첨 결과가 나왔어요.
저장한 번호 ‘이번 주 번호’가 1등에 당첨되었습니다.
```

### 낙첨 포함 알림을 켠 경우

```text
1212회 로또 결과를 확인했어요.
저장한 번호 ‘이번 주 번호’는 이번 회차에 당첨되지 않았습니다.
```

MVP에서는 당첨된 번호를 우선 알림 대상으로 한다.
낙첨 결과는 앱 내 조회 화면에서 확인할 수 있게 한다.

---

## 16.2 최신 회차 당첨번호 알림

```text
1212회 로또 당첨번호가 공개됐어요.
5, 8, 25, 31, 41, 44 + 보너스 45
```

---

## 16.3 주변 당첨 판매점 알림

```text
저장 위치 ‘집’ 근처에 당첨 판매점이 있어요.
1212회 1등 당첨 판매점 ‘지원물산’이 820m 안에 있습니다.
```

---

# 17. API별 인증 요약

| API                                   | 인증 필요        |
| ------------------------------------- | ------------ |
| POST /auth/signup                     | N            |
| POST /auth/login                      | N            |
| POST /auth/refresh                    | N            |
| POST /auth/logout                     | Y            |
| GET /users/me                         | Y            |
| PATCH /users/me                       | Y            |
| DELETE /users/me                      | Y            |
| GET /my/lotto-numbers                 | Y            |
| POST /my/lotto-numbers                | Y            |
| PATCH /my/lotto-numbers/{id}          | Y            |
| DELETE /my/lotto-numbers/{id}         | Y            |
| GET /draws/latest                     | N            |
| GET /draws/{drawNo}                   | N            |
| GET /draws/{drawNo}/my-results        | Y            |
| POST /draws/{drawNo}/check-my-numbers | Y            |
| GET /stores/nearby                    | N            |
| GET /stores/search                    | N            |
| GET /stores/{storeId}                 | N            |
| GET /stores/winning                   | N            |
| GET /my/locations                     | Y            |
| POST /my/locations                    | Y            |
| PATCH /my/locations/{id}              | Y            |
| DELETE /my/locations/{id}             | Y            |
| POST /notifications/push-token        | Y            |
| DELETE /notifications/push-token      | Y            |
| GET /notifications/settings           | Y            |
| PATCH /notifications/settings         | Y            |
| GET /notifications/history            | Y            |
| POST /internal/batches/**             | Batch Secret |
| GET /admin/**                         | Admin        |
| POST /admin/**                        | Admin        |

---

# 18. 주요 비즈니스 에러 코드

## 18.1 Auth

| Code                       | 설명                    |
| -------------------------- | --------------------- |
| AUTH_EMAIL_ALREADY_EXISTS  | 이미 가입된 이메일            |
| AUTH_INVALID_CREDENTIALS   | 로그인 정보 불일치            |
| AUTH_INVALID_TOKEN         | 유효하지 않은 Access Token  |
| AUTH_EXPIRED_TOKEN         | 만료된 Access Token      |
| AUTH_INVALID_REFRESH_TOKEN | 유효하지 않은 Refresh Token |
| AUTH_EXPIRED_REFRESH_TOKEN | 만료된 Refresh Token     |
| AUTH_REVOKED_REFRESH_TOKEN | 폐기된 Refresh Token     |
| AUTH_WITHDRAWN_USER        | 탈퇴 회원                 |
| AUTH_SUSPENDED_USER        | 정지 회원                 |

## 18.2 Lotto Number

| Code                       | 설명            |
| -------------------------- | ------------- |
| LOTTO_NUMBER_NOT_FOUND     | 저장 번호 없음      |
| LOTTO_NUMBER_INVALID_COUNT | 번호 개수 오류      |
| LOTTO_NUMBER_DUPLICATED    | 번호 중복         |
| LOTTO_NUMBER_OUT_OF_RANGE  | 번호 범위 오류      |
| LOTTO_NUMBER_ACCESS_DENIED | 다른 사용자의 번호 접근 |

## 18.3 Draw

| Code                     | 설명                |
| ------------------------ | ----------------- |
| DRAW_NOT_FOUND           | 회차 정보 없음          |
| DRAW_NOT_CONFIRMED       | 추첨 전 회차           |
| DRAW_EXTERNAL_API_FAILED | 당첨번호 외부 API 호출 실패 |
| DRAW_ALREADY_EXISTS      | 이미 저장된 회차         |

## 18.4 Store

| Code                      | 설명                  |
| ------------------------- | ------------------- |
| STORE_NOT_FOUND           | 판매점 없음              |
| STORE_INVALID_LOCATION    | 좌표값 오류              |
| WINNING_STORE_NOT_FOUND   | 당첨 판매점 정보 없음        |
| STORE_EXTERNAL_API_FAILED | 당첨 판매점 외부 API 호출 실패 |

## 18.5 Notification

| Code                         | 설명        |
| ---------------------------- | --------- |
| NOTIFICATION_TOKEN_NOT_FOUND | 푸시 토큰 없음  |
| NOTIFICATION_SEND_FAILED     | 알림 발송 실패  |
| NOTIFICATION_DUPLICATED      | 이미 발송된 알림 |

## 18.6 Batch

| Code                  | 설명              |
| --------------------- | --------------- |
| BATCH_ALREADY_SUCCESS | 이미 성공한 배치       |
| BATCH_RUNNING         | 실행 중인 배치        |
| BATCH_FAILED          | 배치 실패           |
| BATCH_INVALID_SECRET  | Batch Secret 오류 |

---

# 19. MVP 1차 API 구현 범위

MVP 1차에서 우선 구현할 API는 다음과 같다.

## Auth

* POST /api/v1/auth/signup
* POST /api/v1/auth/login
* POST /api/v1/auth/refresh
* POST /api/v1/auth/logout

## User

* GET /api/v1/users/me
* PATCH /api/v1/users/me
* DELETE /api/v1/users/me

## Lotto Number

* GET /api/v1/my/lotto-numbers
* GET /api/v1/my/lotto-numbers/{lottoNumberId}
* POST /api/v1/my/lotto-numbers
* PATCH /api/v1/my/lotto-numbers/{lottoNumberId}
* DELETE /api/v1/my/lotto-numbers/{lottoNumberId}

## Draw

* GET /api/v1/draws/latest
* GET /api/v1/draws/{drawNo}
* GET /api/v1/draws/{drawNo}/my-results
* POST /api/v1/draws/{drawNo}/check-my-numbers

## Notification

* POST /api/v1/notifications/push-token
* DELETE /api/v1/notifications/push-token
* GET /api/v1/notifications/settings
* PATCH /api/v1/notifications/settings

## Batch

* POST /api/v1/internal/batches/draws/{drawNo}/fetch
* POST /api/v1/internal/batches/draws/{drawNo}/check-user-results
* POST /api/v1/internal/batches/draws/{drawNo}/notifications/lotto-results/send
* POST /api/v1/internal/batches/weekly-lotto

---

# 20. MVP 2차 API 구현 범위

* GET /api/v1/stores/nearby
* GET /api/v1/stores/search
* GET /api/v1/stores/{storeId}

---

# 21. MVP 3차 API 구현 범위

* GET /api/v1/stores/winning
* GET /api/v1/my/locations
* POST /api/v1/my/locations
* PATCH /api/v1/my/locations/{locationId}
* DELETE /api/v1/my/locations/{locationId}
* POST /api/v1/internal/batches/draws/{drawNo}/winning-stores/fetch
* POST /api/v1/internal/batches/draws/{drawNo}/notifications/nearby-winning-stores/send

---

# 22. MVP 4차 API 구현 범위

QR/텍스트 기반 번호 입력 보조 기능은 별도 API로 추가한다.

예상 API:

```http
POST /api/v1/my/lotto-numbers/parse-text
POST /api/v1/my/lotto-numbers/scan
```

텍스트 파싱은 서버에서 처리 가능하다.
QR/OCR 스캔은 프론트 또는 앱 레이어에서 인식한 결과를 서버에 전달하고, 서버는 번호 유효성 검증과 저장을 담당하는 방식이 좋다.
