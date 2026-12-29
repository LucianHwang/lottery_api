# LottoMate

나만의 로또 번호를 저장하고, 매주 당첨 결과와 주변 당첨 판매점을 확인할 수 있는 위치 기반 로또 관리 서비스다. React 모바일웹으로 먼저 배포하고, 나중에 Capacitor로 감싸 앱으로 출시한다.

1차(계정, 내 번호, 당첨번호, 결과)와 2차(지도, 판매점)의 화면을 만들었고, 다음은 모바일웹 배포다. 남은 일은 [배포 체크리스트](docs/release-checklist.md)에, 기능 범위와 순서는 [MVP 범위](docs/mvp-scope.md)에 있다.

## 구성

| 위치 | 내용 |
|---|---|
| `frontend/` | React, Vite, TypeScript, Tailwind |
| `backend/` | Java 17, Spring Boot, Spring Security, JPA, Flyway |
| `docs/` | 설계 문서. 예전 문서는 `docs/archive/`에 있다 |
| `docker-compose.yml` | 시험용 로컬 PostgreSQL 17 |

## 로컬에서 실행하기

필요한 것: Java 17, Node.js 22.12 이상. 시험용 DB를 쓸 때만 Docker

1. `backend/.env.example`을 `backend/.env`로 복사하고 개발용 Supabase DB의 주소와 비밀번호를 넣는다. PC마다 한 번만 하면 된다. `.env`는 Git에 올라가지 않는다.

   ```bash
   cp backend/.env.example backend/.env
   ```

2. 백엔드를 실행한다. 시작할 때 Flyway가 새 테이블을 만든다.

   ```bash
   cd backend && ./gradlew bootRun
   ```

3. 다른 터미널에서 프론트엔드를 실행한다.

   ```bash
   cd frontend && npm install && npm run dev
   ```

| 주소 | 내용 |
|---|---|
| http://localhost:5173 | 화면 |
| http://localhost:8080/swagger-ui.html | API 문서 |
| http://localhost:8080/actuator/health | 백엔드 상태 |

### 한 번에 켜고 끄기

위의 1번을 마쳤으면 파일 하나로 켜고 끌 수 있다. Windows에서는 탐색기에서 더블클릭하고, Mac에서는 터미널에서 실행한다.

| | Windows | Mac |
|---|---|---|
| 켜기 | `start-dev.bat` | `./start-dev.sh` |
| 끄기 | `stop-dev.bat` | `./stop-dev.sh` |

* 켤 때는 준비될 때까지 기다리고, 이미 쓰고 있는 포트면 건너뛴다.
* 끌 때는 이 폴더에서 켠 두 서버만 끈다. 시험용 Docker DB는 끄지 않는다.
* 서버 로그는 Windows에서는 새로 열린 창에, Mac에서는 `/tmp/lottomate-backend.log`와 `/tmp/lottomate-frontend.log`에 나온다.

### 시험용 Docker DB

개발용 Supabase DB는 여러 PC가 함께 쓴다. 테이블을 바꾸는 작업은 Docker DB에서 먼저 확인한다. `backend/.env`의 이름을 잠시 바꾸고 백엔드를 켜면 Docker DB에 접속한다.

```bash
docker compose up -d --wait
```

`docker compose down`으로 멈춘다. 데이터는 남아 있으며, `-v`를 붙이면 데이터까지 지워진다.

## 로그인 연결하기

회차 화면은 그냥 볼 수 있지만, 가입과 로그인에는 Supabase 프로젝트가 필요하다.

1. [Supabase](https://supabase.com)에서 프로젝트를 만든다.
2. 로그인 설정(Sign In / Providers)에서 이메일 확인(Confirm email)을 끄고, Email 항목에서 비밀번호 최소 길이를 8로 바꾼다. 이메일 확인은 공개 배포 전에 다시 켠다. Data API는 꺼 둔다.
3. 비밀번호 재설정 메일의 링크가 화면으로 돌아오게 한다. Authentication의 URL Configuration에서 Redirect URLs에 `http://localhost:5173/reset-password`를 추가한다. 공개할 때는 실제 화면 주소로 추가한다. 기본 메일은 시간당 2통이고 프로젝트 팀원에게만 발송된다.
4. 프로젝트 주소를 `frontend/.env.development`의 `VITE_SUPABASE_URL`과 `backend/src/main/resources/application-local.yml`의 `app.supabase.url`에 똑같이 넣는다.
5. Publishable key를 `frontend/.env.development`의 `VITE_SUPABASE_PUBLISHABLE_KEY`에 넣는다.
6. 백엔드와 프론트엔드를 다시 실행한다.

프로젝트 주소와 Publishable key는 브라우저에 공개되는 값이다. Secret key는 회원 탈퇴 때 계정을 삭제하는 데만 쓰며 `backend/.env`의 `SUPABASE_SECRET_KEY`에만 넣는다. 다른 파일이나 `VITE_`로 시작하는 값에는 넣지 않는다. `service_role` key는 쓰지 않는다.

## 지도 연결하기

지도 화면에는 카카오맵 JavaScript 키가 필요하다. 키가 비어 있으면 화면이 뜨지 않는다.

1. [카카오 디벨로퍼스](https://developers.kakao.com)에서 앱을 만든다. 무료 한도는 계정에서 카카오맵을 처음 켠 앱에만 주어진다.
2. 앱의 카카오맵 > 사용 설정에서 상태를 ON으로 바꾼다. 무료 한도 안에서는 비즈월렛을 연결하지 않아도 된다.
3. 앱 설정 > 앱 > 플랫폼 키에서 JavaScript 키를 고르고, JavaScript SDK 도메인에 `http://localhost:5173`을 등록한다. 공개할 때는 실제 화면 주소도 등록한다.
4. JavaScript 키를 `frontend/.env.development`의 `VITE_KAKAO_MAP_KEY`에 넣는다.

JavaScript 키는 브라우저에 공개되는 값이고, 등록한 도메인에서만 동작한다. REST API 키와 Admin 키는 넣지 않는다.

## 환경변수

로컬에서는 `backend/.env`와 위의 로그인 연결 말고는 설정할 것이 없다. 운영에서는 아래 값이 필요하다.

| 위치 | 이름 | 설명 |
|---|---|---|
| backend | `SPRING_PROFILES_ACTIVE` | `prod` |
| backend | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Supabase DB 접속 정보 |
| backend | `WEB_ORIGINS` | 웹 화면 주소. 여러 개면 쉼표로 구분 |
| backend | `SUPABASE_URL` | Supabase 프로젝트 주소. 로그인 토큰을 확인할 때 쓴다 |
| backend | `SUPABASE_SECRET_KEY` | Supabase Secret key. 회원 탈퇴 때 계정을 삭제하는 데 쓴다. 비밀값 |
| frontend | `VITE_API_BASE_URL` | 백엔드 주소. 빌드할 때 필요 |
| frontend | `VITE_SUPABASE_URL`, `VITE_SUPABASE_PUBLISHABLE_KEY` | Supabase 프로젝트 주소와 공개 키. 빌드할 때 필요 |
| frontend | `VITE_KAKAO_MAP_KEY` | 카카오맵 JavaScript 키. 빌드할 때 필요 |

## 문서

- [애플리케이션 설명](docs/app-description.md)
- [MVP 범위](docs/mvp-scope.md)
- [화면 목록](docs/screens.md)
- [엔티티와 테이블](docs/data-model.md)
- [API 초안](docs/api-draft.md)
- [결정 사항과 제안](docs/decisions.md)
- [배포 체크리스트](docs/release-checklist.md)
