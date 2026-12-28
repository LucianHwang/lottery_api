/**
 * 이 탭에서 지나온 화면의 주소. 브라우저는 바로 앞 화면이 어디인지 알려주지 않아서 직접 적어 둔다.
 * React Router가 방문 기록마다 붙이는 순번(`idx`)을 자리로 쓰고, 새로고침해도 남도록 sessionStorage에 둔다.
 */
const KEY = 'screen-history'

function read(): (string | null)[] {
  return JSON.parse(sessionStorage.getItem(KEY) ?? '[]')
}

function currentIndex(): number {
  return window.history.state?.idx ?? 0
}

export function rememberScreen(pathname: string) {
  const index = currentIndex()
  const screens = read().slice(0, index)
  screens[index] = pathname
  sessionStorage.setItem(KEY, JSON.stringify(screens))
}

/** 바로 앞 화면의 주소. 주소를 직접 열어 앞 화면이 없으면 undefined다. */
export function previousScreen(): string | undefined {
  return read()[currentIndex() - 1] ?? undefined
}
