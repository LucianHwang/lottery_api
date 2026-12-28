import type { ReactNode } from 'react'

type Props = {
  title: string
  description: string
  /** 화면에 이미 제목이 있으면 h2로 둔다. */
  heading?: 'h1' | 'h2'
  children?: ReactNode
}

/** 보여줄 내용이 없거나 불러오지 못했을 때 화면 가운데에 띄우는 안내 */
export function Message({ title, description, heading: Heading = 'h1', children }: Props) {
  return (
    <div className="flex flex-1 flex-col items-center justify-center gap-4 p-6 text-center">
      <div>
        <Heading className="text-xl font-bold">{title}</Heading>
        <p className="mt-1 text-balance text-sub">{description}</p>
      </div>
      {children}
    </div>
  )
}
