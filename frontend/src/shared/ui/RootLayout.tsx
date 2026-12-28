import { useEffect, useRef } from 'react'
import { Outlet, ScrollRestoration, useLocation } from 'react-router'
import { rememberScreen } from '../lib/screenHistory.ts'

/** 새 화면은 맨 위부터 보여주고, 뒤로 가면 보던 위치로 돌아간다. */
export function RootLayout() {
  const { pathname } = useLocation()
  const shown = useRef(pathname)

  useEffect(() => {
    rememberScreen(pathname)
    if (shown.current === pathname) return
    shown.current = pathname
    // 화면이 바뀐 것을 스크린리더가 알 수 있게 새 화면의 제목으로 초점을 옮긴다.
    const target = document.querySelector<HTMLElement>('main h1') ?? document.querySelector<HTMLElement>('main')
    target?.setAttribute('tabindex', '-1')
    target?.focus({ preventScroll: true })
  }, [pathname])

  return (
    <>
      <Outlet />
      <ScrollRestoration />
    </>
  )
}
