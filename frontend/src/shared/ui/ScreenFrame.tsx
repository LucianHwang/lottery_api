import type { ReactNode } from 'react'

/** 하단 메뉴가 없는 화면에서 내용을 받기 전이나 받지 못했을 때 쓰는 틀 */
export function ScreenFrame({ back, children }: { back?: ReactNode; children: ReactNode }) {
  return (
    <div className="mx-auto flex min-h-dvh max-w-[480px] flex-col bg-white pt-[env(safe-area-inset-top)]">
      <header className="flex h-14 items-center px-2">{back}</header>
      <main className="flex flex-1 flex-col">{children}</main>
    </div>
  )
}

export function ScreenSkeleton() {
  return (
    <div role="status" aria-label="불러오는 중" className="flex flex-col gap-4 px-5 pt-1 motion-safe:animate-pulse">
      <div className="h-9 w-40 rounded-lg bg-band" />
      <div className="h-64 rounded-lg bg-band" />
    </div>
  )
}
