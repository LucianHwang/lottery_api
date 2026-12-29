import type { StoreDetail } from './api.ts'

interface WinCountCardProps {
  store: StoreDetail
  /** 최근 당첨 회차와 등수를 아래 줄에 적을지 */
  showLastWin?: boolean
}

/** 이 판매점의 1등, 2등 당첨 횟수. 당첨된 적이 없으면 카드 대신 그렇다고 적는다. */
export function WinCountCard({ store, showLastWin = false }: WinCountCardProps) {
  const lastWin = store.winHistories[0]
  if (!lastWin) return <p className="text-sub">1등이나 2등이 나온 적이 없어요.</p>
  return (
    <dl className="grid grid-cols-2 rounded-xl border border-line">
      <WinCount label="1등" count={store.firstWinCount} />
      <WinCount label="2등" count={store.secondWinCount} className="border-l border-line" />
      {showLastWin && (
        <div className="col-span-2 flex items-baseline justify-between gap-3 border-t border-line px-3.5 py-2.5 text-[15px]">
          <dt className="text-sub">최근 당첨</dt>
          <dd className="font-semibold tabular-nums">
            {lastWin.drawNo}회 {lastWin.rank}등
          </dd>
        </div>
      )}
    </dl>
  )
}

function WinCount({ label, count, className = '' }: { label: string; count: number; className?: string }) {
  return (
    <div className={`my-3 text-center ${className}`}>
      <dt className="text-[15px] text-sub">{label}</dt>
      <dd className="text-[28px] leading-[1.3] font-bold text-brand tabular-nums">
        {count}
        <span className="ml-0.5 text-base font-semibold">건</span>
      </dd>
    </div>
  )
}
