import type { ReactNode } from 'react'

type Props = {
  title: string
  description?: string
  /** 왼쪽 위의 뒤로 가기 */
  back?: ReactNode
  /** 오른쪽 위의 버튼 */
  action?: ReactNode
  children: ReactNode
}

/** 로그인처럼 입력만 하는 화면의 틀. 입력에 집중하도록 하단 메뉴를 두지 않는다. */
export function FormLayout({ title, description, back, action, children }: Props) {
  return (
    <div className="mx-auto min-h-dvh max-w-[480px] bg-white pt-[env(safe-area-inset-top)]">
      <title>{`${title} | LottoMate`}</title>
      <header className="flex h-14 items-center justify-between px-2">
        {back ?? <span />}
        {action}
      </header>
      <main className="px-5 pt-1 pb-6">
        <h1 className="text-[28px] leading-[1.3] font-bold">{title}</h1>
        {description && <p className="mt-1 text-sub">{description}</p>}
        {children}
      </main>
    </div>
  )
}
