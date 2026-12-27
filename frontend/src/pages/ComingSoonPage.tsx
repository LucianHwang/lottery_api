import type { ReactNode } from 'react'
import { Link } from 'react-router'

/** 아직 만들지 않은 화면. 해당 화면을 만들면 router.tsx에서 바꾼다. */
export function ComingSoonPage({ name, children }: { name: string; children?: ReactNode }) {
  return (
    <div className="flex flex-1 flex-col items-center justify-center gap-4 p-6 text-center">
      <title>{`${name} | LottoMate`}</title>
      <div>
        <h1 className="text-xl font-bold">{name}</h1>
        <p className="mt-1 text-sub">아직 준비 중인 화면이에요.</p>
      </div>
      <Link to="/draws" className="flex h-11 items-center font-semibold text-brand underline underline-offset-4">
        당첨번호 보기
      </Link>
      {children}
    </div>
  )
}
