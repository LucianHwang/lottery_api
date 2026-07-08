# LottoMate MVP 1차 개발 백로그 v0.1

## 1. MVP 1차 목표

LottoMate MVP 1차의 목표는 사용자가 이메일로 가입/로그인하고, 자신만의 로또 번호를 저장한 뒤, 최신 회차 당첨번호와 비교해 당첨 결과를 확인할 수 있는 핵심 기능을 구현하는 것이다.

MVP 1차에서는 지도, 판매점, 관심 위치, QR/OCR 입력 기능은 제외한다.

---

## 2. MVP 1차 포함 범위

## 2.1 Backend

* Spring Boot 프로젝트 초기 세팅
* PostgreSQL 연결
* Flyway 마이그레이션
* 공통 응답/예외 처리
* JWT 인증
* 이메일 회원가입
* 이메일 로그인
* Access Token / Refresh Token
* 내 정보 조회/수정/탈퇴
* 내 로또 번호 CRUD
* 동행복권 당첨번호 API 연동
* 당첨번호 DB 저장
* 최신 회차/특정 회차 조회
* 내 번호 당첨 결과 계산
* 토요일 20:55 배치 구조
* 배치 이력 저장
* 알림 설정 구조
* FCM 토큰 저장 구조
* 알림 발송 이력 저장

## 2.2 Frontend

* Next.js 프로젝트 초기 세팅
* 모바일 우선 레이아웃
* 공통 API 클라이언트
* 로그인/회원가입
* 인증 상태 관리
* 보호 라우트 처리
* 내 번호 목록
* 번호 추가
* 번호 상세
* 번호 수정
* 번호 삭제
* 최신 회차 화면
* 회차 상세 화면
* 내 당첨 결과 화면
* 알림 설정 화면 기본 구조
* 내 정보 설정 화면

---

## 3. MVP 1차 제외 범위

* Redis
* 소셜 로그인
* 네이버 지도
* 판매점 조회
* 당첨 판매점 조회
* 관심 위치 저장
* 주변 당첨 판매점 알림
* QR 번호 입력
* OCR 번호 입력
* 번호 자동 생성
* 관리자 화면 전체 기능
* 앱 웹뷰 네이티브 브릿지

---

# 4. Epic 목록

## Epic 1. 프로젝트 초기 세팅

프로젝트의 기본 구조, 환경 설정, DB 연결, 공통 응답/예외 처리 기반을 만든다.

---

## Epic 2. 인증/회원 기능

이메일 회원가입, 로그인, JWT 인증, Refresh Token, 로그아웃, 내 정보 조회/수정/탈퇴를 구현한다.

---

## Epic 3. 내 로또 번호 관리

사용자가 자신만의 로또 번호를 저장, 조회, 수정, 삭제할 수 있게 한다.

---

## Epic 4. 당첨번호 수집 및 조회

동행복권 당첨번호 API를 호출하고, 결과를 DB에 저장하며, 최신 회차와 특정 회차를 조회할 수 있게 한다.

---

## Epic 5. 당첨 결과 계산

저장한 사용자 번호와 당첨번호를 비교하여 등수, 일치 개수, 당첨금을 계산하고 저장한다.

---

## Epic 6. 배치 처리

매주 토요일 20:55 당첨번호 수집 및 사용자 당첨 결과 계산 배치 구조를 만든다.

---

## Epic 7. 알림 기반 구조

FCM 토큰, 알림 설정, 알림 이력 저장 구조를 만든다. MVP 1차에서는 실제 발송보다 구조 완성을 우선한다.

---

## Epic 8. 프론트엔드 화면 구현

모바일 웹 기준으로 로그인, 회원가입, 내 번호, 당첨번호, 내 결과, 설정 화면을 구현한다.

---

## Epic 9. 테스트 및 품질 안정화

핵심 도메인 테스트, API 테스트, 프론트 폼 검증, 배치 동작 테스트를 수행한다.

---

# 5. Backend 백로그

# Epic 1. 프로젝트 초기 세팅

## BE-001. Spring Boot 프로젝트 생성

### 설명

LottoMate 백엔드 프로젝트를 Spring Boot 기반으로 생성한다.

### 작업 내용

* Java 버전 설정
* Spring Boot 프로젝트 생성
* Gradle 또는 Maven 설정
* 기본 패키지 `com.lottomate` 생성
* Profile 설정

  * local
  * dev
  * prod
* 기본 실행 확인

### 완료 조건

* 애플리케이션이 로컬에서 정상 실행된다.
* `/actuator/health` 또는 기본 헬스체크 API가 정상 응답한다.

### 우선순위

높음

---

## BE-002. PostgreSQL 연결 설정

### 설명

PostgreSQL DB 연결을 설정한다.

### 작업 내용

* datasource 설정
* local profile DB 연결
* JPA 설정
* SQL 로그 설정
* timezone 설정

### 완료 조건

* 애플리케이션 실행 시 PostgreSQL에 정상 연결된다.
* JPA Entity 스캔이 정상 동작한다.

### 우선순위

높음

---

## BE-003. Flyway 마이그레이션 설정

### 설명

DB 스키마 관리를 위해 Flyway를 설정한다.

### 작업 내용

* Flyway 의존성 추가
* `db/migration` 디렉터리 구성
* V1 확장 생성 스크립트 작성
* V2~V12 테이블 생성 스크립트 작성

### 대상 테이블

* users
* refresh_tokens
* user_notification_settings
* user_push_tokens
* user_lotto_numbers
* lotto_draws
* user_lotto_results
* notification_history
* batch_job_history

### 완료 조건

* 애플리케이션 실행 시 Flyway가 정상 실행된다.
* MVP 1차 필수 테이블이 모두 생성된다.

### 우선순위

높음

---

## BE-004. 공통 API 응답 구조 구현

### 설명

모든 API에서 사용할 공통 응답 구조를 구현한다.

### 작업 내용

* `ApiResponse<T>` 구현
* `PageResponse<T>` 구현
* 성공 응답 포맷 통일
* 실패 응답 포맷 통일

### 완료 조건

아래 형태의 응답이 공통 적용된다.

```json
{
  "success": true,
  "data": {},
  "message": null
}
```

```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "COMMON_VALIDATION_ERROR",
    "message": "입력값이 올바르지 않습니다.",
    "details": {}
  }
}
```

### 우선순위

높음

---

## BE-005. 공통 예외 처리 구현

### 설명

비즈니스 예외와 Validation 예외를 공통 처리한다.

### 작업 내용

* `ErrorCode` enum 작성
* `BusinessException` 작성
* `GlobalExceptionHandler` 작성
* Validation 예외 처리
* 인증 예외 처리
* 404/500 예외 처리

### 완료 조건

* 잘못된 요청 시 정해진 공통 에러 포맷으로 응답한다.
* 비즈니스 예외가 HTTP Status와 ErrorCode에 맞게 변환된다.

### 우선순위

높음

---

# Epic 2. 인증/회원 기능

## BE-006. User Entity/Repository 구현

### 설명

`users` 테이블에 대응하는 User Entity와 Repository를 구현한다.

### 작업 내용

* `User` Entity 생성
* `UserStatus` enum 생성
* `UserRepository` 생성
* 이메일 조회 메서드 작성
* 이메일 중복 확인 메서드 작성

### 완료 조건

* User Entity가 `users` 테이블과 정상 매핑된다.
* 이메일 기준 사용자 조회가 가능하다.

### 우선순위

높음

---

## BE-007. RefreshToken Entity/Repository 구현

### 설명

`refresh_tokens` 테이블에 대응하는 Entity와 Repository를 구현한다.

### 작업 내용

* `RefreshToken` Entity 생성
* `RefreshTokenRepository` 생성
* tokenHash 조회
* 사용자별 토큰 조회
* 토큰 폐기 처리 메서드 작성

### 완료 조건

* Refresh Token 저장/조회/폐기가 가능하다.

### 우선순위

높음

---

## BE-008. PasswordEncoder 설정

### 설명

비밀번호 해시 저장을 위한 PasswordEncoder를 설정한다.

### 작업 내용

* BCrypt PasswordEncoder Bean 등록
* 회원가입 시 비밀번호 해시
* 로그인 시 비밀번호 검증

### 완료 조건

* DB에는 평문 비밀번호가 저장되지 않는다.
* 로그인 시 해시 검증이 정상 동작한다.

### 우선순위

높음

---

## BE-009. JWT 토큰 발급/검증 구현

### 설명

Access Token과 Refresh Token 발급/검증 로직을 구현한다.

### 작업 내용

* `JwtTokenProvider` 구현
* Access Token 생성
* Access Token 검증
* 사용자 ID Claim 추출
* 만료 시간 설정
* Refresh Token 생성

### 완료 조건

* 로그인 성공 시 Access Token과 Refresh Token이 발급된다.
* 보호 API에서 Access Token 검증이 가능하다.

### 우선순위

높음

---

## BE-010. Spring Security 설정

### 설명

JWT 기반 인증 구조를 Spring Security에 연결한다.

### 작업 내용

* `SecurityConfig` 구현
* `JwtAuthenticationFilter` 구현
* 인증 제외 URL 설정
* 인증 필요 URL 설정
* CORS 설정
* Stateless 세션 설정

### 인증 제외 API

* POST /api/v1/auth/signup
* POST /api/v1/auth/login
* POST /api/v1/auth/refresh
* GET /api/v1/draws/latest
* GET /api/v1/draws/{drawNo}

### 완료 조건

* 인증이 필요한 API는 토큰 없이는 접근할 수 없다.
* 인증 제외 API는 토큰 없이 접근 가능하다.

### 우선순위

높음

---

## BE-011. 회원가입 API 구현

### Endpoint

`POST /api/v1/auth/signup`

### 작업 내용

* Request DTO 작성
* 이메일 중복 확인
* 비밀번호 해시
* User 저장
* 기본 알림 설정 생성
* Response DTO 작성

### 완료 조건

* 이메일, 비밀번호, 닉네임으로 회원가입할 수 있다.
* 중복 이메일은 가입할 수 없다.
* 회원가입 시 기본 알림 설정이 함께 생성된다.

### 우선순위

높음

---

## BE-012. 로그인 API 구현

### Endpoint

`POST /api/v1/auth/login`

### 작업 내용

* Request DTO 작성
* 이메일로 사용자 조회
* 사용자 상태 확인
* 비밀번호 검증
* Access Token 발급
* Refresh Token 발급
* Refresh Token 해시 저장
* Response DTO 작성

### 완료 조건

* 정상 계정으로 로그인할 수 있다.
* 로그인 성공 시 토큰과 사용자 정보가 응답된다.
* 비밀번호가 틀리면 로그인에 실패한다.

### 우선순위

높음

---

## BE-013. 토큰 재발급 API 구현

### Endpoint

`POST /api/v1/auth/refresh`

### 작업 내용

* Refresh Token 검증
* 저장된 tokenHash 조회
* 만료/폐기 여부 확인
* 새 Access Token 발급
* 필요 시 Refresh Token Rotation 적용

### 완료 조건

* 유효한 Refresh Token으로 Access Token을 재발급할 수 있다.
* 만료/폐기된 Refresh Token은 사용할 수 없다.

### 우선순위

높음

---

## BE-014. 로그아웃 API 구현

### Endpoint

`POST /api/v1/auth/logout`

### 작업 내용

* 인증 사용자 확인
* Refresh Token 조회
* Refresh Token 폐기
* 응답 반환

### 완료 조건

* 로그아웃 후 해당 Refresh Token은 재사용할 수 없다.

### 우선순위

중간

---

## BE-015. 내 정보 조회 API 구현

### Endpoint

`GET /api/v1/users/me`

### 작업 내용

* 인증 사용자 ID 추출
* User 조회
* 내 정보 Response 반환

### 완료 조건

* 로그인 사용자가 자신의 이메일, 닉네임, 동의 상태를 조회할 수 있다.

### 우선순위

중간

---

## BE-016. 내 정보 수정 API 구현

### Endpoint

`PATCH /api/v1/users/me`

### 작업 내용

* 닉네임 수정
* 위치 동의 상태 수정
* 푸시 동의 상태 수정
* updatedAt 갱신

### 완료 조건

* 사용자가 닉네임과 동의 상태를 수정할 수 있다.

### 우선순위

중간

---

## BE-017. 회원 탈퇴 API 구현

### Endpoint

`DELETE /api/v1/users/me`

### 작업 내용

* 비밀번호 확인
* User 상태 `WITHDRAWN` 변경
* deletedAt 기록
* Refresh Token 폐기

### 완료 조건

* 사용자가 비밀번호 확인 후 탈퇴할 수 있다.
* 탈퇴한 사용자는 로그인할 수 없다.

### 우선순위

중간

---

# Epic 3. 내 로또 번호 관리

## BE-018. UserLottoNumber Entity/Repository 구현

### 설명

`user_lotto_numbers` 테이블에 대응하는 Entity와 Repository를 구현한다.

### 작업 내용

* `UserLottoNumber` Entity 생성
* `UserLottoNumberRepository` 생성
* 사용자별 번호 목록 조회
* 사용자 번호 상세 조회
* 삭제되지 않은 번호만 조회

### 완료 조건

* 사용자별 로또 번호 CRUD를 위한 Repository가 준비된다.

### 우선순위

높음

---

## BE-019. 로또 번호 검증기 구현

### 설명

번호 6개에 대한 비즈니스 검증을 구현한다.

### 작업 내용

* `LottoNumberValidator` 구현
* 번호 개수 검증
* 1~45 범위 검증
* 중복 검증
* 오름차순 정렬 메서드 구현

### 완료 조건

* 잘못된 번호 입력 시 명확한 에러가 발생한다.
* 저장 전 번호가 오름차순으로 정렬된다.

### 우선순위

높음

---

## BE-020. 내 로또 번호 목록 조회 API 구현

### Endpoint

`GET /api/v1/my/lotto-numbers`

### 작업 내용

* 인증 사용자 ID 기준 조회
* deletedAt이 null인 번호만 조회
* 페이지네이션 적용
* Response DTO 변환

### 완료 조건

* 로그인 사용자가 자신의 번호 목록을 볼 수 있다.
* 다른 사용자의 번호는 조회되지 않는다.

### 우선순위

높음

---

## BE-021. 내 로또 번호 상세 조회 API 구현

### Endpoint

`GET /api/v1/my/lotto-numbers/{lottoNumberId}`

### 작업 내용

* 번호 소유자 검증
* 번호 상세 조회
* 최근 당첨 결과 포함 가능 구조 작성

### 완료 조건

* 사용자가 자신의 번호 상세를 볼 수 있다.
* 다른 사용자의 번호 접근 시 실패한다.

### 우선순위

높음

---

## BE-022. 내 로또 번호 저장 API 구현

### Endpoint

`POST /api/v1/my/lotto-numbers`

### 작업 내용

* Request DTO 작성
* 번호 검증
* 번호 정렬
* Entity 저장
* Response 반환

### 완료 조건

* 사용자가 번호 6개를 저장할 수 있다.
* 중복 번호, 범위 오류, 개수 오류가 차단된다.

### 우선순위

높음

---

## BE-023. 내 로또 번호 수정 API 구현

### Endpoint

`PATCH /api/v1/my/lotto-numbers/{lottoNumberId}`

### 작업 내용

* 번호 소유자 검증
* 번호 검증
* 번호 정렬
* title, numbers, targetDrawNo, repeatWeekly, memo, notificationEnabled 수정

### 완료 조건

* 사용자가 자신의 번호를 수정할 수 있다.
* 다른 사용자의 번호는 수정할 수 없다.

### 우선순위

높음

---

## BE-024. 내 로또 번호 삭제 API 구현

### Endpoint

`DELETE /api/v1/my/lotto-numbers/{lottoNumberId}`

### 작업 내용

* 번호 소유자 검증
* Soft Delete 처리
* deletedAt 기록

### 완료 조건

* 삭제된 번호는 목록에 표시되지 않는다.
* 실제 DB row는 유지된다.

### 우선순위

높음

---

# Epic 4. 당첨번호 수집 및 조회

## BE-025. LottoDraw Entity/Repository 구현

### 설명

`lotto_draws` 테이블에 대응하는 Entity와 Repository를 구현한다.

### 작업 내용

* `LottoDraw` Entity 생성
* `DrawStatus` enum 생성
* `LottoDrawRepository` 생성
* drawNo 조회
* 최신 확정 회차 조회

### 완료 조건

* 회차별 당첨번호를 저장하고 조회할 수 있다.

### 우선순위

높음

---

## BE-026. 동행복권 당첨번호 API Client 구현

### 설명

외부 당첨번호 API를 호출하는 Client를 구현한다.

### 외부 URL

`https://qr.dhlottery.co.kr/api/lottery/LOTTO/draw/{drawNo}`

### 작업 내용

* `DhLotteryDrawClient` 구현
* 외부 응답 DTO 작성
* 타임아웃 설정
* 예외 처리
* 응답 회차 검증

### 완료 조건

* 특정 회차 번호로 외부 API를 호출할 수 있다.
* 응답을 DTO로 역직렬화할 수 있다.

### 우선순위

높음

---

## BE-027. 당첨번호 외부 응답 Mapper 구현

### 설명

외부 API 응답을 내부 Entity 저장 구조로 변환한다.

### 작업 내용

* `DhLottoDrawResponse` 작성
* `DhLottoPrizeResponse` 작성
* `DhLotteryMapper` 작성
* drawStatus 변환
* prize1st~prize5th 매핑
* rawResponse 저장 구조 구현

### 완료 조건

* 외부 응답을 `LottoDraw`로 변환할 수 있다.
* `NOT_DRAWN` 상태의 0번 값도 저장 가능하다.

### 우선순위

높음

---

## BE-028. 당첨번호 upsert 서비스 구현

### 설명

외부 API 응답을 `lotto_draws`에 저장 또는 갱신한다.

### 작업 내용

* drawNo 기준 upsert
* 기존 회차가 있으면 갱신
* rawResponse 저장
* updatedAt 갱신

### 완료 조건

* 같은 회차를 여러 번 수집해도 중복 row가 생기지 않는다.
* `NOT_DRAWN`에서 `PRIZE_CONFIRMED`로 상태가 갱신될 수 있다.

### 우선순위

높음

---

## BE-029. 최신 회차 당첨번호 조회 API 구현

### Endpoint

`GET /api/v1/draws/latest`

### 작업 내용

* 최신 `PRIZE_CONFIRMED` 회차 조회
* Response DTO 반환
* 당첨번호, 보너스 번호, 당첨금 반환

### 완료 조건

* 비로그인 사용자도 최신 회차 정보를 조회할 수 있다.

### 우선순위

높음

---

## BE-030. 특정 회차 당첨번호 조회 API 구현

### Endpoint

`GET /api/v1/draws/{drawNo}`

### 작업 내용

* drawNo 기준 조회
* drawStatus 포함 응답
* 미추첨 회차 처리

### 완료 조건

* 특정 회차 정보를 조회할 수 있다.
* 존재하지 않는 회차는 `DRAW_NOT_FOUND`를 반환한다.

### 우선순위

높음

---

# Epic 5. 당첨 결과 계산

## BE-031. UserLottoResult Entity/Repository 구현

### 설명

`user_lotto_results` 테이블에 대응하는 Entity와 Repository를 구현한다.

### 작업 내용

* `UserLottoResult` Entity 생성
* `UserLottoResultRepository` 생성
* userId + drawNo 조회
* userLottoNumberId + drawNo 중복 확인
* 결과 upsert 구조 작성

### 완료 조건

* 사용자 번호별 회차 결과를 저장할 수 있다.

### 우선순위

높음

---

## BE-032. LottoResultCalculator 구현

### 설명

당첨번호와 사용자 번호를 비교해 등수를 계산한다.

### 작업 내용

* matchedCount 계산
* bonusMatched 계산
* resultRank 계산
* prizeAmount 매핑

### 계산 기준

* 1등: 6개 일치
* 2등: 5개 + 보너스
* 3등: 5개
* 4등: 4개
* 5등: 3개
* 낙첨: 그 외

### 완료 조건

* 모든 등수 케이스에 대해 정확한 결과가 나온다.
* 단위 테스트가 작성된다.

### 우선순위

높음

---

## BE-033. 내 특정 회차 당첨 결과 조회 API 구현

### Endpoint

`GET /api/v1/draws/{drawNo}/my-results`

### 작업 내용

* 인증 사용자 ID 기준 조회
* draw 정보 포함
* 사용자 번호별 결과 반환

### 완료 조건

* 사용자가 특정 회차의 내 번호 결과를 조회할 수 있다.

### 우선순위

높음

---

## BE-034. 내 저장 번호 즉시 당첨 확인 API 구현

### Endpoint

`POST /api/v1/draws/{drawNo}/check-my-numbers`

### 작업 내용

* 회차 조회
* `drawStatus = PRIZE_CONFIRMED` 확인
* 사용자 저장 번호 조회
* 결과 계산
* 결과 저장 또는 갱신
* 결과 반환

### 완료 조건

* 사용자가 버튼 클릭으로 특정 회차 당첨 여부를 즉시 확인할 수 있다.
* 이미 결과가 있으면 중복 row 없이 갱신 또는 기존 결과를 반환한다.

### 우선순위

높음

---

## BE-035. 전체 사용자 당첨 결과 계산 서비스 구현

### 설명

배치에서 사용할 전체 사용자 번호 결과 계산 서비스를 구현한다.

### 작업 내용

* 회차 조회
* `PRIZE_CONFIRMED` 검증
* 반복 확인 번호 조회
* targetDrawNo가 현재 회차인 번호 조회
* 모든 번호에 대해 결과 계산
* 결과 저장
* 처리 건수 통계 반환

### 완료 조건

* 배치에서 특정 회차 전체 사용자 번호를 계산할 수 있다.

### 우선순위

높음

---

# Epic 6. 배치 처리

## BE-036. BatchJobHistory Entity/Repository 구현

### 설명

`batch_job_history` 테이블에 대응하는 Entity와 Repository를 구현한다.

### 작업 내용

* `BatchJobHistory` Entity 생성
* `BatchJobStatus` enum 생성
* `BatchJobHistoryRepository` 생성
* 성공 이력 조회 메서드
* 실행 이력 저장 메서드

### 완료 조건

* 배치 실행 이력을 DB에 저장할 수 있다.
* 동일 jobName + drawNo 성공 이력을 확인할 수 있다.

### 우선순위

높음

---

## BE-037. BatchHistoryService 구현

### 설명

배치 시작/성공/실패/스킵 이력을 관리한다.

### 작업 내용

* start 메서드
* success 메서드
* failed 메서드
* skipped 메서드
* alreadySuccess 확인 메서드

### 완료 조건

* 모든 배치 단계가 이력을 남길 수 있다.

### 우선순위

높음

---

## BE-038. LottoDrawFetchBatchService 구현

### 설명

당첨번호 수집 배치 서비스를 구현한다.

### 작업 내용

* 중복 성공 이력 확인
* 외부 당첨번호 API 호출
* LottoDraw upsert
* 성공/실패 이력 저장

### 완료 조건

* 특정 회차 당첨번호를 배치 방식으로 수집할 수 있다.

### 우선순위

높음

---

## BE-039. UserLottoResultBatchService 구현

### 설명

전체 사용자 당첨 결과 계산 배치 서비스를 구현한다.

### 작업 내용

* 중복 성공 이력 확인
* `drawStatus = PRIZE_CONFIRMED` 확인
* 전체 사용자 번호 결과 계산
* 성공/실패 이력 저장

### 완료 조건

* 특정 회차의 사용자 당첨 결과 계산 배치를 실행할 수 있다.

### 우선순위

높음

---

## BE-040. NotificationBatchService 기본 구조 구현

### 설명

MVP 1차에서는 실제 FCM 발송 전, 알림 대상 생성 및 이력 저장 구조를 우선 구현한다.

### 작업 내용

* 당첨 결과 알림 대상 조회
* 알림 설정 확인
* deduplicationKey 생성
* notification_history 저장
* 발송 상태 SUCCESS 또는 PENDING 처리 정책 적용

### 완료 조건

* 당첨 결과 알림 이력이 중복 없이 저장된다.

### 우선순위

중간

---

## BE-041. WeeklyLottoBatchService 구현

### 설명

토요일 20:55 통합 배치 흐름을 구현한다.

### 작업 순서

1. 당첨번호 수집
2. drawStatus 확인
3. NOT_DRAWN이면 후속 단계 SKIPPED
4. PRIZE_CONFIRMED이면 사용자 결과 계산
5. 당첨 결과 알림 이력 저장

### 완료 조건

* 통합 배치를 한 번 호출하면 MVP 1차 배치 흐름이 실행된다.
* `NOT_DRAWN`이면 후속 단계가 실행되지 않는다.

### 우선순위

높음

---

## BE-042. WeeklyLottoScheduler 구현

### 설명

매주 토요일 20:55 배치를 자동 실행한다.

### 작업 내용

* `@Scheduled` 설정
* Asia/Seoul timezone 설정
* 20:55 실행
* 21:00, 21:05, 21:10 재시도 구조 작성

### 완료 조건

* 스케줄러가 설정된 시간에 배치를 호출한다.
* 재시도 스케줄이 등록된다.

### 우선순위

중간

---

## BE-043. Internal Batch API 구현

### Endpoint

* `POST /api/v1/internal/batches/weekly-lotto`
* `POST /api/v1/internal/batches/draws/{drawNo}/fetch`
* `POST /api/v1/internal/batches/draws/{drawNo}/check-user-results`

### 작업 내용

* InternalBatchController 작성
* `X-BATCH-SECRET` 검증
* 개별 배치 API 연결
* 통합 배치 API 연결

### 완료 조건

* Batch Secret이 유효할 때만 내부 배치 API를 실행할 수 있다.

### 우선순위

중간

---

# Epic 7. 알림 기반 구조

## BE-044. UserNotificationSetting Entity/Repository 구현

### 설명

사용자별 알림 설정 Entity와 Repository를 구현한다.

### 작업 내용

* Entity 생성
* Repository 생성
* 사용자별 설정 조회
* 회원가입 시 기본 설정 생성

### 완료 조건

* 사용자별 알림 설정을 저장하고 조회할 수 있다.

### 우선순위

높음

---

## BE-045. UserPushToken Entity/Repository 구현

### 설명

FCM 토큰 저장 구조를 구현한다.

### 작업 내용

* Entity 생성
* Repository 생성
* fcmToken 유니크 처리
* 활성 토큰 조회
* 토큰 비활성화

### 완료 조건

* 사용자별 FCM 토큰을 저장하고 비활성화할 수 있다.

### 우선순위

중간

---

## BE-046. FCM 토큰 등록 API 구현

### Endpoint

`POST /api/v1/notifications/push-token`

### 작업 내용

* Request DTO 작성
* fcmToken 중복 확인
* 기존 토큰이면 갱신
* 신규 토큰이면 저장
* Response 반환

### 완료 조건

* 로그인 사용자가 FCM 토큰을 등록할 수 있다.

### 우선순위

중간

---

## BE-047. FCM 토큰 비활성화 API 구현

### Endpoint

`DELETE /api/v1/notifications/push-token`

### 작업 내용

* fcmToken 조회
* 사용자 소유 확인
* isActive false 처리

### 완료 조건

* 사용자가 자신의 FCM 토큰을 비활성화할 수 있다.

### 우선순위

낮음

---

## BE-048. 알림 설정 조회 API 구현

### Endpoint

`GET /api/v1/notifications/settings`

### 완료 조건

* 로그인 사용자가 자신의 알림 설정을 조회할 수 있다.

### 우선순위

중간

---

## BE-049. 알림 설정 수정 API 구현

### Endpoint

`PATCH /api/v1/notifications/settings`

### 완료 조건

* 로그인 사용자가 알림 종류별 수신 여부를 수정할 수 있다.

### 우선순위

중간

---

## BE-050. NotificationHistory Entity/Repository 구현

### 설명

알림 발송 이력 저장 구조를 구현한다.

### 작업 내용

* Entity 생성
* Repository 생성
* deduplicationKey 유니크 처리
* 사용자별 알림 이력 조회

### 완료 조건

* 알림 이력을 중복 없이 저장할 수 있다.

### 우선순위

중간

---

# 6. Frontend 백로그

# Epic 8. 프론트엔드 화면 구현

## FE-001. Next.js 프로젝트 생성

### 설명

LottoMate 프론트엔드 프로젝트를 Next.js 기반으로 생성한다.

### 작업 내용

* Next.js App Router 프로젝트 생성
* TypeScript 설정
* src 디렉터리 구조 설정
* ESLint/Prettier 설정
* 환경변수 파일 구성

### 완료 조건

* 로컬에서 Next.js 앱이 정상 실행된다.

### 우선순위

높음

---

## FE-002. Tailwind CSS 설정

### 설명

모바일 우선 UI 구현을 위해 Tailwind CSS를 설정한다.

### 작업 내용

* Tailwind 설치
* globals.css 구성
* 기본 theme 설정
* safe-area 관련 유틸 클래스 구성

### 완료 조건

* Tailwind 클래스가 정상 적용된다.

### 우선순위

높음

---

## FE-003. 프론트 폴더 구조 생성

### 설명

설계서 기준으로 폴더 구조를 생성한다.

### 작업 내용

* app route group 생성
* shared 디렉터리 생성
* entities 디렉터리 생성
* features 디렉터리 생성
* widgets 디렉터리 생성

### 완료 조건

* 화면/기능/공통 컴포넌트가 분리될 수 있는 기본 구조가 만들어진다.

### 우선순위

높음

---

## FE-004. 공통 UI 컴포넌트 구현

### 작업 내용

* Button
* Input
* Toggle
* Select
* Modal
* BottomSheet
* Toast
* Loading
* EmptyState
* ErrorState
* PageContainer
* NumberBadge

### 완료 조건

* 주요 화면에서 재사용 가능한 공통 UI가 준비된다.

### 우선순위

높음

---

## FE-005. TanStack Query Provider 설정

### 작업 내용

* QueryClient 생성
* Providers에 QueryClientProvider 추가
* 기본 retry/staleTime 설정
* Devtools는 local에서만 활성화

### 완료 조건

* API 서버 상태를 TanStack Query로 관리할 수 있다.

### 우선순위

높음

---

## FE-006. Zustand Auth Store 구현

### 작업 내용

* accessToken 저장
* user 저장
* 로그인 상태 계산
* setAuth
* clearAuth
* 초기화 로직

### 완료 조건

* 로그인 성공 후 인증 상태가 전역 관리된다.
* 로그아웃 시 인증 상태가 초기화된다.

### 우선순위

높음

---

## FE-007. Token Storage 구현

### 작업 내용

* Access Token 저장/조회/삭제
* Refresh Token 저장/조회/삭제
* 로그인 성공 시 저장
* 로그아웃 시 제거

### 완료 조건

* 새로고침 후에도 필요한 인증 상태를 복원할 수 있다.

### 우선순위

높음

---

## FE-008. 공통 API Client 구현

### 작업 내용

* `NEXT_PUBLIC_API_BASE_URL` 적용
* 공통 fetch wrapper 작성
* Authorization Header 주입
* 공통 응답 파싱
* 에러 처리
* 401 발생 시 refresh API 호출 구조 작성

### 완료 조건

* 모든 API 모듈이 공통 client를 통해 호출된다.

### 우선순위

높음

---

## FE-009. API 모듈 구현

### 작업 내용

* auth-api
* user-api
* lotto-number-api
* draw-api
* notification-api

### 완료 조건

* MVP 1차 백엔드 API를 프론트에서 호출할 수 있다.

### 우선순위

높음

---

## FE-010. Root Layout/Providers 구현

### 작업 내용

* app/layout.tsx 구성
* app/providers.tsx 구성
* 전역 CSS 적용
* Toast Provider 연결
* 모바일 viewport 설정

### 완료 조건

* 전체 앱에 Provider와 전역 스타일이 적용된다.

### 우선순위

높음

---

## FE-011. Main/Protected Layout 구현

### 작업 내용

* 하단 탭바 레이아웃
* 보호 라우트 인증 검사
* 비로그인 시 로그인 페이지 이동
* 모바일 safe-area 적용

### 완료 조건

* `/my/**`, `/settings/**` 접근 시 인증 가드가 동작한다.

### 우선순위

높음

---

## FE-012. 랜딩 화면 구현

### Route

`/landing`

### 작업 내용

* 서비스 소개
* 로그인 버튼
* 회원가입 버튼
* 주변 판매점 보기 버튼
* 내 번호 저장 CTA

### 완료 조건

* 비로그인 사용자가 서비스 진입 흐름을 이해할 수 있다.

### 우선순위

중간

---

## FE-013. 로그인 화면 구현

### Route

`/login`

### API

`POST /api/v1/auth/login`

### 작업 내용

* 로그인 폼
* 이메일 검증
* 비밀번호 필수 검증
* 로그인 API 호출
* 성공 시 토큰 저장
* 실패 메시지 표시

### 완료 조건

* 사용자가 이메일과 비밀번호로 로그인할 수 있다.
* 로그인 성공 후 `/map` 또는 `/draws`로 이동한다.

### 우선순위

높음

---

## FE-014. 회원가입 화면 구현

### Route

`/signup`

### API

`POST /api/v1/auth/signup`

### 작업 내용

* 회원가입 폼
* 이메일 입력
* 비밀번호 입력
* 비밀번호 확인
* 닉네임 입력
* 약관 동의
* 개인정보 동의
* 선택 동의
* 회원가입 API 호출

### 완료 조건

* 사용자가 이메일 기반 회원가입을 할 수 있다.
* 회원가입 성공 후 로그인 화면으로 이동한다.

### 우선순위

높음

---

## FE-015. 로그아웃 기능 구현

### API

`POST /api/v1/auth/logout`

### 작업 내용

* 로그아웃 버튼
* 로그아웃 API 호출
* 토큰 제거
* Auth Store 초기화
* 로그인 화면 이동

### 완료 조건

* 사용자가 로그아웃할 수 있다.

### 우선순위

중간

---

## FE-016. 내 정보 설정 화면 구현

### Route

`/settings/profile`

### API

* `GET /api/v1/users/me`
* `PATCH /api/v1/users/me`
* `DELETE /api/v1/users/me`

### 작업 내용

* 내 정보 조회
* 닉네임 수정
* 위치 동의 토글
* 푸시 동의 토글
* 회원 탈퇴 버튼

### 완료 조건

* 사용자가 내 정보를 조회하고 수정할 수 있다.

### 우선순위

중간

---

## FE-017. 설정 홈 화면 구현

### Route

`/settings`

### 작업 내용

* 내 정보 설정 이동
* 알림 설정 이동
* 로그아웃
* 앱/서비스 정보 표시

### 완료 조건

* 설정 관련 화면으로 이동할 수 있다.

### 우선순위

중간

---

## FE-018. 내 번호 목록 화면 구현

### Route

`/my/numbers`

### API

`GET /api/v1/my/lotto-numbers`

### 작업 내용

* 번호 목록 조회
* 번호 카드 표시
* 번호 추가 버튼
* 수정/삭제/상세 이동
* Empty State 구현

### 완료 조건

* 사용자가 저장한 번호 목록을 볼 수 있다.

### 우선순위

높음

---

## FE-019. LottoNumberForm 공통 컴포넌트 구현

### 설명

번호 추가/수정에서 공통 사용되는 폼을 구현한다.

### 작업 내용

* 제목 입력
* 번호 6개 입력
* 번호 검증
* targetDrawNo 입력
* repeatWeekly 토글
* memo 입력
* notificationEnabled 토글
* 저장 버튼

### 완료 조건

* 번호 추가와 수정 화면에서 같은 폼을 재사용할 수 있다.

### 우선순위

높음

---

## FE-020. 번호 추가 화면 구현

### Route

`/my/numbers/new`

### API

`POST /api/v1/my/lotto-numbers`

### 완료 조건

* 사용자가 새 번호를 저장할 수 있다.
* 저장 성공 후 목록 화면으로 이동한다.

### 우선순위

높음

---

## FE-021. 번호 상세 화면 구현

### Route

`/my/numbers/[lottoNumberId]`

### API

`GET /api/v1/my/lotto-numbers/{lottoNumberId}`

### 완료 조건

* 저장 번호 상세와 최근 결과를 볼 수 있다.

### 우선순위

중간

---

## FE-022. 번호 수정 화면 구현

### Route

`/my/numbers/[lottoNumberId]/edit`

### API

* `GET /api/v1/my/lotto-numbers/{lottoNumberId}`
* `PATCH /api/v1/my/lotto-numbers/{lottoNumberId}`

### 완료 조건

* 사용자가 저장 번호를 수정할 수 있다.

### 우선순위

높음

---

## FE-023. 번호 삭제 기능 구현

### API

`DELETE /api/v1/my/lotto-numbers/{lottoNumberId}`

### 작업 내용

* 삭제 확인 모달
* 삭제 API 호출
* 성공 시 목록 갱신

### 완료 조건

* 사용자가 저장 번호를 삭제할 수 있다.

### 우선순위

높음

---

## FE-024. 최신 회차 화면 구현

### Route

`/draws`

### API

`GET /api/v1/draws/latest`

### 작업 내용

* 최신 회차 조회
* 회차 번호 표시
* 추첨일 표시
* 당첨번호 표시
* 보너스 번호 표시
* 1~5등 당첨금 표시
* 내 번호 확인 버튼

### 완료 조건

* 사용자가 최신 회차 당첨번호를 볼 수 있다.

### 우선순위

높음

---

## FE-025. 회차 상세 화면 구현

### Route

`/draws/[drawNo]`

### API

`GET /api/v1/draws/{drawNo}`

### 완료 조건

* 사용자가 특정 회차 당첨번호를 볼 수 있다.

### 우선순위

중간

---

## FE-026. 내 당첨 결과 화면 구현

### Route

`/my/results`

### API

* `GET /api/v1/draws/latest`
* `GET /api/v1/draws/{drawNo}/my-results`
* `POST /api/v1/draws/{drawNo}/check-my-numbers`

### 작업 내용

* 회차 선택
* 최신 회차 기본 선택
* 내 결과 목록 조회
* 즉시 확인 버튼
* 결과 카드 표시
* 당첨금 표시

### 완료 조건

* 사용자가 내 저장 번호의 당첨 결과를 확인할 수 있다.
* 결과가 없으면 즉시 확인을 실행할 수 있다.

### 우선순위

높음

---

## FE-027. 알림 설정 화면 구현

### Route

`/settings/notifications`

### API

* `GET /api/v1/notifications/settings`
* `PATCH /api/v1/notifications/settings`
* `POST /api/v1/notifications/push-token`

### 작업 내용

* 알림 설정 조회
* 알림 종류별 토글
* 설정 저장
* 푸시 권한 요청 버튼 구조
* FCM 토큰 등록 API 연결 구조

### 완료 조건

* 사용자가 알림 설정을 조회하고 수정할 수 있다.
* FCM 토큰 등록 UI 흐름이 준비된다.

### 우선순위

중간

---

# 7. 테스트 백로그

## QA-001. 백엔드 단위 테스트 작성

### 대상

* LottoNumberValidator
* LottoResultCalculator
* SelectionType 매핑
* DrawStatus 처리

### 완료 조건

* 핵심 계산 로직의 주요 케이스 테스트가 통과한다.

### 우선순위

높음

---

## QA-002. 인증 API 통합 테스트 작성

### 대상

* 회원가입
* 로그인
* 토큰 재발급
* 로그아웃
* 보호 API 접근

### 완료 조건

* 인증 흐름이 통합 테스트로 검증된다.

### 우선순위

중간

---

## QA-003. 로또 번호 API 통합 테스트 작성

### 대상

* 번호 저장
* 번호 목록 조회
* 번호 상세 조회
* 번호 수정
* 번호 삭제
* 다른 사용자 번호 접근 차단

### 완료 조건

* 내 번호 CRUD와 권한 검증이 테스트된다.

### 우선순위

중간

---

## QA-004. 당첨 결과 계산 테스트 작성

### 대상 케이스

* 1등
* 2등
* 3등
* 4등
* 5등
* 낙첨
* 보너스 번호만 일치
* 5개 일치 + 보너스 불일치

### 완료 조건

* 모든 등수 계산이 정확하게 검증된다.

### 우선순위

높음

---

## QA-005. 당첨번호 외부 API Client 테스트

### 작업 내용

* Mock 서버 또는 MockWebServer 사용
* PRIZE_CONFIRMED 응답 테스트
* NOT_DRAWN 응답 테스트
* API 실패 응답 테스트

### 완료 조건

* 외부 API 응답을 안정적으로 처리할 수 있다.

### 우선순위

중간

---

## QA-006. 배치 흐름 테스트

### 대상

* PRIZE_CONFIRMED일 때 전체 흐름
* NOT_DRAWN일 때 후속 단계 SKIPPED
* 이미 SUCCESS인 Job 재실행 방지
* 실패 이력 저장

### 완료 조건

* 배치 핵심 흐름이 테스트된다.

### 우선순위

중간

---

## QA-007. 프론트 폼 검증 테스트

### 대상

* 로그인 폼
* 회원가입 폼
* 로또 번호 입력 폼

### 완료 조건

* 잘못된 입력에 대해 사용자에게 오류 메시지가 표시된다.

### 우선순위

중간

---

# 8. DevOps / 환경 백로그

## OPS-001. 백엔드 환경변수 정리

### 필요 환경변수

```text
SPRING_PROFILES_ACTIVE=
DB_HOST=
DB_PORT=
DB_NAME=
DB_USERNAME=
DB_PASSWORD=
JWT_SECRET=
JWT_ACCESS_TOKEN_EXPIRATION=
JWT_REFRESH_TOKEN_EXPIRATION=
LOTTOMATE_BATCH_SECRET=
```

### 완료 조건

* local/dev/prod 환경 설정이 분리된다.

### 우선순위

높음

---

## OPS-002. 프론트엔드 환경변수 정리

### 필요 환경변수

```text
NEXT_PUBLIC_API_BASE_URL=
NEXT_PUBLIC_NAVER_MAP_CLIENT_ID=
NEXT_PUBLIC_FIREBASE_API_KEY=
NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN=
NEXT_PUBLIC_FIREBASE_PROJECT_ID=
NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=
NEXT_PUBLIC_FIREBASE_APP_ID=
NEXT_PUBLIC_FIREBASE_VAPID_KEY=
```

### 완료 조건

* local/dev/prod 환경 설정이 분리된다.

### 우선순위

높음

---

## OPS-003. 로컬 개발용 Docker Compose 작성

### 포함 서비스

* PostgreSQL
* Backend
* Frontend 선택 실행

### 완료 조건

* 로컬에서 DB를 쉽게 실행할 수 있다.
* 백엔드가 로컬 DB에 연결된다.

### 우선순위

중간

---

## OPS-004. README 작성

### 포함 내용

* 프로젝트 소개
* 기술 스택
* 로컬 실행 방법
* 환경변수 설정
* DB 마이그레이션 방법
* 백엔드 실행 방법
* 프론트엔드 실행 방법
* MVP 범위

### 완료 조건

* 신규 개발자가 README만 보고 로컬 실행할 수 있다.

### 우선순위

중간

---

# 9. MVP 1차 개발 순서 추천

## Phase 1. 기반 작업

1. BE-001 Spring Boot 프로젝트 생성
2. BE-002 PostgreSQL 연결 설정
3. BE-003 Flyway 마이그레이션 설정
4. BE-004 공통 API 응답 구조 구현
5. BE-005 공통 예외 처리 구현
6. FE-001 Next.js 프로젝트 생성
7. FE-002 Tailwind CSS 설정
8. FE-003 프론트 폴더 구조 생성

---

## Phase 2. 인증 기능

1. BE-006 User Entity/Repository 구현
2. BE-007 RefreshToken Entity/Repository 구현
3. BE-008 PasswordEncoder 설정
4. BE-009 JWT 토큰 발급/검증 구현
5. BE-010 Spring Security 설정
6. BE-011 회원가입 API 구현
7. BE-012 로그인 API 구현
8. BE-013 토큰 재발급 API 구현
9. FE-006 Zustand Auth Store 구현
10. FE-007 Token Storage 구현
11. FE-008 공통 API Client 구현
12. FE-013 로그인 화면 구현
13. FE-014 회원가입 화면 구현

---

## Phase 3. 내 번호 기능

1. BE-018 UserLottoNumber Entity/Repository 구현
2. BE-019 로또 번호 검증기 구현
3. BE-020 내 로또 번호 목록 조회 API 구현
4. BE-021 내 로또 번호 상세 조회 API 구현
5. BE-022 내 로또 번호 저장 API 구현
6. BE-023 내 로또 번호 수정 API 구현
7. BE-024 내 로또 번호 삭제 API 구현
8. FE-018 내 번호 목록 화면 구현
9. FE-019 LottoNumberForm 공통 컴포넌트 구현
10. FE-020 번호 추가 화면 구현
11. FE-021 번호 상세 화면 구현
12. FE-022 번호 수정 화면 구현
13. FE-023 번호 삭제 기능 구현

---

## Phase 4. 당첨번호/결과 기능

1. BE-025 LottoDraw Entity/Repository 구현
2. BE-026 동행복권 당첨번호 API Client 구현
3. BE-027 당첨번호 외부 응답 Mapper 구현
4. BE-028 당첨번호 upsert 서비스 구현
5. BE-029 최신 회차 당첨번호 조회 API 구현
6. BE-030 특정 회차 당첨번호 조회 API 구현
7. BE-031 UserLottoResult Entity/Repository 구현
8. BE-032 LottoResultCalculator 구현
9. BE-033 내 특정 회차 당첨 결과 조회 API 구현
10. BE-034 내 저장 번호 즉시 당첨 확인 API 구현
11. FE-024 최신 회차 화면 구현
12. FE-025 회차 상세 화면 구현
13. FE-026 내 당첨 결과 화면 구현

---

## Phase 5. 배치/알림 기반

1. BE-036 BatchJobHistory Entity/Repository 구현
2. BE-037 BatchHistoryService 구현
3. BE-038 LottoDrawFetchBatchService 구현
4. BE-039 UserLottoResultBatchService 구현
5. BE-040 NotificationBatchService 기본 구조 구현
6. BE-041 WeeklyLottoBatchService 구현
7. BE-042 WeeklyLottoScheduler 구현
8. BE-043 Internal Batch API 구현
9. BE-044 UserNotificationSetting Entity/Repository 구현
10. BE-045 UserPushToken Entity/Repository 구현
11. BE-046 FCM 토큰 등록 API 구현
12. BE-048 알림 설정 조회 API 구현
13. BE-049 알림 설정 수정 API 구현
14. FE-027 알림 설정 화면 구현

---

## Phase 6. 테스트/정리

1. QA-001 백엔드 단위 테스트 작성
2. QA-004 당첨 결과 계산 테스트 작성
3. QA-002 인증 API 통합 테스트 작성
4. QA-003 로또 번호 API 통합 테스트 작성
5. QA-005 당첨번호 외부 API Client 테스트
6. QA-006 배치 흐름 테스트
7. OPS-001 백엔드 환경변수 정리
8. OPS-002 프론트엔드 환경변수 정리
9. OPS-003 Docker Compose 작성
10. OPS-004 README 작성

---

# 10. MVP 1차 완료 기준

MVP 1차는 아래 조건을 모두 만족하면 완료로 본다.

## 회원/인증

* 사용자가 이메일로 회원가입할 수 있다.
* 사용자가 이메일로 로그인할 수 있다.
* 로그인 성공 시 Access Token과 Refresh Token이 발급된다.
* 보호 API는 인증된 사용자만 접근할 수 있다.
* 사용자가 로그아웃할 수 있다.
* 사용자가 내 정보를 조회하고 수정할 수 있다.
* 사용자가 회원 탈퇴할 수 있다.

## 내 번호

* 사용자가 로또 번호 6개를 저장할 수 있다.
* 번호는 1~45 범위만 허용된다.
* 중복 번호는 저장할 수 없다.
* 저장 전 번호는 오름차순 정렬된다.
* 사용자가 저장 번호 목록을 조회할 수 있다.
* 사용자가 저장 번호를 수정할 수 있다.
* 사용자가 저장 번호를 삭제할 수 있다.

## 당첨번호

* 동행복권 당첨번호 API를 호출할 수 있다.
* 특정 회차 당첨번호를 DB에 저장할 수 있다.
* `drawStatus = NOT_DRAWN` 상태도 저장할 수 있다.
* `drawStatus = PRIZE_CONFIRMED` 상태에서 당첨번호와 당첨금이 저장된다.
* 최신 확정 회차를 조회할 수 있다.
* 특정 회차를 조회할 수 있다.

## 당첨 결과

* 사용자의 저장 번호와 당첨번호를 비교할 수 있다.
* 1~5등과 낙첨을 정확히 계산한다.
* 당첨금이 등수별로 매핑된다.
* 사용자가 내 당첨 결과를 조회할 수 있다.
* 사용자가 즉시 당첨 확인을 실행할 수 있다.

## 배치

* 매주 토요일 20:55 배치가 설정되어 있다.
* 배치가 당첨번호 API를 호출한다.
* `NOT_DRAWN`이면 후속 단계를 건너뛴다.
* `PRIZE_CONFIRMED`이면 사용자 당첨 결과 계산을 진행한다.
* 배치 이력이 저장된다.
* 이미 성공한 배치는 중복 실행되지 않는다.

## 알림 기반

* 사용자 알림 설정이 생성된다.
* 사용자가 알림 설정을 조회/수정할 수 있다.
* FCM 토큰을 저장할 수 있다.
* 알림 이력이 중복 방지 키와 함께 저장된다.

## 프론트엔드

* 모바일 웹에서 로그인/회원가입 화면이 동작한다.
* 모바일 웹에서 내 번호 CRUD 화면이 동작한다.
* 최신 회차 화면이 동작한다.
* 내 당첨 결과 화면이 동작한다.
* 설정/알림 설정 화면이 동작한다.
* 보호 라우트 접근 제어가 동작한다.
