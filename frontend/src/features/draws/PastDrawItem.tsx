import { useId } from 'react'
import { formatDate } from '../../shared/lib/format.ts'
import { LottoBalls } from '../../shared/ui/LottoBalls.tsx'
import type { Draw } from './api.ts'
import { PrizeTable } from './PrizeTable.tsx'

interface PastDrawItemProps {
  draw: Draw
  open: boolean
  onToggle: () => void
}

/** 지난 회차 한 줄. 누르면 당첨금이 펼쳐진다. 하나만 열리도록 열림 상태는 목록이 갖고 있다. */
export function PastDrawItem({ draw, open, onToggle }: PastDrawItemProps) {
  const panelId = useId()

  return (
    <li className="border-b border-line">
      <button
        type="button"
        aria-expanded={open}
        aria-controls={panelId}
        onClick={onToggle}
        className="flex w-full items-center justify-between gap-3 px-5 pt-3 pb-3.5 text-left -outline-offset-3"
      >
        <span className="flex flex-col gap-2">
          <span className="flex items-baseline gap-2.5">
            <span className="text-lg font-semibold">{draw.drawNo}회</span>
            <span className="text-[15px] text-sub">{formatDate(draw.drawDate)}</span>
          </span>
          <LottoBalls numbers={draw.numbers} bonusNumber={draw.bonusNumber} size="small" />
        </span>
        <svg
          aria-hidden="true"
          width="20"
          height="20"
          viewBox="0 0 20 20"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className={`shrink-0 text-sub ${open ? 'rotate-180' : ''}`}
        >
          <path d="M4 7.5 L10 13.5 L16 7.5" />
        </svg>
      </button>
      <div id={panelId} hidden={!open} className="px-5 pb-3.5">
        <PrizeTable draw={draw} />
      </div>
    </li>
  )
}
