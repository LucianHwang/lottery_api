import { Link } from 'react-router'
import { formatDate } from '../../shared/lib/format.ts'
import { LottoBalls } from '../../shared/ui/LottoBalls.tsx'
import type { Draw } from './api.ts'
import { DrawDetails } from './DrawDetails.tsx'

export function LatestDraw({ draw }: { draw: Draw }) {
  return (
    <section>
      <div className={`flex flex-col gap-4 px-5 pt-[22px] ${draw.hasWinningStores ? 'pb-2.5' : 'pb-5'}`}>
        <div>
          <h1 className="text-[28px] leading-[1.3] font-bold">{draw.drawNo}회 당첨번호</h1>
          <p className="text-sub">{formatDate(draw.drawDate)} 추첨</p>
        </div>
        <LottoBalls numbers={draw.numbers} bonusNumber={draw.bonusNumber} size="large" />
        <Link
          to="/my/results"
          className="flex h-[52px] items-center justify-center rounded-xl bg-brand text-[17px] font-semibold text-white"
        >
          내 번호 확인
        </Link>
      </div>
      <DrawDetails draw={draw} />
    </section>
  )
}
