import { useId } from 'react'
import { formatDate } from '../../shared/lib/format.ts'
import { ChevronIcon } from '../../shared/ui/ChevronIcon.tsx'
import { LottoBalls } from '../../shared/ui/LottoBalls.tsx'
import type { Draw } from './api.ts'
import { DrawDetails } from './DrawDetails.tsx'

interface PastDrawItemProps {
  draw: Draw
  open: boolean
  onToggle: () => void
}

/** 지난 회차 한 줄. 누르면 당첨금과 당첨점이 펼쳐진다. 하나만 열리도록 열림 상태는 목록이 갖고 있다. */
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
            <span className="text-[17px] font-semibold">{draw.drawNo}회</span>
            <span className="text-[15px] text-sub">{formatDate(draw.drawDate)}</span>
          </span>
          <LottoBalls numbers={draw.numbers} bonusNumber={draw.bonusNumber} size="small" />
        </span>
        <ChevronIcon className={open ? 'rotate-180' : ''} />
      </button>
      <div id={panelId} hidden={!open}>
        <DrawDetails draw={draw} />
      </div>
    </li>
  )
}
