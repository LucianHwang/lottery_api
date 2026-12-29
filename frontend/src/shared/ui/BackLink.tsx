import type { MouseEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { previousScreen } from '../lib/screenHistory.ts'

type Props = {
  /** 돌아갈 화면 */
  to: string
  /** 여기에서 왔다면 `to` 대신 돌아갈 화면. `/`로 끝나면 그 아래의 모든 화면이다. */
  from?: string[]
  state?: unknown
}

/**
 * 왼쪽 위의 뒤로 가기. 바로 앞이 돌아갈 화면이면 브라우저의 뒤로 가기를 써서 보던 위치를 지킨다.
 * 주소를 직접 열었거나 다른 화면에서 왔으면 `to`를 새로 연다.
 */
export function BackLink({ to, from = [], state }: Props) {
  const navigate = useNavigate()

  function handleClick(event: MouseEvent) {
    // 새 탭으로 열기는 링크의 원래 동작에 맡긴다.
    if (event.metaKey || event.ctrlKey || event.shiftKey) return
    const previous = previousScreen()
    if (previous === undefined) return
    if (![to, ...from].some((path) => (path.endsWith('/') ? previous.startsWith(path) : previous === path))) return
    event.preventDefault()
    navigate(-1)
  }

  return (
    // 화살표가 본문의 왼쪽 선에 맞도록 버튼을 살짝 당긴다.
    <Link
      to={to}
      state={state}
      replace
      aria-label="뒤로"
      onClick={handleClick}
      className="-ml-[5px] flex size-11 items-center justify-center"
    >
      <svg
        aria-hidden
        width="24"
        height="24"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
      >
        <path d="M15 5 L8 12 L15 19" />
      </svg>
    </Link>
  )
}
