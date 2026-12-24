import { useId, useState } from 'react'
import { Link } from 'react-router'
import { formatDate } from '../../shared/lib/format.ts'
import { ChevronIcon } from '../../shared/ui/ChevronIcon.tsx'
import { LottoBalls } from '../../shared/ui/LottoBalls.tsx'
import type { Draw } from './api.ts'
import { DrawDetails } from './DrawDetails.tsx'

/** 최신 회차. 당첨 금액과 당첨점을 접을 수 있고, 화면에 들어올 때마다 펼쳐진 상태로 시작한다. */
export function LatestDraw({ draw }: { draw: Draw }) {
  const [open, setOpen] = useState(true)
  const panelId = useId()

  return (
    <section>
      <div className={`flex flex-col gap-4 px-5 pt-[22px] ${open && draw.hasWinningStores ? 'pb-2.5' : 'pb-5'}`}>
        {/* 버튼의 after가 이 영역 전체를 덮어서, 지난 회차처럼 날짜나 번호를 눌러도 접힌다. */}
        <div className="relative flex flex-col gap-4">
          <div>
            <h1 className="text-[28px] leading-[1.3] font-bold">
              <button
                type="button"
                aria-expanded={open}
                aria-controls={panelId}
                onClick={() => setOpen(!open)}
                className="flex w-full items-center justify-between gap-3 text-left after:absolute after:inset-0"
              >
                {draw.drawNo}회 당첨번호
                <ChevronIcon className={open ? 'rotate-180' : ''} />
              </button>
            </h1>
            <p className="text-sub">{formatDate(draw.drawDate)} 추첨</p>
          </div>
          <LottoBalls numbers={draw.numbers} bonusNumber={draw.bonusNumber} size="large" />
        </div>
        <Link
          to="/my/results"
          className="flex h-[52px] items-center justify-center rounded-xl bg-brand text-[17px] font-semibold text-white"
        >
          내 번호 확인
        </Link>
      </div>
      <div id={panelId} hidden={!open}>
        <DrawDetails draw={draw} />
      </div>
    </section>
  )
}
