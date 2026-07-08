# LottoMate 프론트엔드 Next.js 화면/라우팅 구조 설계서 v0.1

## 1. 문서 개요

이 문서는 LottoMate 프론트엔드의 화면 구조, 라우팅 구조, 폴더 구조, 컴포넌트 구조, 상태 관리, API 연동 방식, 모바일 웹/웹뷰 대응 방식을 정의한다.

LottoMate 프론트엔드는 React.js와 Next.js를 사용한다.
모바일 웹을 우선으로 제작하며, 향후 Android/iOS 앱에서 웹뷰로 띄울 수 있는 구조를 고려한다.

---

## 2. 프론트엔드 목표

LottoMate 프론트엔드의 주요 목표는 다음과 같다.

* 모바일에서 보기 편한 화면을 제공한다.
* 사용자가 이메일로 회원가입/로그인할 수 있다.
* 사용자가 자신만의 로또 번호를 저장하고 관리할 수 있다.
* 최신 회차 당첨번호와 내 번호 당첨 결과를 확인할 수 있다.
* 네이버 지도에서 주변 판매점과 당첨 판매점을 볼 수 있다.
* 위치 권한을 거부한 사용자도 지역 검색으로 판매점을 조회할 수 있다.
* 관심 위치를 저장하고 주변 당첨 판매점 알림을 설정할 수 있다.
* FCM 푸시 토큰 등록 및 알림 설정을 지원한다.
* 향후 앱 웹뷰에서 열렸을 때도 UI와 인증 흐름이 자연스럽게 동작하도록 설계한다.

---

## 3. 기술 스택

## 3.1 Core

* Next.js
* React
* TypeScript

## 3.2 Styling

추천 조합:

* Tailwind CSS
* CSS Modules 선택 가능
* 모바일 우선 반응형 디자인

LottoMate는 모바일 UI가 핵심이므로 Tailwind CSS 기반으로 빠르게 화면을 구성하는 방식이 잘 맞는다.

## 3.3 State Management

추천 조합:

* 서버 상태: TanStack Query
* 클라이언트 전역 상태: Zustand
* 폼 상태: React Hook Form
* 유효성 검증: Zod

### 서버 상태 예시

* 내 로또 번호 목록
* 최신 회차 당첨번호
* 당첨 판매점 리스트
* 주변 판매점 리스트
* 관심 위치 목록
* 알림 설정

### 클라이언트 전역 상태 예시

* 로그인 사용자 정보
* Access Token
* 현재 위치 좌표
* 지도 중심 좌표
* 지도 필터 상태
* 앱 웹뷰 여부

## 3.4 지도

* 네이버 지도 JavaScript API
* 지도 컴포넌트는 Client Component로 구현한다.
* 지도 SDK는 동적으로 로드한다.

## 3.5 Push

* Firebase Cloud Messaging
* 웹 푸시 권한 요청
* FCM 토큰 발급
* 백엔드 FCM 토큰 등록 API 연동
* Service Worker 구성

---

## 4. Next.js 라우팅 전략

Next.js App Router 기준으로 구성한다.

라우트는 크게 다음 그룹으로 나눈다.

* 공개 라우트
* 인증 라우트
* 로그인 후 접근 라우트
* 지도 중심 라우트
* 설정 라우트

권장 route group은 다음과 같다.

```text id="n1djg4"
app
├── (public)
│   ├── page.tsx
│   └── landing
│       └── page.tsx
│
├── (auth)
│   ├── login
│   │   └── page.tsx
│   ├── signup
│   │   └── page.tsx
│   └── forgot-password
│       └── page.tsx
│
├── (main)
│   ├── map
│   │   └── page.tsx
│   ├── draws
│   │   ├── page.tsx
│   │   └── [drawNo]
│   │       └── page.tsx
│   ├── stores
│   │   ├── winning
│   │   │   └── page.tsx
│   │   └── [storeId]
│   │       └── page.tsx
│   └── layout.tsx
│
├── (protected)
│   ├── my
│   │   ├── numbers
│   │   │   ├── page.tsx
│   │   │   ├── new
│   │   │   │   └── page.tsx
│   │   │   └── [lottoNumberId]
│   │   │       ├── page.tsx
│   │   │       └── edit
│   │   │           └── page.tsx
│   │   │
│   │   ├── results
│   │   │   └── page.tsx
│   │   │
│   │   └── locations
│   │       ├── page.tsx
│   │       ├── new
│   │       │   └── page.tsx
│   │       └── [locationId]
│   │           └── edit
│   │               └── page.tsx
│   │
│   └── settings
│       ├── page.tsx
│       ├── notifications
│       │   └── page.tsx
│       └── profile
│           └── page.tsx
│
├── layout.tsx
├── globals.css
└── providers.tsx
```

---

## 5. 최종 URL 구조

## 5.1 공개 화면

| URL              | 화면      | 설명                             |
| ---------------- | ------- | ------------------------------ |
| /                | 시작 화면   | 로그인 상태에 따라 /map 또는 /landing 이동 |
| /landing         | 랜딩 화면   | 서비스 소개                         |
| /login           | 로그인     | 이메일 로그인                        |
| /signup          | 회원가입    | 이메일 회원가입                       |
| /forgot-password | 비밀번호 찾기 | MVP 이후 구현 가능                   |

---

## 5.2 메인 화면

| URL               | 화면     | 인증 | 설명               |
| ----------------- | ------ | -- | ---------------- |
| /map              | 메인 지도  | 선택 | 주변 판매점 지도        |
| /draws            | 최신 회차  | 선택 | 최신 당첨번호          |
| /draws/[drawNo]   | 회차 상세  | 선택 | 특정 회차 당첨번호       |
| /stores/winning   | 당첨 판매점 | 선택 | 이번 회차 당첨 판매점 리스트 |
| /stores/[storeId] | 판매점 상세 | 선택 | 판매점 상세 및 당첨 이력   |

메인 지도, 최신 회차, 당첨 판매점 조회는 비로그인 사용자도 볼 수 있다.
내 번호 결과, 관심 위치 알림, 푸시 설정은 로그인 후 사용할 수 있다.

---

## 5.3 내 정보/내 번호 화면

| URL                              | 화면       | 인증 | 설명            |
| -------------------------------- | -------- | -- | ------------- |
| /my/numbers                      | 내 번호 목록  | 필요 | 저장한 번호 목록     |
| /my/numbers/new                  | 번호 추가    | 필요 | 로또 번호 저장      |
| /my/numbers/[lottoNumberId]      | 번호 상세    | 필요 | 번호 상세 및 최근 결과 |
| /my/numbers/[lottoNumberId]/edit | 번호 수정    | 필요 | 저장 번호 수정      |
| /my/results                      | 내 당첨 결과  | 필요 | 회차별 내 결과      |
| /my/locations                    | 관심 위치 목록 | 필요 | 저장 위치 목록      |
| /my/locations/new                | 관심 위치 추가 | 필요 | 위치 저장         |
| /my/locations/[locationId]/edit  | 관심 위치 수정 | 필요 | 위치 수정         |
| /settings                        | 설정       | 필요 | 설정 홈          |
| /settings/profile                | 내 정보 설정  | 필요 | 닉네임, 동의 상태    |
| /settings/notifications          | 알림 설정    | 필요 | 알림 종류별 설정     |

---

## 6. 화면별 상세 명세

# 6.1 시작 화면

## Route

```text id="tfzs7o"
/ 
```

## 역할

서비스 진입점이다.

사용자의 로그인 상태에 따라 이동한다.

* 로그인 상태: `/map`
* 비로그인 상태: `/landing`

## 구현 방식

`app/(public)/page.tsx`에서 인증 상태를 확인한다.

클라이언트에서 토큰 상태를 확인한 뒤 라우팅한다.

---

# 6.2 랜딩 화면

## Route

```text id="h576od"
/landing
```

## 주요 구성

* LottoMate 로고
* 서비스 핵심 소개
* “내 번호 저장하기” CTA
* “주변 판매점 보기” CTA
* 로그인 버튼
* 회원가입 버튼

## CTA 동작

| 버튼        | 이동                                     |
| --------- | -------------------------------------- |
| 내 번호 저장하기 | 로그인 상태면 /my/numbers/new, 비로그인이면 /login |
| 주변 판매점 보기 | /map                                   |
| 로그인       | /login                                 |
| 회원가입      | /signup                                |

---

# 6.3 로그인 화면

## Route

```text id="6rtdyk"
/login
```

## API

```text id="7cfr4s"
POST /api/v1/auth/login
```

## 주요 구성

* 이메일 입력
* 비밀번호 입력
* 로그인 버튼
* 회원가입 이동
* 비밀번호 찾기 이동

## 입력 검증

* 이메일 형식
* 비밀번호 필수

## 성공 동작

* Access Token 저장
* Refresh Token 저장
* 사용자 정보 저장
* 이전 페이지 또는 `/map`으로 이동

## 실패 메시지

* 이메일 또는 비밀번호가 일치하지 않습니다.
* 탈퇴한 회원입니다.
* 정지된 회원입니다.

---

# 6.4 회원가입 화면

## Route

```text id="llqh7y"
/signup
```

## API

```text id="x312zz"
POST /api/v1/auth/signup
```

## 주요 구성

* 이메일 입력
* 비밀번호 입력
* 비밀번호 확인 입력
* 닉네임 입력
* 이용약관 동의
* 개인정보 처리방침 동의
* 위치 기반 서비스 동의
* 푸시 알림 동의
* 회원가입 버튼

## 성공 동작

회원가입 성공 후 로그인 화면으로 이동한다.

추천 메시지:

```text id="4wxbxf"
회원가입이 완료되었습니다. 로그인해 주세요.
```

---

# 6.5 메인 지도 화면

## Route

```text id="97hvxg"
/map
```

## API

현재 위치 기준:

```text id="30fiat"
GET /api/v1/stores/nearby?lat={lat}&lng={lng}&radius={radius}
```

지역/키워드 검색:

```text id="glkctd"
GET /api/v1/stores/search?keyword={keyword}
```

## 주요 구성

* 상단 검색바
* 현재 위치 버튼
* 네이버 지도
* 판매점 마커
* 내 주변/지역 검색 결과 마커
* 하단 판매점 카드 리스트
* 반경 필터
* 당첨 횟수 필터
* 하단 탭바

## 화면 레이아웃

```text id="o241y2"
┌────────────────────────────┐
│ 검색바: 지역/판매점 검색        │
├────────────────────────────┤
│                            │
│        네이버 지도           │
│                            │
│      판매점 마커 표시         │
│                            │
├────────────────────────────┤
│ 하단 판매점 카드 리스트        │
├────────────────────────────┤
│ 하단 탭바                    │
└────────────────────────────┘
```

## 위치 권한 허용 플로우

1. 사용자가 `/map` 진입
2. 브라우저 위치 권한 요청
3. 권한 허용 시 현재 좌표 저장
4. 주변 판매점 API 호출
5. 지도 중심을 현재 위치로 이동
6. 판매점 마커 표시

## 위치 권한 거부 플로우

1. 위치 권한 거부
2. 지역 검색 UI 노출
3. 사용자가 지역명 입력
4. 판매점 검색 API 호출
5. 검색 결과 기준으로 지도 마커 표시

## 반경 옵션

* 1km
* 3km
* 5km
* 10km

## 마커 정보

마커 클릭 시 하단 카드 또는 바텀시트로 정보를 보여준다.

* 판매점명
* 주소
* 내 위치로부터 거리
* 1등 당첨 횟수
* 2등 당첨 횟수
* 최근 당첨 회차
* 상세 보기 버튼

---

# 6.6 최신 회차 화면

## Route

```text id="5kzz1j"
/draws
```

## API

```text id="fbm8gy"
GET /api/v1/draws/latest
```

## 주요 구성

* 회차 번호
* 추첨일
* 추첨 상태
* 당첨번호 6개
* 보너스 번호
* 1~5등 당첨금
* 내 번호 확인 버튼
* 당첨 판매점 보기 버튼

## drawStatus 표시

| drawStatus      | 화면 표시         |
| --------------- | ------------- |
| PRIZE_CONFIRMED | 당첨번호와 당첨금 표시  |
| NOT_DRAWN       | 아직 추첨 전입니다 표시 |

## 버튼 동작

| 버튼        | 동작                                 |
| --------- | ---------------------------------- |
| 내 번호 확인   | 로그인 상태면 /my/results, 비로그인이면 /login |
| 당첨 판매점 보기 | /stores/winning                    |

---

# 6.7 회차 상세 화면

## Route

```text id="y1dmrc"
/draws/[drawNo]
```

## API

```text id="7xbpve"
GET /api/v1/draws/{drawNo}
```

## 주요 구성

* 회차 번호
* 추첨일
* 당첨번호
* 보너스 번호
* 등수별 당첨금
* 해당 회차 당첨 판매점 보기
* 내 번호와 비교하기

---

# 6.8 내 번호 목록 화면

## Route

```text id="rplknk"
/my/numbers
```

## API

```text id="gk31zt"
GET /api/v1/my/lotto-numbers
```

## 인증

필요

## 주요 구성

* 저장 번호 목록
* 번호 추가 버튼
* 각 번호 카드
* 반복 확인 여부 표시
* 알림 여부 표시
* 최근 당첨 결과 요약

## 번호 카드 정보

* 번호 세트 이름
* 번호 6개
* 대상 회차
* 매주 반복 여부
* 알림 여부
* 수정 버튼
* 삭제 버튼
* 상세 보기

## Empty State

저장한 번호가 없을 때:

```text id="1qb1nr"
아직 저장한 로또 번호가 없어요.
나만의 번호를 저장하고 매주 당첨 결과를 확인해보세요.
```

---

# 6.9 번호 추가 화면

## Route

```text id="r5j8j2"
/my/numbers/new
```

## API

```text id="or9w7v"
POST /api/v1/my/lotto-numbers
```

## 주요 구성

* 번호 세트 이름 입력
* 번호 6개 입력
* 대상 회차 입력 또는 선택
* 매주 반복 확인 토글
* 메모 입력
* 당첨 결과 알림 토글
* 저장 버튼

## 입력 방식

MVP 1차에서는 수동 입력을 기본으로 한다.

각 번호 입력칸은 1~45 사이 숫자만 허용한다.

## 번호 검증

* 총 6개
* 1~45 범위
* 중복 불가
* 저장 전 오름차순 정렬

## 성공 동작

저장 후 `/my/numbers`로 이동한다.

---

# 6.10 번호 상세 화면

## Route

```text id="le9au5"
/my/numbers/[lottoNumberId]
```

## API

```text id="fa5xwm"
GET /api/v1/my/lotto-numbers/{lottoNumberId}
```

## 주요 구성

* 번호 세트 이름
* 저장 번호
* 메모
* 반복 확인 여부
* 알림 여부
* 최근 당첨 결과
* 회차별 결과 목록
* 수정 버튼
* 삭제 버튼

---

# 6.11 번호 수정 화면

## Route

```text id="cn2b3q"
/my/numbers/[lottoNumberId]/edit
```

## API

조회:

```text id="dfagss"
GET /api/v1/my/lotto-numbers/{lottoNumberId}
```

수정:

```text id="0oh7vj"
PATCH /api/v1/my/lotto-numbers/{lottoNumberId}
```

## 주요 구성

번호 추가 화면과 동일한 폼을 사용한다.

컴포넌트는 `LottoNumberForm`을 공통으로 사용한다.

---

# 6.12 내 당첨 결과 화면

## Route

```text id="t3zk5m"
/my/results
```

## API

최신 회차 조회:

```text id="w3nvee"
GET /api/v1/draws/latest
```

특정 회차 내 결과 조회:

```text id="clxhah"
GET /api/v1/draws/{drawNo}/my-results
```

즉시 확인:

```text id="zvh0ix"
POST /api/v1/draws/{drawNo}/check-my-numbers
```

## 주요 구성

* 회차 선택
* 최신 회차 당첨번호
* 내 번호별 결과
* 당첨 등수
* 일치 번호 개수
* 당첨금
* 즉시 확인 버튼

## 결과 카드 정보

* 번호 세트 이름
* 저장 번호
* 맞은 개수
* 보너스 일치 여부
* 등수
* 당첨금

## Empty State

```text id="mz41gd"
이 회차에 확인할 저장 번호가 없어요.
번호를 저장하면 당첨 결과를 확인할 수 있습니다.
```

---

# 6.13 이번 회차 당첨 판매점 화면

## Route

```text id="t6p06n"
/stores/winning
```

## API

```text id="9ec2bd"
GET /api/v1/stores/winning
```

## Query Parameters

* drawNo
* rank
* region
* lat
* lng
* sort
* page
* size

## 주요 구성

* 회차 선택
* 등수 필터
* 지역 필터
* 가까운 순 정렬
* 당첨 판매점 리스트
* 지도에서 보기 버튼

## 리스트 카드 정보

* 등수
* 판매점명
* 주소
* 전화번호
* 자동/수동/반자동
* 거리
* 지도 보기
* 상세 보기

---

# 6.14 판매점 상세 화면

## Route

```text id="2zbipe"
/stores/[storeId]
```

## API

```text id="kwl33e"
GET /api/v1/stores/{storeId}
```

## 주요 구성

* 판매점명
* 주소
* 전화번호
* 지도 미니뷰
* 1등 누적 당첨 횟수
* 2등 누적 당첨 횟수
* 최근 당첨 회차
* 당첨 이력
* 길찾기 버튼

## 길찾기 버튼

모바일 웹에서는 네이버 지도 앱 또는 웹 길찾기 링크로 연결한다.

---

# 6.15 관심 위치 목록 화면

## Route

```text id="zkd2eu"
/my/locations
```

## API

```text id="74gc77"
GET /api/v1/my/locations
```

## 주요 구성

* 저장 위치 목록
* 위치 추가 버튼
* 위치별 알림 반경
* 위치별 알림 설정
* 수정 버튼
* 삭제 버튼

## Empty State

```text id="0x05sn"
관심 위치를 저장하면 주변 당첨 판매점 알림을 받을 수 있어요.
```

---

# 6.16 관심 위치 추가 화면

## Route

```text id="omughx"
/my/locations/new
```

## API

```text id="82uckw"
POST /api/v1/my/locations
```

## 주요 구성

* 위치 이름
* 주소 검색
* 지도에서 위치 선택
* 반경 선택
* 알림 여부 토글
* 저장 버튼

## 위치 선택 방식

MVP에서는 주소 검색 또는 현재 위치 사용으로 구현한다.

* 현재 위치 사용
* 주소/지역 검색
* 지도에서 핀 이동

---

# 6.17 관심 위치 수정 화면

## Route

```text id="4arh7b"
/my/locations/[locationId]/edit
```

## API

수정:

```text id="48gmep"
PATCH /api/v1/my/locations/{locationId}
```

삭제:

```text id="l3oex3"
DELETE /api/v1/my/locations/{locationId}
```

## 주요 구성

관심 위치 추가 화면과 동일한 폼을 사용한다.

---

# 6.18 설정 화면

## Route

```text id="bp6s5u"
/settings
```

## 주요 구성

* 내 정보
* 알림 설정
* 위치 서비스 설정
* 푸시 권한 설정
* 로그아웃
* 회원 탈퇴

---

# 6.19 알림 설정 화면

## Route

```text id="v2t8ai"
/settings/notifications
```

## API

조회:

```text id="jo6y6z"
GET /api/v1/notifications/settings
```

수정:

```text id="ry9pkd"
PATCH /api/v1/notifications/settings
```

푸시 토큰 등록:

```text id="1rn6s1"
POST /api/v1/notifications/push-token
```

푸시 토큰 비활성화:

```text id="rkmjf4"
DELETE /api/v1/notifications/push-token
```

## 주요 구성

* 푸시 권한 상태
* 푸시 권한 요청 버튼
* 내 번호 당첨 결과 알림 토글
* 최신 회차 당첨번호 알림 토글
* 주변 당첨 판매점 알림 토글
* 서비스 공지 알림 토글

## 푸시 권한 플로우

1. 사용자가 푸시 권한 요청 버튼 클릭
2. 브라우저 알림 권한 요청
3. 권한 허용 시 FCM 토큰 발급
4. 백엔드에 FCM 토큰 등록
5. 알림 설정 활성화

---

# 6.20 내 정보 설정 화면

## Route

```text id="rp2lku"
/settings/profile
```

## API

조회:

```text id="yvdxpo"
GET /api/v1/users/me
```

수정:

```text id="vy6fiq"
PATCH /api/v1/users/me
```

탈퇴:

```text id="9c27sq"
DELETE /api/v1/users/me
```

## 주요 구성

* 이메일
* 닉네임
* 위치 기반 서비스 동의
* 푸시 알림 동의
* 저장 버튼
* 회원 탈퇴 버튼

---

## 7. 추천 폴더 구조

프론트엔드 루트 구조는 다음과 같이 구성한다.

```text id="o0j2dr"
src
├── app
│   ├── (public)
│   ├── (auth)
│   ├── (main)
│   ├── (protected)
│   ├── layout.tsx
│   ├── providers.tsx
│   └── globals.css
│
├── shared
│   ├── api
│   ├── components
│   ├── constants
│   ├── hooks
│   ├── lib
│   ├── styles
│   ├── types
│   └── utils
│
├── entities
│   ├── user
│   ├── lotto-number
│   ├── lotto-draw
│   ├── lotto-result
│   ├── store
│   ├── location
│   └── notification
│
├── features
│   ├── auth
│   ├── lotto-number
│   ├── lotto-result
│   ├── store-search
│   ├── map
│   ├── location
│   └── notification
│
└── widgets
    ├── bottom-navigation
    ├── app-header
    ├── map-view
    ├── store-bottom-sheet
    ├── lotto-draw-card
    └── lotto-number-form
```

이 구조는 Feature-Sliced Design 방식의 장점을 가져와서 화면, 기능, 공통 요소를 분리한다.

---

## 8. app 디렉터리 상세 구조

```text id="nh3gqc"
app
├── layout.tsx
├── providers.tsx
├── globals.css
│
├── (public)
│   ├── page.tsx
│   └── landing
│       └── page.tsx
│
├── (auth)
│   ├── layout.tsx
│   ├── login
│   │   └── page.tsx
│   ├── signup
│   │   └── page.tsx
│   └── forgot-password
│       └── page.tsx
│
├── (main)
│   ├── layout.tsx
│   ├── map
│   │   └── page.tsx
│   ├── draws
│   │   ├── page.tsx
│   │   └── [drawNo]
│   │       └── page.tsx
│   └── stores
│       ├── winning
│       │   └── page.tsx
│       └── [storeId]
│           └── page.tsx
│
└── (protected)
    ├── layout.tsx
    ├── my
    │   ├── numbers
    │   │   ├── page.tsx
    │   │   ├── new
    │   │   │   └── page.tsx
    │   │   └── [lottoNumberId]
    │   │       ├── page.tsx
    │   │       └── edit
    │   │           └── page.tsx
    │   ├── results
    │   │   └── page.tsx
    │   └── locations
    │       ├── page.tsx
    │       ├── new
    │       │   └── page.tsx
    │       └── [locationId]
    │           └── edit
    │               └── page.tsx
    └── settings
        ├── page.tsx
        ├── profile
        │   └── page.tsx
        └── notifications
            └── page.tsx
```

---

## 9. shared 구조

## 9.1 shared/api

백엔드 API 클라이언트를 둔다.

```text id="7m4fbf"
shared/api
├── api-client.ts
├── api-response.ts
├── auth-api.ts
├── user-api.ts
├── lotto-number-api.ts
├── draw-api.ts
├── store-api.ts
├── location-api.ts
└── notification-api.ts
```

## api-client.ts

공통 fetch 클라이언트다.

역할:

* Base URL 설정
* Authorization Header 주입
* 공통 응답 파싱
* 401 발생 시 토큰 재발급 시도
* 에러 응답 처리

```ts id="s2bjzq"
export async function apiClient<T>(
  path: string,
  options?: RequestInit
): Promise<T> {
  // baseUrl + path 조합
  // accessToken 주입
  // response 파싱
  // error 처리
}
```

---

## 9.2 shared/components

공통 UI 컴포넌트를 둔다.

```text id="kve6kx"
shared/components
├── Button.tsx
├── Input.tsx
├── NumberBadge.tsx
├── BottomSheet.tsx
├── Modal.tsx
├── Toast.tsx
├── Loading.tsx
├── EmptyState.tsx
├── ErrorState.tsx
├── Toggle.tsx
├── Select.tsx
└── PageContainer.tsx
```

---

## 9.3 shared/hooks

공통 훅을 둔다.

```text id="c8vjfs"
shared/hooks
├── use-current-location.ts
├── use-auth-guard.ts
├── use-toast.ts
├── use-bottom-sheet.ts
├── use-device-type.ts
├── use-webview.ts
└── use-debounce.ts
```

---

## 9.4 shared/lib

외부 SDK, 토큰, FCM, 지도 로더를 둔다.

```text id="wsb18n"
shared/lib
├── token-storage.ts
├── query-client.ts
├── naver-map-loader.ts
├── firebase.ts
├── fcm.ts
└── env.ts
```

---

## 9.5 shared/utils

공통 유틸을 둔다.

```text id="uy5pl8"
shared/utils
├── format-date.ts
├── format-money.ts
├── format-distance.ts
├── lotto-number.ts
├── validation.ts
└── class-name.ts
```

---

## 10. entities 구조

entities는 도메인 모델 타입과 API 응답 변환을 담당한다.

```text id="14exyq"
entities
├── user
│   ├── model
│   │   └── types.ts
│   └── api
│       └── queries.ts
│
├── lotto-number
│   ├── model
│   │   └── types.ts
│   └── api
│       └── queries.ts
│
├── lotto-draw
│   ├── model
│   │   └── types.ts
│   └── api
│       └── queries.ts
│
├── lotto-result
│   ├── model
│   │   └── types.ts
│   └── api
│       └── queries.ts
│
├── store
│   ├── model
│   │   └── types.ts
│   └── api
│       └── queries.ts
│
├── location
│   ├── model
│   │   └── types.ts
│   └── api
│       └── queries.ts
│
└── notification
    ├── model
    │   └── types.ts
    └── api
        └── queries.ts
```

---

## 11. features 구조

features는 사용자 액션 중심 기능을 담당한다.

```text id="b47crz"
features
├── auth
│   ├── login-form
│   ├── signup-form
│   └── logout-button
│
├── lotto-number
│   ├── create-lotto-number
│   ├── update-lotto-number
│   ├── delete-lotto-number
│   └── lotto-number-form
│
├── lotto-result
│   ├── check-my-numbers
│   └── result-card
│
├── store-search
│   ├── region-search-form
│   ├── nearby-store-filter
│   └── winning-store-filter
│
├── map
│   ├── current-location-button
│   ├── radius-filter
│   ├── store-marker-layer
│   └── map-center-controller
│
├── location
│   ├── create-location-form
│   ├── update-location-form
│   └── delete-location-button
│
└── notification
    ├── push-permission-button
    ├── notification-setting-form
    └── register-push-token
```

---

## 12. widgets 구조

widgets는 화면 단위 조합 컴포넌트다.

```text id="hinbn5"
widgets
├── app-header
│   └── AppHeader.tsx
│
├── bottom-navigation
│   └── BottomNavigation.tsx
│
├── map-view
│   ├── NaverMapView.tsx
│   └── NaverMapProvider.tsx
│
├── store-bottom-sheet
│   ├── StoreBottomSheet.tsx
│   └── StoreCard.tsx
│
├── lotto-draw-card
│   └── LottoDrawCard.tsx
│
├── lotto-number-form
│   └── LottoNumberForm.tsx
│
├── winning-store-list
│   └── WinningStoreList.tsx
│
└── settings-menu
    └── SettingsMenu.tsx
```

---

## 13. 레이아웃 설계

## 13.1 Root Layout

`app/layout.tsx`

역할:

* HTML 기본 구조
* 전역 CSS 로드
* Metadata 설정
* Providers 적용

```tsx id="99o9s7"
export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="ko">
      <body>
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
```

---

## 13.2 Providers

`app/providers.tsx`

역할:

* TanStack Query Provider
* Auth Provider
* Toast Provider
* Modal Provider

```tsx id="8e5bjr"
'use client';

export function Providers({ children }: { children: React.ReactNode }) {
  return (
    <QueryProvider>
      <AuthProvider>
        <ToastProvider>{children}</ToastProvider>
      </AuthProvider>
    </QueryProvider>
  );
}
```

---

## 13.3 Main Layout

`app/(main)/layout.tsx`

역할:

* 하단 탭바 포함
* 지도/회차/판매점 화면 공통 레이아웃

하단 탭 구성:

| 탭    | URL         |
| ---- | ----------- |
| 지도   | /map        |
| 회차   | /draws      |
| 내 번호 | /my/numbers |
| 설정   | /settings   |

---

## 13.4 Protected Layout

`app/(protected)/layout.tsx`

역할:

* 로그인 여부 확인
* 비로그인 사용자를 `/login`으로 이동
* 공통 상단 헤더/하단 탭 제공

---

## 14. 인증 상태 관리

## 14.1 Auth Store

Zustand 기반으로 구성한다.

```text id="x4k74w"
shared/stores/auth-store.ts
```

저장 상태:

```ts id="ncnstz"
type AuthState = {
  accessToken: string | null;
  user: User | null;
  isAuthenticated: boolean;
  setAuth: (accessToken: string, user: User) => void;
  clearAuth: () => void;
};
```

## 14.2 토큰 저장 전략

MVP에서는 다음 구조로 시작한다.

* Access Token: 메모리 또는 sessionStorage
* Refresh Token: localStorage 또는 secure cookie 구조 검토
* 로그아웃 시 토큰 제거
* 401 응답 시 refresh API 호출

앱 웹뷰 전환 시에는 네이티브 앱과 웹뷰 간 토큰 전달 정책을 별도 정의한다.

## 14.3 인증 가드

`useAuthGuard` 훅으로 보호 페이지 접근을 제어한다.

```ts id="4rb10a"
export function useAuthGuard() {
  // 인증 상태 확인
  // 비로그인 상태면 /login 이동
}
```

Protected Layout에서 이 훅을 사용한다.

---

## 15. API 클라이언트 설계

## 15.1 Base URL

환경변수로 관리한다.

```text id="0dkvdf"
NEXT_PUBLIC_API_BASE_URL=https://api.lottomate.com
```

로컬 개발:

```text id="ui2arf"
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```

## 15.2 공통 응답 타입

```ts id="qqc2e2"
export type ApiResponse<T> = {
  success: boolean;
  data: T;
  message: string | null;
  error?: {
    code: string;
    message: string;
    details?: Record<string, unknown>;
  };
};
```

## 15.3 페이지 응답 타입

```ts id="m7a0nb"
export type PageResponse<T> = {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
};
```

---

## 16. API 모듈 설계

## 16.1 Auth API

```ts id="pw2pa3"
export const authApi = {
  signup,
  login,
  refresh,
  logout,
};
```

## 16.2 Lotto Number API

```ts id="vf0roc"
export const lottoNumberApi = {
  getMyNumbers,
  getMyNumber,
  createMyNumber,
  updateMyNumber,
  deleteMyNumber,
};
```

## 16.3 Draw API

```ts id="u71nq3"
export const drawApi = {
  getLatestDraw,
  getDraw,
  getMyDrawResults,
  checkMyNumbers,
};
```

## 16.4 Store API

```ts id="tz0sc8"
export const storeApi = {
  getNearbyStores,
  searchStores,
  getStoreDetail,
  getWinningStores,
};
```

## 16.5 Location API

```ts id="exkqti"
export const locationApi = {
  getMyLocations,
  createLocation,
  updateLocation,
  deleteLocation,
};
```

## 16.6 Notification API

```ts id="tlr40g"
export const notificationApi = {
  registerPushToken,
  deletePushToken,
  getSettings,
  updateSettings,
  getHistory,
};
```

---

## 17. TanStack Query Key 설계

```ts id="jck414"
export const queryKeys = {
  me: ['me'],

  lottoNumbers: {
    all: ['lottoNumbers'],
    detail: (id: number) => ['lottoNumbers', id],
  },

  draws: {
    latest: ['draws', 'latest'],
    detail: (drawNo: number) => ['draws', drawNo],
    myResults: (drawNo: number) => ['draws', drawNo, 'myResults'],
  },

  stores: {
    nearby: (lat: number, lng: number, radius: number) =>
      ['stores', 'nearby', lat, lng, radius],
    search: (keyword: string) => ['stores', 'search', keyword],
    detail: (storeId: number) => ['stores', storeId],
    winning: (params: WinningStoreSearchParams) =>
      ['stores', 'winning', params],
  },

  locations: {
    all: ['locations'],
    detail: (id: number) => ['locations', id],
  },

  notifications: {
    settings: ['notifications', 'settings'],
    history: ['notifications', 'history'],
  },
};
```

---

## 18. 지도 기능 설계

## 18.1 지도 컴포넌트

```text id="wf7gsp"
widgets/map-view/NaverMapView.tsx
```

역할:

* 네이버 지도 SDK 로드
* 지도 인스턴스 생성
* 지도 중심 좌표 변경
* 마커 렌더링
* 마커 클릭 이벤트 처리

## 18.2 지도 상태

Zustand Store 예시:

```ts id="6p5mdw"
type MapState = {
  centerLat: number | null;
  centerLng: number | null;
  currentLat: number | null;
  currentLng: number | null;
  radius: number;
  selectedStoreId: number | null;
  setCurrentLocation: (lat: number, lng: number) => void;
  setCenter: (lat: number, lng: number) => void;
  setRadius: (radius: number) => void;
  selectStore: (storeId: number | null) => void;
};
```

## 18.3 지도 로딩 방식

네이버 지도 SDK는 브라우저 객체가 필요하므로 Client Component에서만 로드한다.

```tsx id="2s05yn"
'use client';

export function NaverMapView() {
  // script load
  // map init
  // marker render
}
```

## 18.4 마커 타입

판매점 마커는 상태별로 다르게 표시한다.

| 타입                    | 설명           |
| --------------------- | ------------ |
| DEFAULT_STORE         | 일반 판매점       |
| FIRST_WIN_STORE       | 1등 당첨 이력 판매점 |
| SECOND_WIN_STORE      | 2등 당첨 이력 판매점 |
| CURRENT_WINNING_STORE | 이번 회차 당첨 판매점 |
| SELECTED_STORE        | 선택된 판매점      |

---

## 19. 위치 권한 설계

## 19.1 useCurrentLocation

```ts id="ke79sc"
export function useCurrentLocation() {
  // navigator.geolocation 사용
  // 권한 허용/거부 상태 관리
  // 현재 위치 좌표 반환
}
```

## 19.2 위치 권한 상태

```ts id="1ix3f9"
type LocationPermissionStatus =
  | 'UNKNOWN'
  | 'GRANTED'
  | 'DENIED'
  | 'PROMPT';
```

## 19.3 권한 거부 시 UI

위치 권한이 거부되면 다음 UI를 보여준다.

```text id="rlc9qy"
현재 위치를 사용할 수 없어요.
지역명을 검색해서 주변 판매점을 찾아보세요.
```

검색창 placeholder:

```text id="h0fiwf"
예: 서울 강남구, 부산 해운대구, 판교역
```

---

## 20. 푸시 알림 설계

## 20.1 Service Worker

FCM 웹 푸시를 위해 public 디렉터리에 Service Worker 파일을 둔다.

```text id="c43uk8"
public/firebase-messaging-sw.js
```

## 20.2 Firebase 초기화

```text id="d9k6iw"
shared/lib/firebase.ts
shared/lib/fcm.ts
```

## 20.3 푸시 권한 요청 흐름

1. 사용자가 알림 설정 화면 진입
2. 푸시 권한 상태 확인
3. 권한 요청 버튼 클릭
4. 브라우저 알림 권한 요청
5. FCM 토큰 발급
6. 백엔드 `POST /api/v1/notifications/push-token` 호출
7. 알림 설정 저장

## 20.4 웹뷰 대응

앱 웹뷰에서는 브라우저 Web Push가 제한될 수 있다.
향후 앱에서는 네이티브에서 FCM 토큰을 발급하고, 웹뷰에 토큰을 전달하는 방식으로 확장한다.

웹뷰 확장을 위해 `appType` 값을 미리 구분한다.

| appType     | 의미       |
| ----------- | -------- |
| MOBILE_WEB  | 모바일 브라우저 |
| WEBVIEW_APP | 앱 웹뷰     |
| NATIVE_APP  | 네이티브 앱   |

---

## 21. 번호 입력 폼 설계

## 21.1 LottoNumberForm

```text id="g16y16"
widgets/lotto-number-form/LottoNumberForm.tsx
```

번호 추가와 번호 수정에서 공통 사용한다.

## Props

```ts id="a17iof"
type LottoNumberFormProps = {
  mode: 'create' | 'edit';
  defaultValues?: LottoNumberFormValues;
  onSubmit: (values: LottoNumberFormValues) => Promise<void>;
};
```

## Form Values

```ts id="lp3t4j"
type LottoNumberFormValues = {
  title: string;
  numbers: number[];
  targetDrawNo?: number;
  repeatWeekly: boolean;
  memo?: string;
  notificationEnabled: boolean;
};
```

## UX 정책

* 번호 입력 시 자동 포커스 이동
* 중복 번호 즉시 표시
* 1~45 범위 밖 숫자 입력 차단
* 저장 시 오름차순 정렬
* 반복 확인 토글이 켜지면 대상 회차 입력 비활성화

---

## 22. 당첨번호 표시 컴포넌트

## 22.1 LottoBall

```text id="04dfv5"
shared/components/NumberBadge.tsx
```

번호 공 표시용 컴포넌트다.

Props:

```ts id="t0lxjz"
type NumberBadgeProps = {
  number: number;
  variant?: 'normal' | 'bonus' | 'matched';
};
```

## 22.2 LottoDrawCard

```text id="rbh51m"
widgets/lotto-draw-card/LottoDrawCard.tsx
```

표시 정보:

* 회차
* 추첨일
* 당첨번호
* 보너스 번호
* 당첨금 요약

---

## 23. 당첨 판매점 리스트 설계

## 23.1 WinningStoreList

```text id="q72guh"
widgets/winning-store-list/WinningStoreList.tsx
```

## 주요 구성

* 필터 영역
* 리스트
* 무한 스크롤 또는 페이지네이션
* Empty State
* 로딩 스켈레톤

## 필터

```ts id="h0ittr"
type WinningStoreFilter = {
  drawNo?: number;
  rank?: 1 | 2;
  region?: string;
  sort?: 'RANK_ASC' | 'DISTANCE_ASC' | 'REGION_ASC';
};
```

---

## 24. 하단 탭바 설계

## 24.1 BottomNavigation

```text id="d1zujp"
widgets/bottom-navigation/BottomNavigation.tsx
```

## 탭 구성

| 이름   | URL         | 아이콘      |
| ---- | ----------- | -------- |
| 지도   | /map        | map      |
| 회차   | /draws      | lotto    |
| 내 번호 | /my/numbers | ticket   |
| 설정   | /settings   | settings |

## 동작

현재 URL 기준으로 active 상태를 표시한다.

모바일 하단 safe-area를 고려한다.

```css id="5iho5g"
padding-bottom: env(safe-area-inset-bottom);
```

---

## 25. 모바일 웹뷰 대응 설계

## 25.1 Safe Area

iOS 웹뷰 대응을 위해 하단 영역에 safe-area를 반영한다.

적용 대상:

* 하단 탭바
* 바텀시트
* 고정 CTA 버튼
* 모달 하단 버튼

## 25.2 Viewport

`layout.tsx` 또는 metadata에서 모바일 viewport를 설정한다.

```ts id="13xims"
export const viewport = {
  width: 'device-width',
  initialScale: 1,
  maximumScale: 1,
  userScalable: false,
};
```

## 25.3 WebView Bridge 확장

향후 앱 웹뷰 확장을 위해 다음 구조를 고려한다.

```text id="srwi0v"
window.LottoMateBridge
```

예상 기능:

* 네이티브 FCM 토큰 전달
* 앱 버전 전달
* 플랫폼 정보 전달
* 외부 브라우저 열기
* 네이티브 지도 앱 열기

프론트에서는 `useWebView` 훅으로 웹뷰 여부를 감지한다.

---

## 26. 환경변수 설계

```text id="7v98ru"
NEXT_PUBLIC_API_BASE_URL=
NEXT_PUBLIC_NAVER_MAP_CLIENT_ID=
NEXT_PUBLIC_FIREBASE_API_KEY=
NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN=
NEXT_PUBLIC_FIREBASE_PROJECT_ID=
NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=
NEXT_PUBLIC_FIREBASE_APP_ID=
NEXT_PUBLIC_FIREBASE_VAPID_KEY=
```

민감한 값은 서버 환경변수로 관리한다.
브라우저에 노출되는 값은 `NEXT_PUBLIC_` 접두사가 붙는다.

---

## 27. 에러 처리 UX

## 27.1 공통 에러 표시

API 에러는 Toast 또는 화면 내 ErrorState로 표시한다.

| 상황       | 표시 방식            |
| -------- | ---------------- |
| 저장 실패    | Toast            |
| 로그인 실패   | Form Error       |
| 목록 조회 실패 | ErrorState       |
| 지도 로딩 실패 | 지도 영역 ErrorState |
| 위치 권한 거부 | 안내 배너            |
| 푸시 권한 거부 | 설정 화면 안내         |

## 27.2 에러 메시지 예시

로그인 실패:

```text id="eh6usr"
이메일 또는 비밀번호를 확인해 주세요.
```

번호 저장 실패:

```text id="4lw8cj"
번호는 1부터 45 사이에서 중복 없이 6개를 입력해 주세요.
```

지도 로딩 실패:

```text id="2r23d3"
지도를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.
```

위치 권한 거부:

```text id="vmry4l"
현재 위치를 사용할 수 없어요. 지역 검색으로 판매점을 찾아보세요.
```

---

## 28. 로딩/빈 상태 설계

## 28.1 Skeleton

사용 화면:

* 메인 지도 하단 판매점 리스트
* 내 번호 목록
* 최신 회차 카드
* 당첨 판매점 리스트
* 판매점 상세

## 28.2 Empty State

내 번호 없음:

```text id="8a875t"
저장한 번호가 아직 없어요.
나만의 번호를 저장하고 매주 당첨 결과를 확인해보세요.
```

당첨 판매점 없음:

```text id="0qczy9"
이 회차의 당첨 판매점 정보가 아직 없어요.
```

관심 위치 없음:

```text id="f1dkm8"
관심 위치를 저장하면 주변 당첨 판매점 알림을 받을 수 있어요.
```

---

## 29. 접근성 설계

## 29.1 기본 원칙

* 버튼에는 명확한 label 제공
* 아이콘 버튼은 aria-label 제공
* 번호 공은 색상만으로 의미를 전달하지 않음
* 폼 오류는 입력 필드 아래 텍스트로 제공
* 바텀시트와 모달은 포커스 이동 관리

## 29.2 예시

```tsx id="prh5r5"
<button aria-label="현재 위치로 이동">
  <LocationIcon />
</button>
```

---

## 30. MVP 단계별 프론트 구현 범위

## 30.1 MVP 1차

### 화면

* 로그인
* 회원가입
* 내 번호 목록
* 번호 추가
* 번호 상세
* 번호 수정
* 최신 회차
* 내 당첨 결과
* 알림 설정 일부
* 내 정보 설정

### 기능

* 이메일 회원가입
* 이메일 로그인
* JWT 인증 처리
* 내 번호 CRUD
* 최신 회차 조회
* 특정 회차 조회
* 내 번호 당첨 결과 조회
* 즉시 당첨 확인
* FCM 토큰 등록 UI 구조
* 알림 설정 UI 구조

---

## 30.2 MVP 2차

### 화면

* 메인 지도
* 판매점 상세
* 지역 검색

### 기능

* 네이버 지도 연동
* 현재 위치 기반 주변 판매점 조회
* 위치 권한 거부 시 지역 검색
* 판매점 마커
* 판매점 하단 카드
* 판매점 상세 조회

---

## 30.3 MVP 3차

### 화면

* 이번 회차 당첨 판매점 리스트
* 관심 위치 목록
* 관심 위치 추가
* 관심 위치 수정

### 기능

* 당첨 판매점 리스트
* 회차/등수/지역 필터
* 가까운 순 정렬
* 관심 위치 저장
* 관심 위치 알림 설정
* 주변 당첨 판매점 알림 설정

---

## 30.4 MVP 4차

### 화면

* 텍스트 번호 입력 보조
* QR 번호 입력
* OCR 결과 확인

### 기능

* 텍스트에서 번호 파싱
* QR 인식 결과 검증
* OCR 인식 결과 검증
* 인식된 번호 저장 폼 연결

예상 라우트:

```text id="djr05y"
/my/numbers/scan
/my/numbers/parse-text
```

---

## 31. 화면 구현 우선순위

## 31.1 1순위

1. 프로젝트 초기 세팅
2. 공통 레이아웃
3. 공통 API 클라이언트
4. 공통 응답/에러 처리
5. 로그인
6. 회원가입
7. 인증 상태 관리

## 31.2 2순위

1. 내 번호 목록
2. 번호 추가
3. 번호 수정
4. 번호 상세
5. 번호 삭제
6. 최신 회차 화면
7. 내 당첨 결과 화면

## 31.3 3순위

1. 네이버 지도 로더
2. 지도 화면
3. 현재 위치 버튼
4. 주변 판매점 조회
5. 판매점 마커
6. 하단 판매점 카드
7. 지역 검색

## 31.4 4순위

1. 당첨 판매점 리스트
2. 판매점 상세
3. 관심 위치 목록
4. 관심 위치 추가/수정
5. 알림 설정
6. FCM 토큰 등록

## 31.5 5순위

1. QR 번호 입력
2. 텍스트 번호 입력
3. OCR 결과 확인
4. 저장 폼 연결

---

## 32. 코딩 Agent 작업 지시용 요약

코딩 Agent에게는 다음 순서로 프론트엔드 구현을 지시한다.

```text id="pnue8k"
1. Next.js + TypeScript 프로젝트를 생성한다.
2. src/app 기반 App Router 구조를 만든다.
3. Tailwind CSS를 설정한다.
4. app/providers.tsx에 QueryClientProvider와 AuthProvider를 구성한다.
5. shared/api/api-client.ts에 공통 API 클라이언트를 만든다.
6. shared/components에 Button, Input, Toast, Modal, BottomSheet, EmptyState, Loading 컴포넌트를 만든다.
7. auth feature에 로그인/회원가입 폼을 구현한다.
8. Zustand 기반 auth-store를 만들고 로그인 성공 시 토큰과 사용자 정보를 저장한다.
9. protected layout에서 인증 가드를 적용한다.
10. lotto-number feature에 내 번호 목록, 추가, 상세, 수정, 삭제 화면을 만든다.
11. draw entity와 API 모듈을 만들고 최신 회차/특정 회차 화면을 구현한다.
12. my-results 화면에서 내 번호 당첨 결과 조회와 즉시 확인 기능을 구현한다.
13. notification feature에 알림 설정 화면과 FCM 토큰 등록 UI를 만든다.
14. MVP 2차에서 NaverMapView를 만들고 /map 화면에 연동한다.
15. 위치 권한 허용 시 /stores/nearby API를 호출한다.
16. 위치 권한 거부 시 /stores/search API를 호출하는 지역 검색 UI를 제공한다.
17. MVP 3차에서 /stores/winning, /my/locations 화면을 구현한다.
18. MVP 4차에서 QR/OCR/텍스트 번호 입력 보조 화면을 추가한다.
```

---

## 33. 최종 화면 목록 요약

| 화면        | URL                              | MVP |
| --------- | -------------------------------- | --- |
| 시작        | /                                | 1차  |
| 랜딩        | /landing                         | 1차  |
| 로그인       | /login                           | 1차  |
| 회원가입      | /signup                          | 1차  |
| 메인 지도     | /map                             | 2차  |
| 최신 회차     | /draws                           | 1차  |
| 회차 상세     | /draws/[drawNo]                  | 1차  |
| 내 번호 목록   | /my/numbers                      | 1차  |
| 번호 추가     | /my/numbers/new                  | 1차  |
| 번호 상세     | /my/numbers/[lottoNumberId]      | 1차  |
| 번호 수정     | /my/numbers/[lottoNumberId]/edit | 1차  |
| 내 당첨 결과   | /my/results                      | 1차  |
| 당첨 판매점    | /stores/winning                  | 3차  |
| 판매점 상세    | /stores/[storeId]                | 2차  |
| 관심 위치 목록  | /my/locations                    | 3차  |
| 관심 위치 추가  | /my/locations/new                | 3차  |
| 관심 위치 수정  | /my/locations/[locationId]/edit  | 3차  |
| 설정        | /settings                        | 1차  |
| 내 정보 설정   | /settings/profile                | 1차  |
| 알림 설정     | /settings/notifications          | 1차  |
| QR/텍스트 입력 | /my/numbers/scan                 | 4차  |
