# LottoMate

나만의 로또 번호를 저장하고, 매주 당첨 결과와 주변 당첨 판매점을 확인할 수 있는 위치 기반 로또 관리 서비스다. React 모바일웹으로 먼저 배포하고, 나중에 Capacitor로 감싸 앱으로 출시한다.

지금은 실행 가능한 뼈대까지 만든 상태다. 만들 기능과 순서는 [MVP 범위](docs/mvp-scope.md)에 있다.

## 구성

| 위치 | 내용 |
|---|---|
| `frontend/` | React, Vite, TypeScript, Tailwind |
| `backend/` | Java 17, Spring Boot, Spring Security, JPA, Flyway |
| `docs/` | 설계 문서. 예전 문서는 `docs/archive/`에 있다 |
| `docker-compose.yml` | 로컬 PostgreSQL 17 |

## 로컬에서 실행하기

필요한 것: Java 17, Node.js 22.12 이상, Docker

1. DB를 실행한다.

   ```bash
   docker compose up -d --wait
   ```

2. 백엔드를 실행한다. 시작할 때 Flyway가 테이블을 만든다.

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

DB는 `docker compose down`으로 멈춘다. 데이터는 남아 있으며, `-v`를 붙이면 데이터까지 지워진다.

## 환경변수

로컬에서는 따로 설정할 것이 없다. 운영에서는 아래 값이 필요하다.

| 위치 | 이름 | 설명 |
|---|---|---|
| backend | `SPRING_PROFILES_ACTIVE` | `prod` |
| backend | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Supabase DB 접속 정보 |
| backend | `WEB_ORIGINS` | 웹 화면 주소. 여러 개면 쉼표로 구분 |
| frontend | `VITE_API_BASE_URL` | 백엔드 주소. 빌드할 때 필요 |

## 문서

- [애플리케이션 설명](docs/app-description.md)
- [MVP 범위](docs/mvp-scope.md)
- [화면 목록](docs/screens.md)
- [엔티티와 테이블](docs/data-model.md)
- [API 초안](docs/api-draft.md)
- [결정 사항과 제안](docs/decisions.md)
