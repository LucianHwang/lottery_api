---
name: LottoMate
description: 내 로또 번호를 저장하고 토요일 추첨 결과를 확인하는 모바일웹
colors:
  brand: "#4a2a6b"
  brand-tint: "#f3eff7"
  ink: "#1f1a26"
  sub: "#5f5769"
  line: "#e6e1eb"
  band: "#f3f1f5"
  outline: "#b9afc4"
  field: "#8b8198"
  error: "#b42318"
  success: "#0f766e"
  white: "#ffffff"
  ball-1: "#f5c518"
  ball-11: "#2669d6"
  ball-21: "#cc3a26"
  ball-31: "#68707c"
  ball-41: "#2a7f3c"
typography:
  display:
    fontFamily: "IBM Plex Sans KR, Apple SD Gothic Neo, Malgun Gothic, sans-serif"
    fontSize: "28px"
    fontWeight: 700
    lineHeight: 1.3
  headline:
    fontFamily: "IBM Plex Sans KR, Apple SD Gothic Neo, Malgun Gothic, sans-serif"
    fontSize: "20px"
    fontWeight: 700
    lineHeight: 1.4
  section:
    fontFamily: "IBM Plex Sans KR, Apple SD Gothic Neo, Malgun Gothic, sans-serif"
    fontSize: "19px"
    fontWeight: 700
  title:
    fontFamily: "IBM Plex Sans KR, Apple SD Gothic Neo, Malgun Gothic, sans-serif"
    fontSize: "17px"
    fontWeight: 600
  body:
    fontFamily: "IBM Plex Sans KR, Apple SD Gothic Neo, Malgun Gothic, sans-serif"
    fontSize: "16px"
    fontWeight: 400
    lineHeight: 1.5
  caption:
    fontFamily: "IBM Plex Sans KR, Apple SD Gothic Neo, Malgun Gothic, sans-serif"
    fontSize: "15px"
    fontWeight: 400
  note:
    fontFamily: "IBM Plex Sans KR, Apple SD Gothic Neo, Malgun Gothic, sans-serif"
    fontSize: "14px"
    fontWeight: 400
  tab:
    fontFamily: "IBM Plex Sans KR, Apple SD Gothic Neo, Malgun Gothic, sans-serif"
    fontSize: "13px"
    fontWeight: 500
rounded:
  skeleton: "8px"
  filter: "10px"
  control: "12px"
  dialog: "16px"
  ball: "9999px"
spacing:
  xs: "4px"
  sm: "10px"
  md: "12px"
  lg: "16px"
  gutter: "20px"
  xl: "24px"
components:
  button-primary:
    backgroundColor: "{colors.brand}"
    textColor: "{colors.white}"
    typography: "{typography.title}"
    rounded: "{rounded.control}"
    height: "52px"
  button-danger:
    backgroundColor: "{colors.error}"
    textColor: "{colors.white}"
    typography: "{typography.title}"
    rounded: "{rounded.control}"
    height: "52px"
  button-outline:
    textColor: "{colors.ink}"
    rounded: "{rounded.control}"
    padding: "0 24px"
    height: "50px"
  text-field:
    backgroundColor: "{colors.white}"
    textColor: "{colors.ink}"
    typography: "{typography.body}"
    rounded: "{rounded.control}"
    padding: "0 14px"
    height: "52px"
  filter-button:
    textColor: "{colors.ink}"
    rounded: "{rounded.filter}"
    padding: "0 14px"
    height: "44px"
  filter-button-selected:
    backgroundColor: "{colors.brand-tint}"
    textColor: "{colors.brand}"
    rounded: "{rounded.filter}"
    padding: "0 14px"
    height: "44px"
  ball-large:
    rounded: "{rounded.ball}"
    size: "46px"
  ball-small:
    typography: "{typography.caption}"
    rounded: "{rounded.ball}"
    size: "32px"
  dialog:
    backgroundColor: "{colors.white}"
    textColor: "{colors.ink}"
    rounded: "{rounded.dialog}"
    padding: "24px 20px 20px"
  toast:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.white}"
    rounded: "{rounded.control}"
    padding: "14px 16px"
---

# Design System: LottoMate

화면을 만들거나 고칠 때 따르는 디자인 규칙이다. 위쪽 표(frontmatter)는 디자인 도구가 읽는 값이고, 아래 글은 그 값을 어디에 왜 쓰는지 설명한다.

색상과 글꼴의 원본은 [index.css](frontend/src/index.css)의 `@theme`이다. 값을 바꾸면 이 문서도 함께 고친다. 화면마다 무엇을 보여줄지는 [screens.md](docs/screens.md)에 있다.

## Overview

**Creative North Star: "토요일 추첨 방송"**

추첨 방송에서 눈길이 가는 것은 굴러 나온 공이다. LottoMate에서도 번호 공이 주인공이다. 화면에서 여러 색을 쓰는 것은 공뿐이고, 배경과 글자와 버튼은 흰색, 먹색, 보라색으로 물러나 있다.

방송처럼 순서도 분명하다. 당첨번호를 먼저 보여주고, 내 번호가 몇 개 맞았는지, 얼마를 받는지를 차례로 알려준다. 활기는 추첨번호와 결과를 보여주는 순간에 쓰고, 번호를 저장하거나 설정을 바꾸는 화면은 조용하게 둔다.

당첨은 금액으로 알린다. 등수와 상관없이 당첨금을 크고 진하게 보여주고, 축하하는 색 배경이나 효과는 넣지 않는다.

> 추첨번호를 보여주는 순간의 활기(예: 공이 차례로 나타나는 움직임)는 방향만 정했다. 아직 만들지 않았으므로, 만들기 전에 사용자에게 확인한다.

**Key Characteristics:**

- 휴대폰 폭의 흰 화면 하나에 내용을 위에서 아래로 쌓는다.
- 카드 대신 얇은 선과 회색 띠로 내용을 나눈다. 판매점의 당첨 횟수만 예외다.
- 색이 있는 번호 공, 보라색 큰 버튼 하나, 나머지는 먹색 글자.
- 누르는 곳은 크고(44px 이상) 글자는 짧다.

## Colors

보랏빛이 도는 무채색 위에 보라색 하나와 공 다섯 색을 쓴다.

### Primary

- **brand** (#4a2a6b): 화면에서 가장 중요한 버튼, 선택된 메뉴와 탭, 당첨된 등수와 금액, 키보드 초점 테두리.
- **brand-tint** (#f3eff7): 선택된 등수 버튼과 내 번호 화면의 당첨 결과 안내 배경.

### Neutral

- **ink** (#1f1a26): 기본 글자. 토스트의 배경, 확인 창 뒤를 덮는 색(55%).
- **sub** (#5f5769): 날짜, 설명, 낙첨, 선택하지 않은 메뉴.
- **field** (#8b8198): 입력 칸과 아직 고르지 않은 번호 자리의 테두리.
- **outline** (#b9afc4): 보조 버튼, 고르지 않은 번호 버튼, 맞지 않은 공의 테두리.
- **line** (#e6e1eb): 목록 사이의 1px 선.
- **band** (#f3f1f5): 화면 바깥 배경, 구역을 나누는 8px 띠, 스켈레톤.

### Status

- **error** (#b42318): 입력 오류 문구와 테두리, 삭제나 탈퇴처럼 되돌릴 수 없는 버튼.
- **success** (#0f766e): 입력하는 동안 맞았다고 알리는 문구. 41~45번 공의 초록과 헷갈리지 않게 청록에 가깝다. 버튼, 테두리, 당첨 표시에는 쓰지 않는다.

### Lotto Balls

| 번호 | 색 | 공 안의 글자 |
|---|---|---|
| 1~10 | ball-1 (#f5c518) | ink |
| 11~20 | ball-11 (#2669d6) | 흰색 |
| 21~30 | ball-21 (#cc3a26) | 흰색 |
| 31~40 | ball-31 (#68707c) | 흰색 |
| 41~45 | ball-41 (#2a7f3c) | 흰색 |

### Named Rules

**The 공의 색 Rule.** 공 다섯 색은 로또 번호에만 쓴다. 버튼, 배경, 아이콘에 쓰면 번호로 잘못 읽힌다. 색은 `ballColor()`로만 정한다.

**The 맞은 번호 Rule.** 결과에서는 맞은 번호만 색을 칠하고, 나머지는 테두리만 남긴다. 색을 볼 수 없는 사람을 위해 맞은 번호를 글로도 읽어 준다.

**The 읽히는 색 Rule.** 글자와 배경의 대비는 4.5:1 이상으로 한다. 지금 가장 낮은 조합이 공 안의 흰 글자로 5.0:1이다. `outline`(2.1:1)과 `line`(1.3:1)은 글자에 쓰지 않고, 테두리만으로 알아봐야 하는 입력 칸에는 `field`(3.7:1)를 쓴다.

## Typography

**글꼴:** IBM Plex Sans KR 하나만 쓴다. 없으면 Apple SD Gothic Neo, Malgun Gothic 순서로 쓴다. 굵기는 400, 500, 600, 700이다.

### Hierarchy

| 역할 | 크기 / 굵기 | 쓰는 곳 |
|---|---|---|
| display | 28px / 700 | 화면 제목(`h1`), 당첨금 합계, 판매점의 당첨 횟수 |
| headline | 20px / 700 | 안내와 확인 창의 제목, 결과 요약 |
| section | 19px / 700 | 화면 안의 구역 제목, 큰 공의 숫자 |
| title | 17px / 600 | 목록의 이름, 큰 버튼. 등수와 선택된 탭은 700 |
| body | 16px / 400 | 본문, 입력 칸. 입력 칸의 이름은 600 |
| caption | 15px / 400 | 날짜, 도움말, 오류 문구, 작은 공의 숫자 |
| note | 14px / 400 | 세금 뺀 금액, 판매점 주소, 입력 규칙. 입력 확인 문구는 500 |
| tab | 13px / 500 | 하단 메뉴. 선택되면 700 |

### Named Rules

**The 입력 16px Rule.** 입력 칸의 글자는 16px보다 작게 하지 않는다. 더 작으면 iPhone의 Safari가 화면을 멋대로 확대한다.

**The 한글 줄바꿈 Rule.** 단어 중간에서 줄을 바꾸지 않는다(`word-break: keep-all`). 가운데 정렬한 설명은 `text-balance`로 줄 길이를 맞춘다. 사용자가 적은 긴 이름은 목록에서 `truncate`로 줄이고, 상세 화면에서는 모두 보여준다.

**The 숫자 정렬 Rule.** 표의 숫자는 오른쪽에 맞추고 `tabular-nums`를 쓴다.

## Layout

- 화면은 최대 480px 폭으로 가운데에 둔다. 넓은 화면에서도 열을 늘리지 않는다.
- 좌우 여백은 20px이다. 제목, 공, 버튼의 왼쪽 끝을 모두 이 선에 맞춘다.
- 자주 쓰는 간격은 4, 10, 12, 16, 20, 24px이다. 이름과 설명처럼 붙어 있는 정보는 0~4px, 버튼 사이는 10px, 입력 칸 사이는 16px이다.
- 입력 화면의 저장 버튼은 아래에 고정한다. 하단 메뉴와 고정 버튼에는 `env(safe-area-inset-bottom)`을 더한다.
- 320px 폭까지 가로로 넘치지 않아야 한다. 359px 이하에서는 작은 공을 28px로 줄이고, 347px 이하에서는 번호판을 한 줄에 6개로 바꾼다.

화면 틀은 두 가지다.

| 틀 | 쓰는 곳 | 하단 메뉴 |
|---|---|---|
| `AppLayout` | 회차, 내 번호, 설정처럼 둘러보는 화면 | 있음 |
| `FormLayout` | 로그인, 번호 추가처럼 한 가지 일에 집중하는 화면 | 없음 |

### Named Rules

**The 44px Rule.** 누르는 곳은 가로세로 44px 이상으로 한다. 그림이 작으면 여백으로 채운다.

**The 버튼 하나 Rule.** 보라색으로 채운 버튼은 한 화면에 하나만 둔다. 다음 할 일이 무엇인지 바로 보이게 한다.

## Elevation & Depth

지금 화면에는 그림자와 그라데이션이 없다. 깊이는 색으로만 나타낸다.

- 목록의 줄은 `line` 색 1px 선으로 나눈다.
- 성격이 다른 구역은 `band` 색 8px 띠로 나눈다.
- 확인 창은 뒤 화면을 `ink` 55%로 덮어서 띄운다.
- 고정된 하단 메뉴와 버튼은 흰 배경과 위쪽 1px 선으로 내용과 구분한다.

## Shapes

- **원:** 번호에만 쓴다. 공, 번호 버튼, 비어 있는 번호 자리(2px 점선). 지도의 내 위치 점(18px, ink)만 예외다.
- **12px:** 버튼, 입력 칸, 안내 상자, 토스트, 당첨 횟수 카드.
- **10px:** 목록을 거르는 44px 높이의 작은 버튼과 선택 칸(`SmallSelect`).
- **16px:** 확인 창.
- **8px:** 스켈레톤.
- **아이콘:** 24px, 선 두께 2px, 끝이 둥근 선 그림. 속을 채운 그림은 선택된 하단 탭에만 쓴다. 색은 옆 글자와 같게 한다. 화살표는 `ChevronIcon`을 돌려서 쓴다.

## Components

공통 부품은 [shared/ui](frontend/src/shared/ui)에 있다. 새로 만들기 전에 먼저 찾아본다.

### Buttons

| 종류 | 부품 | 모양 | 쓰는 곳 |
|---|---|---|---|
| 주 버튼 | `SubmitButton`, `PrimaryLink`, `FilledButton` | 52px, 보라 배경 | 저장, 화면에서 가장 중요한 이동 |
| 작은 주 버튼 | 없음 | 44px, 16px 글자 | 제목 옆의 번호 추가 |
| 위험 버튼 | `SubmitButton danger`, `FilledButton danger` | 52px, 빨강 배경 | 삭제, 탈퇴, 입력을 버리고 나가기 |
| 보조 버튼 | `OutlineButton`, `OutlineLink` | 50px, 테두리만 | 다시 시도, 더 보기. 주 버튼과 나란히 두면 `large`(52px) |
| 글자 버튼 | 없음 | 44px 높이, 15px 글자 | 비밀번호를 잊으셨나요?, 당첨금과 당첨점 보기 |

- 모양은 [buttonClass.ts](frontend/src/shared/ui/buttonClass.ts)에서만 정한다. 동작하는 버튼은 `Button`, 화면을 옮기는 버튼은 `Link`로 끝나는 부품을 쓴다.
- 처리하는 동안에는 눌리지 않게 막고 60%로 흐리게 한다. 폼을 보내는 버튼은 글자도 "잠시만 기다려 주세요"로 바꾼다.
- 키보드 초점은 보라색 3px 테두리다. 화면 폭을 꽉 채우는 줄과 탭은 잘리지 않게 테두리를 안쪽에 그린다(`-outline-offset-3`).

### Lotto Balls (대표 부품)

`LottoBalls`가 번호 6개를 한 줄로 보여준다. 당첨번호면 `+`와 보너스 번호를 붙인다.

- **large:** 최대 46px. 화면 폭에 고르게 펼친다. 회차의 당첨번호처럼 한 화면의 주인공일 때 쓴다.
- **small:** 32px, 간격 6px. 목록에서 쓴다.

### Number Picker

1~45를 7열로 놓은 44px 원 버튼이다. 고르면 그 번호의 공 색으로 채워지고, 위쪽 6자리에 작은 수부터 들어간다. 위의 공이나 번호판을 다시 누르면 빠진다. 도움말은 몇 개 남았는지 계속 알려준다.

### Inputs

`TextField`는 이름을 칸 위에, 입력 규칙을 이름 옆에, 오류를 칸 아래에 둔다. 이름을 칸 안의 흐린 글자(placeholder)로 대신하지 않는다. 지도의 검색 칸만 예외다. 오류가 있으면 테두리와 문구를 `error`로 바꾼다. 비밀번호 확인처럼 입력하는 동안 바로 알려줄 결과는 `check`로 이름 옆에 둔다. 맞으면 문구만 `success`로, 틀리면 문구와 테두리를 `error`로 보여주고, 같은 내용을 칸 아래에 또 적지 않는다. 라디오와 체크박스는 22px 보라색이고, 줄 전체(44px)를 누를 수 있다.

### Map

- **판매점 표시:** 모서리가 둥근 사각형에 꼬리를 단다. 동그라미와 공의 색은 번호로 읽히므로 쓰지 않는다. 안에는 가게 그림을 넣는다. 일반 판매점은 흰 배경에 `sub` 선, 이번 회차 당첨점은 보라 배경에 흰 선이고 오른쪽 위에 별을 붙인다. 고른 판매점은 `ink` 배경에 흰 선으로 바꾸고 64px로 키운다. 별은 그대로 둔다. 흰색은 일반, 보라색은 이번 회차, 먹색은 선택이라는 뜻으로만 쓴다. 그림은 [markerImage.ts](frontend/src/features/stores/markerImage.ts)에서만 그린다.
- **묶음:** 보라 배경의 44px 사각형에 개수를 적는다.
- **작은 지도:** 판매점 상세에서 176px 높이로 화면 폭을 채운다. 움직이지 않고, 전체가 지도 화면으로 가는 링크다. 오른쪽 아래의 "지도에서 보기"로 누를 수 있음을 알린다.
- **지도 위의 버튼:** 44px 높이, 흰 배경, `outline` 테두리. 지도 위에서도 그림자를 쓰지 않는다.
- **검색 칸:** 48px 높이. 지도를 넓게 보여주려고 이름을 칸 위에 두지 않는다. 돋보기 버튼과 예시로 알려주고, 스크린리더에는 `aria-label`로 이름을 준다.

### QR Camera

`QrCamera`가 하단 메뉴를 뺀 화면 전체에 카메라를 보여준다. 가운데에 흰 3px 테두리의 네모를 두고, 네모 바깥은 `ink` 70%로 덮는다. 흰 용지를 비춰도 글자가 읽히게 하기 위해서다. 글자는 흰색이고 제목과 안내 한 줄만 둔다. 어두운 배경은 카메라 화면에만 쓰고, 읽은 다음의 결과와 안내는 흰 화면으로 돌아간다.

### Lists

카드로 감싸지 않고 화면 폭을 채우는 줄로 만든다. 위아래 16px 여백에 1px 선을 긋는다. 누르면 다른 화면으로 가는 줄은 오른쪽 화살표를, 펼쳐지는 줄은 아래쪽 화살표를 붙인다. 로그아웃처럼 바로 실행되는 줄에는 붙이지 않는다. 당첨점 목록은 줄이 아니라 오른쪽 끝의 지도 핀(`MapPinIcon`, `brand`, 누르는 영역 44px)이 지도로 가는 링크다. 핀은 지도로 간다는 뜻으로만 쓴다.

### Win Count Card

`WinCountCard`가 판매점의 1등, 2등 당첨 횟수를 보여준다. 흰 배경에 `line` 테두리 한 장이고, 가운데 1px 선으로 1등과 2등을 나눈다. 숫자는 28px `brand`, 이름은 15px `sub`다. 지도의 판매점 정보에서는 아래 줄에 최근 당첨을 "1255회 2등"처럼 문장 없이 적는다. 당첨된 적이 없으면 카드를 그리지 않고 한 문장으로 알린다. 숫자를 한눈에 비교하는 곳이라 카드를 쓴 것이므로, 다른 내용까지 카드로 감싸지 않는다.

### Navigation

- **하단 메뉴:** 58px 높이. 아이콘 아래에 이름을 둔다. 선택된 탭은 속을 채운 아이콘, 보라색 굵은 글자, 위쪽의 보라색 3px 선으로 나타낸다. `brand`와 `sub`는 둘 다 어두워서 색만 바꾸면 구분되지 않는다. 아이콘은 [TabIcons.tsx](frontend/src/shared/ui/TabIcons.tsx)와 `MapPinIcon`에 있다. QR 탭은 손가락으로 누르는 기기에서만 보여주고(`pointer-coarse`), 나머지 탭이 폭을 고르게 나눠 갖는다.
- **뒤로:** 왼쪽 위의 `BackLink`를 쓴다. 보던 위치로 돌아가는 동작이 들어 있으므로 직접 만들지 않는다.
- **탭:** 48px 높이. 선택된 탭 아래에 보라색 3px 선을 긋는다. 좌우 화살표 키로 옮긴다.

### Dialog and Toast

- **`Dialog`:** 되돌릴 수 없는 일을 하기 전이나, 할 수 없는 이유를 알릴 때만 쓴다. 제목은 질문으로, 설명은 무엇이 사라지는지로 쓴다. 왼쪽은 지금 상태를 지키는 버튼, 오른쪽은 실행하는 버튼이다. 실패하면 창을 닫지 않고 안에서 알린다.
- **`Toast`:** 화면을 옮기면서 끝난 일을 3초 동안 알려준다. 실패는 토스트로 알리지 않고, 저장 버튼 위나 입력 칸 아래처럼 다시 시도할 곳 옆에 남겨 둔다. 토스트는 사라지면 다시 볼 수 없기 때문이다.

### Loading, Empty, Error

- **기다릴 때:** 나올 내용과 비슷한 모양의 스켈레톤을 쓴다. 깜빡임은 `motion-safe`로 두어 움직임을 줄인 사용자에게는 멈춰 보인다.
- **비었을 때:** 무엇이 없는지와 다음에 할 일을 적고 버튼을 하나 둔다.
- **실패했을 때:** `LoadError`를 쓴다. 서버 오류와 인터넷 문제의 문구가 다르고, 다시 시도 버튼이 들어 있다.

## Do's and Don'ts

### Do:

- **Do** 색은 `index.css`의 이름(`text-brand`, `border-line`)으로 쓴다.
- **Do** 당첨금은 합계를 28px 보라색으로 보여주고, 세금을 뗀 금액은 "약"을 붙여 작게 적는다.
- **Do** 색으로 구분한 정보는 글자로도 적는다. 예: 등수, 낙첨, "3개 맞음".
- **Do** 새 움직임은 `motion-safe`로 감싸고, 움직임 없이도 내용이 모두 보이게 한다.
- **Do** 320px과 390px 폭에서 확인한다.

### Don't:

- **Don't** 화면 코드에 색상 값(`#4a2a6b`)을 직접 적지 않는다.
- **Don't** 공의 다섯 색을 번호가 아닌 곳에 쓰지 않는다.
- **Don't** 당첨을 색 배경이나 효과로 축하하지 않는다. 금액만 크게 보여준다.
- **Don't** 같은 버튼 모양을 화면마다 다시 적지 않는다. `shared/ui`의 부품을 쓴다.
- **Don't** 되돌릴 수 있는 일에 빨간 버튼을 쓰지 않는다.

## Voice

화면의 문구는 짧은 해요체로 쓴다.

| 상황 | 쓰는 법 | 예 |
|---|---|---|
| 버튼 | 누르면 일어나는 일 | 저장, 번호 추가, 다시 시도 |
| 끝난 일 | "~했어요." | 번호를 삭제했어요. |
| 실패 | 무엇을 못 했는지, 다음에 할 일 | 저장하지 못했어요. 잠시 후 다시 시도해 주세요. |
| 입력 오류 | 고치는 방법 | 이름을 입력해 주세요. |
| 확인 | 질문과 사라지는 것 | 저장하지 않고 나갈까요? |

- 제목에는 마침표를 찍지 않고, 설명에는 찍는다.
- 오류 코드나 서버의 말을 그대로 보여주지 않는다.
- 회차는 "1257회", 날짜는 "1월 2일", 금액은 "5,000원"으로 쓴다.
- 부르는 말은 "당첨번호", "내 번호", "당첨점", "낙첨"으로 통일한다.

## Known Gaps

- 번호판 위의 고른 번호(`NumberPicker`)는 좁은 화면에서 44px보다 작다(320px에서 약 36px). 44px인 번호판에서도 뺄 수 있어 그대로 둔다.
- 어두운 화면(다크 모드)은 정하지 않았다. 지금은 밝은 화면만 있다.
