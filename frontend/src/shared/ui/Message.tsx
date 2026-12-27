import type { ReactNode } from 'react'

/** 보여줄 내용이 없거나 불러오지 못했을 때 화면 가운데에 띄우는 안내 */
export function Message({ title, description, children }: { title: string; description: string; children?: ReactNode }) {
  return (
    <div className="flex flex-1 flex-col items-center justify-center gap-4 p-6 text-center">
      <div>
        <h1 className="text-xl font-bold">{title}</h1>
        <p className="mt-1 text-sub">{description}</p>
      </div>
      {children}
    </div>
  )
}
