import { Outlet, ScrollRestoration } from 'react-router'

/** 새 화면은 맨 위부터 보여주고, 뒤로 가면 보던 위치로 돌아간다. */
export function RootLayout() {
  return (
    <>
      <Outlet />
      <ScrollRestoration />
    </>
  )
}
