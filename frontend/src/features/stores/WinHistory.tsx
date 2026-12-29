import { useRef } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { winLabels } from '../../shared/lib/winLabels.ts'
import { ChevronIcon } from '../../shared/ui/ChevronIcon.tsx'
import { OutlineButton } from '../../shared/ui/OutlineButton.tsx'
import type { StoreDetail } from './api.ts'

const PREVIEW_COUNT = 10

/** 이 판매점에서 1등이나 2등이 나온 회차들. 누르면 그 회차로 간다. */
export function WinHistory({ store }: { store: StoreDetail }) {
  const { winHistories, firstWinCount, secondWinCount, countedFromDrawNo } = store
  const navigate = useNavigate()
  // 회차에 갔다가 뒤로 와도 펼친 그대로이도록 방문 기록에 둔다.
  const showAll: boolean = useLocation().state?.showAll ?? false
  const topRef = useRef<HTMLElement>(null)
  const visible = showAll ? winHistories : winHistories.slice(0, PREVIEW_COUNT)

  function toggleShowAll() {
    // 긴 목록을 접으면 보던 위치가 사라지므로 목록 처음으로 먼저 옮긴다.
    if (showAll) topRef.current?.scrollIntoView()
    navigate('.', { replace: true, preventScrollReset: true, state: { showAll: !showAll } })
  }

  return (
    <section ref={topRef} className="border-t-8 border-band pt-4 pb-6">
      <div className="px-5">
        <h2 className="text-[19px] font-bold">당첨 이력</h2>
        {winHistories.length > 0 ? (
          <>
            <p className="mt-1 text-[17px] font-bold text-brand">
              1등 {firstWinCount}건 · 2등 {secondWinCount}건
            </p>
            <p className="text-sm text-sub">{countedFromDrawNo}회부터 센 결과예요.</p>
          </>
        ) : (
          <p className="mt-1 text-sub">
            {countedFromDrawNo ? `${countedFromDrawNo}회부터 ` : ''}1등이나 2등이 나온 적이 없어요.
          </p>
        )}
      </div>
      <ul className="mt-1.5">
        {visible.map(({ drawNo, rank, wins }) => (
          <li key={`${drawNo}-${rank}`} className="border-b border-line">
            <Link to={`/draws/${drawNo}`} className="flex items-center gap-3 px-5 py-4 -outline-offset-3">
              <span className="text-[17px] font-semibold tabular-nums">{drawNo}회</span>
              <span className="font-bold text-brand">{rank}등</span>
              <span className="ml-auto text-right text-[15px] text-sub">{winLabels(wins).join(', ')}</span>
              <ChevronIcon className="-rotate-90" />
            </Link>
          </li>
        ))}
      </ul>
      {winHistories.length > PREVIEW_COUNT && (
        <div className="px-5 pt-3.5">
          <OutlineButton aria-expanded={showAll} onClick={toggleShowAll} className="w-full">
            {showAll ? '접기' : `당첨 이력 ${winHistories.length}개 모두 보기`}
          </OutlineButton>
        </div>
      )}
    </section>
  )
}
