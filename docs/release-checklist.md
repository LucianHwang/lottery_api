# 배포 체크리스트

모바일웹을 배포하는 순서다. 2026-12-30에 정리했다. 끝난 일은 `[x]`로 바꾸고, 정한 내용은 [decisions.md](decisions.md)에 적는다.

기능은 1차와 2차에서 계획한 화면까지 만들었다. 기능 범위와 3차 이후에 만들 것은 [mvp-scope.md](mvp-scope.md)에 있다.

## 진행 순서

외부에 공개하지 않고 먼저 배포해 본 다음 공개한다. 위에서부터 차례대로 한다.

| 단계 | 할 일 | 누가 | 끝난 기준 |
|--:|---|---|---|
| 1 | Lightsail 서버 만들고 동행복권 접속 시험 | 사용자 | 세 조회가 모두 `HTTP 200` |
| 2 | 도메인 준비 | 사용자 | `api.도메인`이 서버 IP를 가리킴 |
| 3 | 운영용 Supabase 만들기 | 사용자 | 접속 정보와 키를 준비함 |
| 4 | 배포할 코드 준비 | Claude, 병합은 사용자 확인 후 | `master`에 배포할 코드가 있음 |
| 5 | 백엔드 배포 | 함께 | `https://api.도메인/actuator/health`가 정상 |
| 6 | 운영 DB 채우기 | 함께 | 최신 회차와 전국 판매점이 있음 |
| 7 | 프론트엔드 배포 | 사용자 | `https://도메인`에서 회차가 보임 |
| 8 | 비공개 상태로 확인 | 사용자 | 토요일 배치까지 확인함 |
| 9~11 | 공개 준비 | 함께 | 약관, 메일, 마지막 확인을 마침 |

**1단계가 막히면 2단계로 가지 않는다.** 백엔드를 올릴 곳부터 다시 정해야 한다.

비밀번호와 Secret key는 채팅이나 저장소에 넣지 않고 서버에 직접 입력한다.

# 비공개 배포

## 1. Lightsail 서버와 동행복권 접속 시험

- [ ] Lightsail에서 인스턴스 만들기: 서울 리전, Linux, Ubuntu(OS 전용), 1GB $7(IPv4 포함)
- [ ] 고정 IP를 만들어 연결하기. 연결하면 IP가 바뀌므로 접속 시험보다 먼저 한다.
- [ ] **SSH를 사용하여 연결**로 터미널을 열고 아래 명령을 한 번만 실행하기. 짧은 시간에 여러 번 호출하면 한동안 막힌다.

  ```bash
  B=https://www.dhlottery.co.kr
  for p in "/lt645/selectPstLt645Info.do?srchStrLtEpsd=1200&srchEndLtEpsd=1200" "/wnprchsplcsrch/selectLtWnShp.do?srchWnShpRnk=all&srchLtEpsd=1200" "/prchsplcsrch/selectLtShp.do?l645LtNtslYn=Y&pageNum=1"; do
    curl -s -m 15 -A "Java-http-client/17" -w '\n[HTTP %{http_code}, %{time_total}s, %{size_download} bytes, %{content_type}]\n' "$B$p" | cut -c1-200
    sleep 3
  done
  ```

- [ ] 세 개 모두 `HTTP 200`이고 `{"resultCode"`로 시작하는지 확인하기. `HTTP 000`, `HTTP 403`, `<html`이 나오면 막힌 것이다.
  - 막히면 고정 IP를 바꿔 한 번 더 시험한다. 그래도 막히면 **인스턴스와 고정 IP를 삭제**하고 다른 곳을 찾는다. 중지만 하면 요금이 계속 나온다.
- [ ] AWS Budgets에서 월 $10을 넘으면 메일이 오게 하기

## 2. 도메인

화면은 `https://도메인`, API는 `https://api.도메인`으로 쓴다. HTTPS가 아니면 브라우저가 현재 위치를 알려주지 않는다.

- [ ] 도메인 사기
- [ ] Cloudflare에 도메인을 등록하고 네임서버를 Cloudflare로 바꾸기. 하위 도메인이 아닌 `도메인` 자체를 Pages에 연결하려면 필요하다.
- [ ] DNS에 `api`의 A 레코드를 추가해 서버의 고정 IP를 가리키게 하기. 프록시는 끈다(DNS only). HTTPS 인증서는 서버가 직접 받는다.

## 3. 운영용 Supabase

- [ ] 요금제 정하기. 무료로 시작하고 직접 백업하는 방법을 제안한 상태다. 무료는 활성 프로젝트가 2개까지고, 자동 백업이 없으며, 1주일 동안 활동이 없으면 멈춘다.
- [ ] 운영용 프로젝트 만들기. 개발용과 따로 두고 리전은 서울로 한다.
- [ ] Data API 끄기
- [ ] 비밀번호 최소 길이를 8로 바꾸기
- [ ] 이메일 확인(Confirm email)을 잠시 끄기. 메일 발송 서비스를 연결하는 10단계에서 다시 켠다.
- [ ] 아래 값을 비밀번호 관리 프로그램 같은 안전한 곳에 적어 두기

| 값 | 쓰는 곳 | 비밀값 |
|---|---|---|
| Session pooler 주소, 사용자 이름, DB 비밀번호 | 백엔드 | 비밀번호는 비밀값 |
| Secret key | 백엔드 | 비밀값 |
| 프로젝트 주소 | 백엔드, 프론트엔드 | 아님 |
| Publishable key | 프론트엔드 | 아님 |

## 4. 배포할 코드 준비

- [ ] `feature/web-deploy`를 `dev`에 합치기. 비밀번호 재설정을 닫은 커밋이 아직 `dev`에 없다.
- [ ] 서버 설정 파일 만들기
  - 웹 서버(Caddy): HTTPS 인증서를 받고 요청을 Spring Boot(8080)로 넘긴다.
  - 서비스 등록(systemd): 서버가 다시 켜져도 백엔드가 실행되게 한다. Java 메모리는 `-Xmx384m` 정도로 제한한다.
  - 백업 스크립트: 매일 `pg_dump`를 실행한다. 로그인 계정이 있는 `auth` 스키마도 포함하고, 서버 밖에도 보관한다.
- [ ] 백엔드 테스트와 프론트엔드 검사, 빌드 통과 확인
- [ ] `dev`를 `master`에 합치고 푸시하기. 배포는 `master`에서만 한다.

## 5. 백엔드 배포

- [ ] Lightsail 방화벽에서 80과 443 열기. 8080은 열지 않는다.
- [ ] 서버에 Java 17, Caddy, 스왑 2GB 준비하기
- [ ] 환경변수 넣기. 뜻은 [README](../README.md#환경변수)에 있다.

| 이름 | 값 |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | `jdbc:postgresql://Session-pooler-주소:5432/postgres?sslmode=require` |
| `DB_USERNAME`, `DB_PASSWORD` | 3단계에서 준비한 값 |
| `WEB_ORIGINS` | `https://도메인`. 끝에 `/`를 붙이지 않는다. |
| `SUPABASE_URL`, `SUPABASE_SECRET_KEY` | 3단계에서 준비한 값 |

- [ ] PC에서 `./gradlew build`로 만든 jar를 서버에 올리고 실행하기. 서버에서는 메모리가 부족할 수 있어 빌드하지 않는다. 처음 켤 때 Flyway가 테이블을 만든다.
- [ ] 서버는 한 대만 띄우기. 배치가 서버 안에서 돌아서 여러 대면 같은 수집을 함께 시작한다.
- [ ] `https://api.도메인/actuator/health`가 정상인지, `/swagger-ui.html`과 `/v3/api-docs`가 막혀 있는지 확인하기
- [ ] 백업 스크립트를 등록하고, 백업 파일이 만들어지는지 확인하기

## 6. 운영 DB 채우기

- [ ] 당첨번호와 당첨점(262회부터), 전국 판매점 넣기
  - 개발 DB의 `lotto_draws`, `lottery_stores`, `winning_stores`를 옮기면 동행복권을 다시 호출하지 않아도 된다. 회원과 저장 번호 테이블은 옮기지 않는다. ID까지 옮기므로 다음 ID 값(시퀀스)도 맞춘다.
  - 직접 수집하려면 [data-model.md](data-model.md)의 명령을 쓴다. 각각 30분 넘게 걸리고, 도중에 접속이 막힐 수 있다.
- [ ] 최신 회차까지 들어갔는지, 당첨점이 빠진 회차가 없는지 확인

## 7. 프론트엔드 배포

- [ ] 카카오 디벨로퍼스의 JavaScript SDK 도메인에 `https://도메인` 등록하기
- [ ] Cloudflare의 Workers & Pages에서 **Pages** 프로젝트를 만들고 GitHub 저장소 연결하기

| 항목 | 값 |
|---|---|
| 프로덕션 브랜치 | `master` |
| 루트 디렉터리 | `frontend` |
| 빌드 명령 | `npm run build` |
| 출력 디렉터리 | `dist` |

- [ ] 환경변수 넣기. 빌드할 때 파일 안에 들어가므로, 바꾸면 다시 배포해야 한다. 브라우저에 공개되므로 비밀값을 넣지 않는다.

| 이름 | 값 |
|---|---|
| `VITE_API_BASE_URL` | `https://api.도메인` |
| `VITE_SUPABASE_URL`, `VITE_SUPABASE_PUBLISHABLE_KEY` | 3단계에서 준비한 **운영용** 값 |
| `VITE_KAKAO_MAP_KEY` | 카카오맵 JavaScript 키 |

- [ ] Settings > Build > Branch control에서 미리보기 배포를 **None**으로 바꾸기. 미리보기 주소는 `WEB_ORIGINS`에 없어 API 호출이 막힌다.
- [ ] Custom domains에서 `도메인` 연결하기
- [ ] Supabase의 URL Configuration에서 Site URL을 `https://도메인`으로 바꾸기

이후에는 `master`에 푸시할 때마다 프론트엔드가 자동으로 빌드되고 배포된다. 백엔드는 자동으로 배포되지 않으므로 5단계처럼 jar를 다시 올린다. API가 바뀐 때는 백엔드를 먼저 배포한다.

## 8. 비공개 상태로 확인

- [ ] 회차, 지도 화면이 나오고 `/draws`와 `/map`을 바로 열거나 새로고침해도 나오는지
- [ ] 본인 계정으로 가입하고 번호를 저장하기
- [ ] 가입을 마치면 Supabase에서 **Allow new users to sign up**을 꺼 다른 사람이 가입하지 못하게 하기
- [ ] 실제 휴대폰에서 한 번씩 보기
- [ ] QR 탭으로 실제 로또 용지 등록하기. Android와 iPhone에서 후면 카메라가 켜지는지, 5게임보다 적게 산 용지와 추첨이 끝난 용지도 등록되는지 본다.
- [ ] 첫 토요일 20:55 배치가 끝난 뒤 `batch_job_history`에서 당첨번호 저장, 결과 계산, 당첨점 수집 확인. 결과와 당첨점이 몇 시에 올라오는지도 적어 둔다.
- [ ] 다음 달 1일 04:00 전국 판매점 수집 확인. 900번 넘게 이어서 호출하므로 도중에 막히는지 본다.
- [ ] 서버의 남은 메모리 확인. 부족하면 스냅샷을 만들어 2GB로 옮긴다.

# 공개 준비

## 9. 약관과 법률

기관의 답변이 늦을 수 있으므로 비공개로 쓰는 동안 먼저 시작한다.

- [ ] 위치정보 관련 신고가 필요한지 확인. 주변 판매점을 찾을 때 현재 위치의 좌표를 서버로 보낸다. 서버의 접속 기록에 좌표가 남는지도 함께 확인한다.
- [ ] 동행복권 이용약관 확인. 회차, 당첨점, 전국 판매점을 공개된 문서가 없는 API로 수집하고 있다.
- [ ] 탈퇴한 회원의 데이터를 보관할 기간 정하기
- [ ] 이용약관 글
- [ ] 개인정보 처리방침 글. 이메일, 닉네임, 저장한 번호, 현재 위치를 어떻게 쓰는지 적는다.
- [ ] 가입 화면의 약관 동의에 "보기" 버튼 추가 ([AgreementFields.tsx](../frontend/src/features/member/AgreementFields.tsx))

## 10. 메일과 가입

- [ ] 메일 발송 서비스(SMTP) 정하기. 가입 인증과 비밀번호 재설정 메일을 보낸다.
- [ ] 도메인을 인증하고 Supabase에 SMTP 연결하기
- [ ] 이메일 확인(Confirm email) 켜기
- [ ] Redirect URLs에 `https://도메인/reset-password` 추가하기
- [ ] 비밀번호 재설정 다시 열기. `features.ts`의 `PASSWORD_RESET_OPEN`을 `true`로 바꾼다.
- [ ] 새로 가입할 수 있게 **Allow new users to sign up** 다시 켜기
- [ ] 가입, 메일 인증, 로그인, 비밀번호 재설정, 탈퇴를 실제 메일로 해 보기. 개발 중에는 이메일 확인을 꺼 두었으므로 메일 안내 화면부터 다시 본다.

## 11. 공개하기 직전 확인

- [ ] 실제 휴대폰(iPhone Safari, Android Chrome)에서 모든 화면 보기. 지금까지는 PC 브라우저에서 폭만 줄여 확인했다.
- [ ] 휴대폰에서 현재 위치 허용과 거부, 길찾기, 전화 걸기
- [ ] 백업 파일로 복구해 보기. 직접 백업으로 충분한지, Supabase Pro로 바꿀지 정한다.
- [ ] 배치 실패나 서버 중단을 알 방법 정하기. 지금은 이력과 로그를 직접 봐야 안다.
