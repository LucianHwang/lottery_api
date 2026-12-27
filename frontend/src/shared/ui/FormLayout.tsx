import type { ReactNode } from 'react'

type Props = {
  title: string
  description?: string
  /** 왼쪽 위의 뒤로 가기 */
  back?: ReactNode
  /** 오른쪽 위의 버튼 */
  action?: ReactNode
  /** 화면 아래에 고정하는 버튼 */
  footer?: ReactNode
  children: ReactNode
}

/** 로그인이나 번호 추가처럼 한 가지 일에 집중하는 화면의 틀. 하단 메뉴를 두지 않는다. */
export function FormLayout({ title, description, back, action, footer, children }: Props) {
  return (
    <div className="mx-auto flex min-h-dvh flex-col max-w-[480px] bg-white pt-[env(safe-area-inset-top)]">
      <title>{`${title} | LottoMate`}</title>
      <header className="flex h-14 items-center justify-between px-2">
        {back ?? <span />}
        {action}
      </header>
      <main className="flex-1 px-5 pt-1 pb-6">
        <h1 className="text-[28px] break-words leading-[1.3] font-bold">{title}</h1>
        {description && <p className="mt-1 text-sub">{description}</p>}
        {children}
      </main>
      {footer && (
        <footer className="sticky bottom-0 border-t border-line bg-white px-5 pt-3 pb-[calc(12px+env(safe-area-inset-bottom))]">
          {footer}
        </footer>
      )}
    </div>
  )
}
