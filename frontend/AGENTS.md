# LottoMate 프론트엔드

로또 번호를 저장하고 당첨 결과와 판매점을 확인하는 모바일웹이다. React + Vite + TypeScript + Tailwind로 만든 정적 SPA이며 SSR을 쓰지 않는다. 나중에 Capacitor로 감싸 앱으로 출시한다.

## 명령

| 할 일 | 명령 |
|---|---|
| 개발 서버 (http://localhost:5173) | `npm run dev` |
| 린트 | `npm run lint` |
| 타입 검사와 빌드 | `npm run build` |
| API 타입 생성 (백엔드 실행 중) | `npm run gen:api` |

- 코드를 고친 뒤에는 `npm run lint`와 `npm run build`를 통과시킨다. 자동 테스트는 아직 없다.
- 주소는 `http://localhost:5173`만 쓴다. 백엔드 CORS와 카카오맵이 이 주소만 허용해서, 포트를 바꾸거나 `127.0.0.1`로 열거나 `npm run preview`(4173)로 띄우면 API와 지도가 동작하지 않는다.
- 화면에 데이터가 나오려면 백엔드(`http://localhost:8080`)가 켜져 있어야 한다. 실행 방법은 [README](../README.md)에 있다.

## 함께 볼 문서

- 화면별 주소, 동작, 문구: [screens.md](../docs/screens.md)
- 색상, 글꼴, 공통 부품, 문구 쓰는 법: [DESIGN.md](../DESIGN.md). 화면을 만들거나 고치기 전에 읽는다.
- API와 에러 코드: [api-draft.md](../docs/api-draft.md)
- 확정된 결정과 보류한 제안: [decisions.md](../docs/decisions.md). `[제안 P번호]`가 붙은 기능은 만들기 전에 사용자에게 확인한다.

동작이나 디자인을 바꾸면 해당 문서도 함께 고친다.

## 구조

| 위치 | 내용 |
|---|---|
| `src/router.tsx` | 주소와 화면의 연결 |
| `src/pages/` | 화면. 주소 하나에 파일 하나 |
| `src/features/<기능>/` | 기능별 부품과 `api.ts`(서버 호출). `draws`, `member`, `numbers`, `results`, `scan`, `stores` |
| `src/shared/api/` | API 호출 함수와 생성된 타입 |
| `src/shared/auth/` | 로그인 상태와 Supabase 연결 |
| `src/shared/ui/` | 공통 부품. 새로 만들기 전에 먼저 찾아본다 |
| `src/shared/lib/` | 날짜와 숫자 표시, 방문 기록 등 공통 함수 |
| `src/index.css` | 색상과 글꼴의 원본(`@theme`) |

`shared`에서 `features`나 `pages`를 가져오지 않는다.

## 코드 규칙

- 상대 경로로 가져오고 확장자(`.ts`, `.tsx`)를 붙인다. 생성된 타입 `shared/api/schema`만 확장자 없이 쓴다.
- `export default` 대신 이름을 붙여 내보낸다.
- 주석은 한국어로, 코드만 봐서는 알 수 없는 이유를 적는다.
- 화면 제목은 화면 안에 `<title>`로 둔다. 하단 메뉴가 없는 입력 화면은 `FormLayout`이 대신 넣는다.
- 버튼과 입력 칸에는 보이는 글자나 `aria-label`로 이름을 준다.

### 서버 데이터

- 컴포넌트에서 `fetch`를 직접 부르지 않는다. `features/<기능>/api.ts`에 TanStack Query 훅을 만들고, 그 안에서 공개 API는 `apiGet`, 로그인이 필요한 API는 `authedRequest`를 쓴다. 두 함수는 응답의 `data`만 돌려주고, 서버가 오류로 답하면 `ApiError`를 던진다. `ApiError`가 아닌 오류는 연결 문제로 보고 다른 문구를 보여준다(`LoadError`).
- 특정 오류를 구분할 때는 문구가 아니라 `hasCode(error, '에러코드')`를 쓴다.
- 회원 데이터의 query key에는 사용자 ID를 넣는다. 다른 계정으로 로그인했을 때 앞사람의 데이터가 보이지 않게 하기 위해서다.
- 번호를 저장하거나 고치거나 지우면 번호 목록과 당첨 결과를 함께 무효화한다.
- `src/shared/api/schema.d.ts`는 생성 파일이라 직접 고치지 않는다. 타입이 맞지 않으면 `npm run gen:api`로 다시 만든다.

### 화면 상태

- 새로고침하거나 공유해도 남아야 하는 값은 주소에 둔다. 예: `/my/results?drawNo=`, `/map?storeId=`
- 뒤로 왔을 때 남아야 하는 값은 방문 기록에 둔다. `useHistoryState`를 쓴다.
- 화면을 옮긴 뒤 보여줄 문구는 `navigate(주소, { state: { toast: '문구' } })`로 넘긴다. `Toast`는 `AppLayout`의 화면과 번호 상세에만 있다.
- 왼쪽 위의 뒤로 가기는 `BackLink`를 쓴다. 앞 화면이 돌아갈 화면이면 보던 위치로, 주소를 직접 열었으면 `to`로 간다.

## 로그인

- 로그인, 가입, 토큰 갱신은 Supabase Auth가 한다. `supabase` 객체는 로그인에만 쓰고 데이터는 백엔드 API로만 가져온다.
- `useSession()`의 `undefined`는 확인하는 중, `null`은 로그인하지 않은 상태다. 둘을 같게 다루면 로그인한 사용자가 로그인 화면으로 튕긴다.
- 로그인이 필요한 화면은 `router.tsx`에서 `RequireMember` 아래에 둔다. 하단 메뉴가 없는 화면은 `framed` 쪽에 넣는다. 로그인하면 원래 보려던 화면으로 돌아간다.
- Supabase 계정과 백엔드 회원 정보는 따로 저장된다. 계정만 있고 회원 정보가 없으면(`MEMBER_NOT_REGISTERED`) `/signup/complete`로 보낸다.
- 로그아웃이나 탈퇴는 `flushSync`로 화면을 먼저 옮긴 다음 `signOut`을 부른다. 순서가 바뀌면 `RequireMember`가 로그인 화면으로 보낸다.

## 기기와 외부 서비스

- 휴대폰이 기준이다. 화면은 최대 480px이고, 320px과 390px 폭에서 확인한다.
- QR 탭과 카메라는 손가락으로 누르는 기기(`pointer: coarse`)에서만 나온다. PC에서 `/my/numbers/scan`을 열면 휴대폰에서 찍으라는 안내가 나오는 것이 정상이다.
- 카메라는 HTTPS나 `localhost`에서만 켜진다.
- 카카오맵은 지도가 필요한 화면에서만 내려받는다. 지도는 카카오 코드가 그리므로 React 상태가 바뀌면 effect에서 지도에 알려준다. 지도를 불러오지 못해도 목록과 검색은 동작해야 한다.
- 위치를 허용하지 않아도 지역 검색으로 지도를 쓸 수 있어야 한다.

## 환경변수

`.env.development`에 개발용 값이 있고, 필요한 이름과 설명은 `.env.example`에 있다. 하나라도 비어 있으면 화면이 뜨지 않는다(`src/shared/config/env.ts`).

- `VITE_`로 시작하는 값은 브라우저에 공개된다. 비밀값을 넣지 않는다.
- API는 상대 경로로 부르지 않는다. 앱에서는 화면과 서버의 주소가 다르기 때문이다.

## 데이터를 바꿀 때 주의할 점

로컬 화면도 개발용 Supabase에 연결된다. 가입하면 실제 계정이 만들어지고, 백엔드가 Supabase DB를 쓰고 있으면(`backend/.env`가 있을 때) 저장한 번호도 여러 PC가 함께 쓰는 DB에 남는다.

- 가입, 탈퇴, 비밀번호 재설정 메일은 사용자가 요청했을 때만 실제로 실행한다. 탈퇴는 되돌릴 수 없고, 메일은 시간당 2통까지만 나간다.
- 확인하려고 만든 번호는 끝나면 지운다. 원래 있던 데이터는 건드리지 않는다.
- 회차는 매주 토요일에 늘어난다. 최신 회차 번호나 날짜를 코드에 고정하지 않는다.
