# LottoMate 에이전트 규칙

나만의 로또 번호를 저장하고 당첨 결과와 판매점을 확인하는 모바일웹 서비스다. React 모바일웹을 먼저 배포하고, 나중에 Capacitor로 감싸 앱으로 출시한다.

사용자는 Java와 Spring Boot에 익숙한 백엔드 개발자이고 React와 모바일 앱은 처음이다. 프론트엔드 변경은 이유를 짧게 설명한다.

## 구조

- `frontend/`: React + Vite + TypeScript. 정적 빌드(SPA)이며 SSR을 쓰지 않는다.
- `backend/`: Java 17, Spring Boot, Spring Security, JPA, Flyway, Gradle
- `docs/`: 설계 문서. `docs/archive/`는 예전 문서 보관용이라 수정하지 않는다.
- `docker-compose.yml`: 시험용 로컬 PostgreSQL 17. 개발과 운영 DB는 Supabase를 쓴다. `backend/.env`가 있으면 Supabase, 없으면 Docker DB에 접속한다. 새 Flyway 파일은 Docker DB에서 먼저 확인한다.

## 작업 전에 읽을 문서

- 무엇을 만드는지: `docs/app-description.md`, `docs/mvp-scope.md`
- 화면: `docs/screens.md`
- 테이블과 API: `docs/data-model.md`, `docs/api-draft.md`
- 확정된 결정과 보류한 제안: `docs/decisions.md`
- 배포 전에 남은 일: `docs/release-checklist.md`

`[제안 P번호]`가 붙은 내용은 아직 확정되지 않았다. 해당 기능을 만들기 전에 사용자에게 확인한다. 설계를 바꾸면 문서도 함께 고친다.

## 명령

| 할 일 | 위치 | 명령 |
|---|---|---|
| 시험용 로컬 DB 실행 | 루트 | `docker compose up -d --wait` |
| 백엔드 실행 | `backend/` | `./gradlew bootRun` |
| 백엔드 빌드와 테스트 | `backend/` | `./gradlew build` |
| 프론트엔드 실행 | `frontend/` | `npm run dev` |
| 프론트엔드 검사와 빌드 | `frontend/` | `npm run lint`, `npm run build` |
| API 타입 생성 (백엔드 실행 중) | `frontend/` | `npm run gen:api` |

## 공통 규칙

- 비밀값은 코드에 넣지 않는다. 접속 정보는 `application-local.yml`과 `application-prod.yml`로 나누고, 운영 값은 환경변수로만 받는다.
- `VITE_`로 시작하는 환경변수는 브라우저에 공개된다. 비밀값을 넣지 않는다.

## 백엔드 규칙

- 패키지는 도메인별로 나눈다(`com.lottomate.<도메인>`). 전역 설정과 공통 코드는 `common`에 둔다.
- 엔티티를 응답으로 직접 반환하지 않고 DTO를 사용한다.
- 연관관계는 LAZY로 두고, 목록을 조회할 때 N+1을 확인한다.
- 본인 데이터인지는 서비스 계층에서 항상 확인한다.
- 서버 CORS에 Capacitor origin(`capacitor://localhost`, `https://localhost`)을 허용한다.
- 로그인은 Supabase Auth가 하고 백엔드는 JWT를 검증만 한다. `members.id`는 토큰의 `sub`(UUID)이며 `auth.users`에 외래키를 걸지 않는다. Supabase Data API는 쓰지 않는다.
- 배치는 `batch` 패키지에 두고 `@Scheduled`로 실행한다. 스케줄러는 서비스를 호출만 하고 로직은 서비스에 둔다.

### Flyway

- 적용된 파일은 수정하지 않는다. 변경은 새 버전 파일로 추가한다.
- 파일은 `backend/src/main/resources/db/migration`에 `V번호__설명.sql`로 둔다.
- `ddl-auto`는 `validate`로 유지한다.

## 프론트엔드 규칙

- API 주소는 환경변수 `VITE_API_BASE_URL`로 관리하고 상대 경로로 호출하지 않는다. 앱에서는 화면과 서버의 주소가 다르기 때문이다.
- 폴더는 `pages`(화면), `features`(기능), `shared`(공통)로 나눈다.
- 서버 데이터는 TanStack Query로 다룬다.
- API 타입은 `npm run gen:api`로 만들고 직접 쓰거나 고치지 않는다.
- 화면을 만들거나 고칠 때는 루트의 `DESIGN.md`를 먼저 읽고 따른다. 색상이나 공통 부품을 바꾸면 `DESIGN.md`도 함께 고친다.
