# API 초안

- 원문: [백엔드 API 상세 명세서 v0.1](<archive/프로젝트 설계서/백엔드 API 상세 명세서.md>)
- **[변경]** 은 확정된 결정에 따라 원문과 달라진 곳, **[제안 P번호]** 는 확인이 필요한 곳이다. 내용은 [decisions.md](decisions.md)에 있다.
- 1차 API는 요청과 응답까지, 이후 단계는 목록만 적었다. 구현한 뒤에는 springdoc이 만드는 OpenAPI 명세가 기준이고, 프론트엔드 타입도 거기서 자동 생성한다.

## 공통 규칙

* 기본 경로는 `/api/v1`이다. 아래 표에서는 생략했다.
* 프론트엔드는 환경변수로 받은 API 주소를 앞에 붙여 호출한다.
* 엔티티를 그대로 반환하지 않고 DTO를 사용한다.
* 본인 데이터인지는 서비스 계층에서 항상 확인한다.

### 인증

**[변경]** 로그인, 토큰 재발급, 로그아웃은 프론트엔드가 Supabase Auth로 직접 처리한다. 백엔드는 토큰을 발급하지 않고 검증만 한다.

```http
Authorization: Bearer {Supabase access token}
```

1. Supabase의 공개키(JWKS)로 서명을 확인하고, 발급자와 만료 시각을 확인한다.
2. 토큰의 `sub`를 회원 ID로 사용한다.
3. `members`에서 상태가 `ACTIVE`인지 확인한다. 탈퇴하거나 정지된 회원도 토큰이 만료되기 전까지는 서명이 유효하기 때문이다.

### 응답 형식

성공:

```json
{
  "success": true,
  "data": {},
  "message": null
}
```

실패:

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

목록의 `data`:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 120,
  "totalPages": 6,
  "hasNext": true
}
```

---

## 전체 목록

| 메서드 | 경로 | 설명 | 인증 | 단계 |
|---|---|---|---|---|
| GET | `/draws` | 회차 목록 **[변경]** | 불필요 | 1차 |
| GET | `/draws/latest` | 최신 회차 당첨번호 | 불필요 | 1차 |
| GET | `/draws/upcoming` | 앞으로 추첨할 회차 **[변경]** | 불필요 | 1차 |
| GET | `/draws/{drawNo}` | 특정 회차 당첨번호 | 불필요 | 1차 |
| GET | `/draws/{drawNo}/my-results` | 내 특정 회차 당첨 결과 | 필요 | 1차 |
| GET | `/my/lotto-results/draws` | 내 결과가 있는 회차 **[변경]** | 필요 | 1차 |
| POST | `/members` | 회원 정보 등록 **[변경]** | 토큰만 | 1차 |
| GET | `/members/me` | 내 정보 조회 **[변경]** | 필요 | 1차 |
| PATCH | `/members/me` | 내 정보 수정 **[변경]** | 필요 | 1차 |
| DELETE | `/members/me` | 회원 탈퇴 **[변경]** | 필요 | 1차 |
| GET | `/my/lotto-numbers` | 내 번호 목록 | 필요 | 1차 |
| GET | `/my/lotto-numbers/{lottoNumberId}` | 내 번호 상세 | 필요 | 1차 |
| GET | `/my/lotto-numbers/{lottoNumberId}/results` | 번호 하나의 회차별 결과 **[변경]** | 필요 | 1차 |
| POST | `/my/lotto-numbers` | 내 번호 저장 | 필요 | 1차 |
| PATCH | `/my/lotto-numbers/{lottoNumberId}` | 내 번호 수정 | 필요 | 1차 |
| DELETE | `/my/lotto-numbers/{lottoNumberId}` | 내 번호 삭제 | 필요 | 1차 |
| POST | `/internal/batches/weekly-lotto` | 주간 통합 배치 | Batch Secret | 1차 |
| POST | `/internal/batches/draws/{drawNo}/fetch` | 당첨번호 수집 | Batch Secret | 1차 |
| POST | `/internal/batches/draws/{drawNo}/check-user-results` | 전체 당첨 결과 계산 | Batch Secret | 1차 |
| GET | `/stores/nearby` | 주변 판매점 | 불필요 | 2차 |
| GET | `/stores/search` | 지역/키워드 검색 | 불필요 | 2차 |
| GET | `/stores/{storeId}` | 판매점 상세 | 불필요 | 2차 |
| POST | `/internal/batches/draws/{drawNo}/winning-stores/fetch` | 당첨 판매점 수집 | Batch Secret | 2차 **[변경]** |
| GET | `/stores/winning` | 회차별 당첨 판매점 목록 | 불필요 | 1차 **[변경]** |
| GET | `/my/locations` | 관심 위치 목록 | 필요 | 3차 |
| POST | `/my/locations` | 관심 위치 저장 | 필요 | 3차 |
| PATCH | `/my/locations/{locationId}` | 관심 위치 수정 | 필요 | 3차 |
| DELETE | `/my/locations/{locationId}` | 관심 위치 삭제 | 필요 | 3차 |
| POST | `/internal/batches/draws/{drawNo}/notifications/nearby-winning-stores/send` | 주변 당첨 판매점 알림 발송 | Batch Secret | 3차 |
| POST | `/notifications/push-token` | FCM 토큰 등록 | 필요 | 푸시 도입 시점 **[변경]** |
| DELETE | `/notifications/push-token` | FCM 토큰 비활성화 | 필요 | 푸시 도입 시점 **[변경]** |
| GET | `/notifications/settings` | 알림 설정 조회 | 필요 | 푸시 도입 시점 **[변경]** |
| PATCH | `/notifications/settings` | 알림 설정 수정 | 필요 | 푸시 도입 시점 **[변경]** |
| GET | `/notifications/history` | 내 알림 이력 | 필요 | 푸시 도입 시점 **[변경]** |
| POST | `/internal/batches/draws/{drawNo}/notifications/lotto-results/send` | 당첨 결과 알림 발송 | Batch Secret | 푸시 도입 시점 **[변경]** |
| POST | `/my/lotto-numbers/parse-text` | 텍스트 번호 파싱 | 필요 | 4차 |
| POST | `/my/lotto-numbers/scan` | 로또 용지의 QR로 번호 저장 **[변경]** | 필요 | 3차보다 먼저 **[변경]** |
| GET | `/admin/batches/history` | 배치 실행 이력 | Admin | 관리자 기능 도입 시점 |
| POST | `/admin/batches/draws/{drawNo}/rerun` | 배치 수동 재실행 | Admin | 관리자 기능 도입 시점 |

**[변경]** `/auth/signup`, `/auth/login`, `/auth/refresh`, `/auth/logout`은 Supabase Auth가 대신하므로 없앴다.

이후 단계 API의 요청과 응답은 원문 9~11장, 14장에 있고, 해당 단계에서 새 문서로 옮긴다.

---

# 1차 API 상세

아래 응답 예시는 `data` 부분만 적었다.

## 당첨번호

### GET /draws/latest

추첨이 끝난(`PRIZE_CONFIRMED`) 회차 중 가장 최근 회차를 반환한다. 로그인 없이 만드는 첫 기능이다.

```json
{
  "drawNo": 1212,
  "drawDate": "2026-02-21",
  "drawStatus": "PRIZE_CONFIRMED",
  "numbers": [5, 8, 25, 31, 41, 44],
  "bonusNumber": 45,
  "prizes": {
    "rank1": 2654089032,
    "rank2": 67192128,
    "rank3": 1524463
  },
  "winnerCounts": {
    "rank1": 12,
    "rank2": 79,
    "rank3": 3482
  },
  "hasWinningStores": true,
  "expiredDate": null
}
```

저장된 확정 회차가 하나도 없으면 `DRAW_NOT_FOUND`를 반환한다.

**[변경]** `prizes`와 `winnerCounts`는 1~3등만 돌려준다. `winnerCounts`는 등수별 당첨자 수다. `expiredDate`는 회차 결과 API에 없어 `null`일 수 있다.

**[변경]** `hasWinningStores`는 저장된 당첨점이 있는지를 뜻한다. 화면은 이 값이 `true`일 때만 당첨점 탭을 보여준다.

### GET /draws/upcoming

**[변경]** 번호를 저장할 때 고를 수 있는 회차를 보여주려고 추가했다. 아직 추첨하지 않은 5개 회차를 가까운 순서로 돌려준다. 토요일 20시 35분이 지나면 다음 회차로 넘어간다.

```json
[
  { "drawNo": 1257, "drawDate": "2027-01-02" },
  { "drawNo": 1258, "drawDate": "2027-01-09" }
]
```

### GET /draws

**[변경]** 회차 화면에서 최신 회차와 지난 회차를 함께 보여주려고 추가했다. 추첨이 끝난 회차를 최신 회차부터 돌려준다. `content`의 항목은 `/draws/latest`와 같다.

| 파라미터 | 기본값 | 범위 |
|---|--:|---|
| page | 0 | 0 이상 |
| size | 20 | 1~100 |

저장된 회차가 없으면 빈 목록을 돌려준다. 범위를 벗어난 값은 `COMMON_VALIDATION_ERROR`를 반환한다.

### GET /draws/{drawNo}

응답 형식은 `/draws/latest`와 같다.

**[변경]** 추첨 전 회차도 에러가 아니라 정상 응답으로 돌려주고, `drawStatus`에 `NOT_DRAWN`을 담는다. 이때 `numbers`, `bonusNumber`, `prizes`, `winnerCounts`는 `null`이다. 화면은 `drawStatus`를 보고 번호와 당첨금 대신 아직 추첨 전이라고 보여준다.

**[변경]** 1차에는 262회부터 저장한다. 저장되지 않은 회차는 `DRAW_NOT_FOUND`를 반환한다. 추첨은 끝났지만 결과를 아직 저장하지 못한 회차도 같다.

| 코드 | 설명 |
|---|---|
| DRAW_NOT_FOUND | 회차 정보 없음 |
| COMMON_VALIDATION_ERROR | 회차 번호가 1보다 작음 **[변경]** |

### GET /stores/winning

한 회차의 1등과 2등 당첨점을 등수 순서로 모두 돌려준다. 로그인 없이 볼 수 있다.

| 파라미터 | 필수 | 설명 |
|---|:-:|---|
| drawNo | Y | 회차 번호. 1 이상 |

```json
[
  {
    "storeId": 138,
    "rank": 1,
    "storeName": "부엉이로또명당",
    "address": "경기 광주시 경충대로 2149",
    "region": "경기",
    "online": false,
    "wins": [{ "selectionType": "MANUAL", "count": 5 }]
  }
]
```

* 같은 등수의 같은 판매점은 구매 방식이 달라도 한 줄로 합치고, 방식별 건수를 `wins`에 담는다.
* `selectionType`은 `AUTO`, `MANUAL`, `SEMI_AUTO`, `UNKNOWN`이다. 동행복권이 구매 방식을 알려주지 않으면 `UNKNOWN`이다. 1200회의 2등이 그렇다.
* `online`이 `true`면 인터넷 판매다. 등수별로 맨 뒤에 온다.
* 저장된 당첨점이 없으면 빈 목록을 돌려준다.

**[변경]** 원문의 등수, 지역, 정렬, 페이지 파라미터는 없앴다. 한 회차에 100곳 안팎이라 한 번에 받아 화면에서 거른다. 거리와 좌표는 3차에서 추가한다.

### GET /draws/{drawNo}/my-results **[변경]**

```json
{
  "drawNo": 1256,
  "drawDate": "2026-12-26",
  "numbers": [9, 10, 15, 21, 23, 40],
  "bonusNumber": 28,
  "results": [
    {
      "lottoNumberId": 10,
      "title": "매주 쓰는 번호",
      "result": {
        "drawNo": 1256,
        "drawDate": "2026-12-26",
        "numbers": [9, 10, 15, 21, 23, 28],
        "matchedNumbers": [9, 10, 15, 21, 23, 28],
        "matchedCount": 5,
        "bonusMatched": true,
        "rank": 2,
        "prizeAmount": 66169316
      }
    }
  ]
}
```

* `result.numbers`는 계산할 때의 번호다. 나중에 번호를 고쳐도 바뀌지 않는다.
* `matchedNumbers`에 보너스 번호는 2등일 때만 넣는다. `matchedCount`는 보너스 번호를 세지 않는다.
* 낙첨이면 `rank`는 `null`, `prizeAmount`는 0이다. 당첨금은 세금을 떼기 전 금액이다.
* 높은 등수, 많이 맞은 번호 순서로 돌려준다. 삭제한 번호의 결과는 뺀다.
* 저장되지 않은 회차면 `DRAW_NOT_FOUND`를 반환한다.

원문의 `POST /draws/{drawNo}/check-my-numbers`(즉시 확인)는 만들지 않는다. 당첨번호를 저장한 직후 서버가 모두 계산한다.

### GET /my/lotto-results/draws **[변경]**

내 결과가 있는 회차를 최신 회차부터 모두 돌려준다.

```json
[
  { "drawNo": 1256, "drawDate": "2026-12-26", "checkedCount": 3, "wonCount": 1 }
]
```

---

## 회원

### POST /members **[변경]**

Supabase에서 가입한 뒤 닉네임과 동의 내역을 저장한다. 회원 정보가 아직 없는 상태에서 부르므로 유효한 토큰만 있으면 된다. 회원 ID는 요청에서 받지 않고 토큰에서 읽는다. 이메일은 저장하지 않는다.

```json
{
  "nickname": "로또친구",
  "termsAgreed": true,
  "privacyAgreed": true
}
```

| 필드 | 규칙 |
|---|---|
| nickname | 2~50자 |
| termsAgreed | true 필수 |
| privacyAgreed | true 필수 |

위치 기반 서비스 동의와 푸시 알림 동의는 해당 기능을 만들 때 추가한다.

이미 등록된 회원이면 `MEMBER_ALREADY_EXISTS`를 반환한다.

### GET /members/me

```json
{
  "id": "3f2b8c1e-5d4a-4c7b-9e21-6a0f5b7d8c90",
  "email": "user@example.com",
  "nickname": "로또친구",
  "status": "ACTIVE",
  "createdAt": "2026-07-08T10:00:00+09:00"
}
```

**[변경]** `email`은 DB에 없고 토큰에서 읽어 돌려준다.

**[변경]** Supabase 계정은 있지만 회원 정보가 없으면 `MEMBER_NOT_REGISTERED`를 반환한다. 화면은 이 코드를 받으면 "가입 마무리"로 보낸다.

### PATCH /members/me

```json
{
  "nickname": "행운친구"
}
```

수정된 회원 정보를 반환한다. 닉네임은 앞뒤 공백을 빼고 2자 이상 50자 이하여야 한다.

### DELETE /members/me

회원 상태를 `WITHDRAWN`으로 바꾸고 탈퇴 시각을 기록한다.

**[변경]** 원문은 요청에 비밀번호를 받아 확인하지만, 비밀번호는 Supabase만 알고 있으므로 받지 않는다. 화면에서 다시 로그인해 본인을 확인한 뒤 이 API를 부른다. 백엔드는 `members`를 탈퇴 처리하고 Supabase 계정을 삭제한다. 계정 삭제에 쓰는 관리자 키는 서버 환경변수로만 둔다.

**[변경]** Supabase 계정을 삭제하지 못하면 탈퇴 처리도 취소하고 `AUTH_EXTERNAL_API_FAILED`를 반환한다. 계정이 이미 없으면 삭제된 것으로 보고 탈퇴 처리한다.

---

## 내 로또 번호

### GET /my/lotto-numbers

| 파라미터 | 타입 | 필수 | 설명 |
|---|---|:-:|---|
| page | Integer | N | 페이지 번호, 기본값 0 |
| size | Integer | N | 페이지 크기, 기본값 20 |
| includeDeleted | Boolean | N | 삭제 항목 포함 여부, 기본값 false |

`content` 항목:

```json
{
  "id": 10,
  "title": "매주 쓰는 번호",
  "numbers": [5, 8, 25, 31, 41, 44],
  "targetDrawNo": null,
  "repeatWeekly": true,
  "memo": "고정 번호",
  "createdAt": "2026-07-08T10:00:00+09:00",
  "updatedAt": "2026-07-08T10:00:00+09:00"
}
```

### GET /my/lotto-numbers/{lottoNumberId}

```json
{
  "id": 10,
  "title": "매주 쓰는 번호",
  "numbers": [5, 8, 25, 31, 41, 44],
  "targetDrawNo": null,
  "repeatWeekly": true,
  "memo": "고정 번호",
  "latestResult": {
    "drawNo": 1212,
    "rank": 1,
    "prizeAmount": 2654089032
  }
}
```

**[변경]** 저장한 번호 하나는 목록과 상세에서 같은 형식으로 돌려준다. 위 필드에 추첨일 `targetDrawDate`와 추첨이 끝났는지를 나타내는 `drawn`을 더했다. `latestResult`는 지금 번호의 가장 최근 결과다. 아직 확인한 회차가 없거나, 그 뒤에 번호 6개를 고쳤으면 `null`이다. 낙첨이면 `rank`가 `null`이다.

**[변경]** 목록은 매주 확인하는 번호, 추첨이 가까운 번호, 추첨이 끝난 번호 순서다. `size`는 최대 100이다. `includeDeleted`는 쓰는 화면이 없어 만들지 않았다.

### GET /my/lotto-numbers/{lottoNumberId}/results **[변경]**

번호 하나의 결과를 최신 회차부터 페이지로 돌려준다. `size`는 기본 10, 최대 100이다. `content` 항목은 `GET /draws/{drawNo}/my-results`의 `result`와 같다.

### POST /my/lotto-numbers

```json
{
  "title": "이번 주 번호",
  "numbers": [5, 8, 25, 31, 41, 44],
  "targetDrawNo": 1212,
  "repeatWeekly": false,
  "memo": "편의점에서 산 번호"
}
```

| 필드 | 규칙 |
|---|---|
| title | 필수, 1~100자 |
| numbers | 필수, 정확히 6개, 1~45 정수, 중복 불가 |
| targetDrawNo | `repeatWeekly`가 false면 필수이고 `/draws/upcoming`에 있는 회차여야 한다. true면 무시하고 비워 둔다 **[변경]** |
| repeatWeekly | 필수 |
| memo | 최대 500자 |

**[변경]** 번호별 알림 여부(`notificationEnabled`)는 푸시를 도입할 때 추가한다.

**[변경]** 매주 확인하는 번호와 아직 추첨하지 않은 회차의 번호를 합쳐 100개까지 저장할 수 있다. 넘으면 `LOTTO_NUMBER_LIMIT_EXCEEDED`를 반환한다.

서버는 번호를 오름차순으로 정렬해 저장하고, 저장된 번호 세트를 반환한다.

### PATCH /my/lotto-numbers/{lottoNumberId}

요청 본문과 규칙은 저장과 같다. 수정된 번호 세트를 반환한다. 추첨이 끝난 번호도 `targetDrawNo`를 그대로 보내면 고칠 수 있다. **[변경]**

### DELETE /my/lotto-numbers/{lottoNumberId}

`deleted_at`만 기록하고 데이터는 남긴다.

---

## 내부 배치

외부 사용자에게 노출하지 않는다. `X-BATCH-SECRET` 헤더를 확인한다. 스케줄러는 이 API를 거치지 않고 서비스를 직접 호출하며, 이 API는 수동 실행용이다.

| API | 하는 일 |
|---|---|
| `POST /internal/batches/weekly-lotto` | 본문 `{"drawNo": 1212}`. 당첨번호 수집 → 상태 확인 → 결과 계산 |
| `POST /internal/batches/draws/{drawNo}/fetch` | 당첨번호를 수집해 `lotto_draws`에 저장 |
| `POST /internal/batches/draws/{drawNo}/check-user-results` | 확정된 회차의 전체 회원 결과 계산 |

`weekly-lotto` 응답 예시. 1차에서 빠진 판매점과 알림 단계는 뺐다. **[변경]**

```json
{
  "drawNo": 1212,
  "drawStatus": "PRIZE_CONFIRMED",
  "steps": [
    { "jobName": "FETCH_LOTTO_DRAW", "status": "SUCCESS" },
    { "jobName": "CHECK_USER_LOTTO_RESULT", "status": "SUCCESS" }
  ]
}
```

---

# 2차 API 상세

모두 로그인 없이 볼 수 있다. 원문은 [예전 API 명세서](<archive/프로젝트 설계서/백엔드 API 상세 명세서.md>) 9장에 있다.

* 주변과 검색은 지금 로또를 파는 판매점만 돌려준다. 인터넷 판매와 판매가 끝난 판매점은 뺀다.
* 당첨 횟수는 저장된 회차에서 조회할 때마다 센다. 원문의 `roadAddress`, `sido`, `sigungu`는 `address`에 들어 있어 뺐다. **[변경]**

### GET /stores/nearby

| 파라미터 | 필수 | 설명 |
|---|:-:|---|
| lat | Y | 위도 |
| lng | Y | 경도 |
| radius | N | 반경(m). 100~10000, 기본값 1000 |

```json
[
  {
    "storeId": 65,
    "storeName": "스파",
    "address": "서울 노원구 동일로 1493 주공10단지종합상가111",
    "latitude": 37.661671,
    "longitude": 127.05789,
    "distanceMeters": 120,
    "firstWinCount": 11,
    "secondWinCount": 49,
    "lastWinDrawNo": 1255
  }
]
```

* 반경 안의 판매점을 가까운 순서로 모두 돌려준다. 지도에 마커를 모두 찍어야 하므로 원문의 페이지 파라미터는 없앴다. 서울 시청에서 10km면 947곳, 약 180KB다. **[변경]**
* 당첨된 적이 없으면 횟수는 0이고 `lastWinDrawNo`는 `null`이다.
* 당첨 횟수 필터와 마커 종류는 화면에서 이 값으로 정한다.

### GET /stores/search

| 파라미터 | 필수 | 설명 |
|---|:-:|---|
| keyword | Y | 지역명, 주소, 판매점명. 1~50자 |
| page | N | 페이지 번호, 기본값 0 |
| size | N | 페이지 크기. 1~100, 기본값 20 |

목록 응답 형식이고 항목은 `/stores/nearby`와 같다. `distanceMeters`는 항상 `null`이다.

* 띄어 쓴 단어가 모두 이름, 주소, 읍/면/동 중 어딘가에 있는 판매점을 찾는다. 영문은 대소문자를 구분하지 않는다. **[변경]**
* 주소는 시/도를 줄여 적으므로 "경기도"는 "경기", "서울특별시"는 "서울"로 바꿔 찾는다. "광주시"는 경기도에도 있어 바꾸지 않는다. **[변경]**
* 1등이 많은 순서, 2등이 많은 순서, 이름 순서로 정렬한다. 원문의 `sort`는 쓰는 화면이 없어 만들지 않았다. **[변경]**

### GET /stores/{storeId}

```json
{
  "storeId": 65,
  "storeName": "스파",
  "address": "서울 노원구 동일로 1493 주공10단지종합상가111",
  "phoneNumber": "02-951-6465",
  "latitude": 37.661671,
  "longitude": 127.05789,
  "active": true,
  "firstWinCount": 11,
  "secondWinCount": 49,
  "countedFromDrawNo": 262,
  "winHistories": [
    { "drawNo": 1255, "rank": 2, "wins": [{ "selectionType": "AUTO", "count": 2 }] }
  ]
}
```

* `winHistories`는 최근 회차부터, 같은 회차는 1등부터 모두 돌려준다. `wins`는 `/stores/winning`과 같다. **[변경]**
* `countedFromDrawNo`는 당첨 횟수를 세기 시작한 회차다. 예전 회차를 더 수집하면 함께 바뀐다. **[변경]**
* 당첨점 목록에서 넘어올 수 있으므로 판매가 끝난 판매점도 돌려주고 `active`를 `false`로 둔다. **[변경]**
* 전화번호와 좌표는 모르면 `null`이다. 절반이 넘는 판매점에 전화번호가 없다.
* 원문의 `lat`, `lng`, `distanceMeters`는 없앴다. 화면이 좌표로 계산한다. **[변경]**
* 판매점이 없거나 인터넷 판매면 `STORE_NOT_FOUND`를 반환한다.

---

# 4차에서 앞당긴 API 상세

## QR 번호 등록 **[변경]**

### POST /my/lotto-numbers/scan

**[변경]** 원문은 인식 결과 검증만 하지만, 용지의 게임을 모두 검증하고 한 번에 저장한다. 하나라도 저장할 수 없으면 모두 저장하지 않는다.

```json
{ "qrText": "https://qr.dhlottery.co.kr/?v=1257q070914222737q041024252629q020511243141q011030353645q041215162036000000000000000000" }
```

`drawNo`, `drawDate`, `drawn`과 저장한 번호 목록 `numbers`를 반환한다. `numbers` 항목은 `GET /my/lotto-numbers`와 같고, 추첨이 끝난 회차면 `latestResult`가 들어 있다.

QR 값(`v`)의 형식. 2026-12-30에 동행복권 QR 화면(`qr.dhlottery.co.kr`)의 스크립트와 실제 용지 한 장으로 확인했다. 공개된 문서는 없어 바뀔 수 있다.

| 순서 | 길이 | 내용 |
|--:|--:|---|
| 1 | 4 | 회차 |
| 2 | 13 x 5 | 구분 글자 1개(`m`, `s`, `q`, `n`)와 번호 6개(두 자리씩 12자리). 항상 5칸이고, `n`은 사지 않은 칸이다 |
| 3 | 10 또는 18 | 용지 정보로 보이는 숫자. 번호로 읽지 않는다 |

* 전체 길이는 79자 또는 87자다. `^\d{4}([msqn]\d{12}){5}(\d{10}|\d{18})$`로 확인한다.
* 호스트가 `dhlottery.co.kr`이거나 그 하위 도메인인지 확인한다. 서버는 이 주소를 호출하지 않는다.
* `m`, `s`, `q`는 수동, 반자동, 자동으로 추정하지만 확인하지 못했다. 저장하거나 화면에 보여주지 않는다.
* `n`인 칸을 먼저 뺀 다음, 남은 칸의 번호 범위와 중복을 확인한다. 하나라도 맞지 않거나 산 게임이 없으면 `LOTTO_QR_INVALID`다.
* 지난 53개 회차와 앞으로 추첨할 5개 회차의 용지만 저장한다. 앞으로 확인할 번호는 직접 입력한 번호와 합쳐 100개까지, 지난 회차는 회차마다 100개까지다.
* 이름은 "1257회 A"처럼 회차와 산 게임의 순서로 붙인다.
* `check_from_draw_no`는 용지의 회차로 저장한다. 추첨이 끝난 회차면 저장한 직후 결과를 계산하고, 당첨번호가 아직 없으면 배치가 나중에 계산한다.

QR이 로또 6/45 용지의 것이 아니면 `LOTTO_QR_INVALID`, 이미 등록한 용지면 `LOTTO_QR_ALREADY_SAVED`, 회차가 범위를 벗어나면 `LOTTO_NUMBER_DRAW_NOT_SELECTABLE`, 개수를 넘으면 `LOTTO_NUMBER_LIMIT_EXCEEDED`를 반환한다.

---

# 에러 코드 (1차, 2차)

| HTTP | 코드 | 설명 |
|--:|---|---|
| 400 | COMMON_INVALID_REQUEST | 잘못된 요청 |
| 400 | COMMON_VALIDATION_ERROR | 입력값 검증 실패 |
| 401 | AUTH_INVALID_TOKEN | 토큰이 없거나, 만료됐거나, 유효하지 않음 **[변경]** |
| 403 | AUTH_FORBIDDEN | 권한 없음 |
| 403 | AUTH_WITHDRAWN_USER | 탈퇴 회원 |
| 403 | AUTH_SUSPENDED_USER | 정지 회원 |
| 404 | MEMBER_NOT_REGISTERED | 회원 정보가 아직 없음 **[변경]** |
| 404 | COMMON_NOT_FOUND | 리소스 없음 |
| 409 | COMMON_CONFLICT | 중복 또는 충돌 |
| 409 | MEMBER_ALREADY_EXISTS | 이미 등록된 회원 **[변경]** |
| 500 | COMMON_INTERNAL_ERROR | 서버 오류 |
| 502 | AUTH_EXTERNAL_API_FAILED | Supabase 계정 삭제 실패 **[변경]** |

**[변경]** 원문의 `AUTH_EXPIRED_TOKEN`은 `AUTH_INVALID_TOKEN`에 합쳤다. 토큰 갱신은 Supabase 라이브러리가 맡아서 화면이 둘을 구분할 필요가 없다.

아래 코드는 원문에 HTTP 상태가 정해져 있지 않다. 구현할 때 정한다.

| 코드 | 설명 |
|---|---|
| LOTTO_NUMBER_NOT_FOUND | 저장 번호 없음 |
| LOTTO_NUMBER_INVALID_COUNT | 번호 개수 오류 |
| LOTTO_NUMBER_DUPLICATED | 번호 중복 |
| LOTTO_NUMBER_LIMIT_EXCEEDED | 저장할 수 있는 개수를 넘음 **[변경]** |
| LOTTO_NUMBER_OUT_OF_RANGE | 번호 범위 오류 |
| LOTTO_NUMBER_DRAW_NOT_SELECTABLE | 고를 수 없는 회차 **[변경]** |
| LOTTO_NUMBER_ACCESS_DENIED | 다른 사용자의 번호 접근 |
| LOTTO_QR_INVALID | 로또 6/45 용지의 QR이 아님 **[변경]** |
| LOTTO_QR_ALREADY_SAVED | 이미 등록한 용지 **[변경]** |
| DRAW_NOT_FOUND | 회차 정보 없음 |
| STORE_NOT_FOUND | 판매점 없음 **[변경]** |
| DRAW_EXTERNAL_API_FAILED | 당첨번호 외부 API 호출 실패 |
| STORE_EXTERNAL_API_FAILED | 당첨 판매점 외부 API 호출 실패 |
| DRAW_ALREADY_EXISTS | 이미 저장된 회차 |
| BATCH_ALREADY_SUCCESS | 이미 성공한 배치 |
| BATCH_RUNNING | 실행 중인 배치 |
| BATCH_FAILED | 배치 실패 |
| BATCH_INVALID_SECRET | Batch Secret 오류 |

**[변경]** 이메일 중복, 로그인 정보 불일치, Refresh Token 관련 코드 5개는 Supabase Auth가 처리하므로 없앴다.
