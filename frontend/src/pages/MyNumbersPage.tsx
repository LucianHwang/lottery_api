import { useState } from 'react'
import { Link } from 'react-router'
import { isFull, useMyNumbers, useUpcomingDraws, type MyNumber } from '../features/numbers/api.ts'
import { LimitDialog } from '../features/numbers/LimitDialog.tsx'
import { drawLabel, shortDrawLabel } from '../features/numbers/drawLabel.ts'
import { useResultDraws } from '../features/results/api.ts'
import { resultLabel, summaryLabel } from '../features/results/resultLabel.ts'
import { formatMonthDay } from '../shared/lib/format.ts'
import { ChevronIcon } from '../shared/ui/ChevronIcon.tsx'
import { LottoBalls } from '../shared/ui/LottoBalls.tsx'
import { LoadError } from '../shared/ui/LoadError.tsx'
import { OutlineButton } from '../shared/ui/OutlineButton.tsx'
import { PrimaryLink } from '../shared/ui/PrimaryLink.tsx'

export function MyNumbersPage() {
  const { data: numbers, isError, error, refetch, hasNextPage, fetchNextPage, isFetchingNextPage } = useMyNumbers()
  const [limitOpen, setLimitOpen] = useState(false)

  return (
    <>
      <title>내 번호 | LottoMate</title>
      <header className="flex min-h-[76px] items-center justify-between px-5 pt-5 pb-3">
        <div>
          <h1 className="text-[28px] leading-[1.3] font-bold">내 번호</h1>
          {numbers && numbers.length > 0 && <NextDraw />}
        </div>
        {numbers && numbers.length > 0 && (
          <AddButton full={isFull(numbers)} onFull={() => setLimitOpen(true)} />
        )}
      </header>
      {numbers ? (
        <>
          <LatestResultLink />
          <NumberList numbers={numbers} />
        </>
      ) : isError ? (
        <LoadError heading="h2" title="번호를 불러오지 못했어요" error={error} onRetry={refetch} />
      ) : (
        <ListSkeleton />
      )}
      {hasNextPage && (
        <div className="flex flex-col px-5 pt-3.5 pb-6">
          <OutlineButton disabled={isFetchingNextPage} onClick={() => fetchNextPage()}>
            {isFetchingNextPage ? '불러오는 중' : '지난 번호 더 보기'}
          </OutlineButton>
        </div>
      )}
      <LimitDialog open={limitOpen} onClose={() => setLimitOpen(false)} />
    </>
  )
}

/** 저장한 번호를 다음에 언제 확인하는지. 받지 못하면 비워 둔다. */
function NextDraw() {
  const next = useUpcomingDraws().data?.[0]
  if (!next) return null
  return <p className="text-[15px] text-sub">다음 추첨 {shortDrawLabel(next)}</p>
}

function AddButton({ full, onFull }: { full: boolean; onFull: () => void }) {
  const className = 'flex h-11 shrink-0 items-center justify-center rounded-xl bg-brand px-4 font-semibold text-white'
  if (full) {
    return (
      <button type="button" onClick={onFull} className={className}>
        번호 추가
      </button>
    )
  }
  return (
    <Link to="/my/numbers/new" className={className}>
      번호 추가
    </Link>
  )
}

function NumberList({ numbers }: { numbers: MyNumber[] }) {
  if (numbers.length === 0) return <Empty />

  // 서버가 앞으로 확인할 번호를 먼저 보내므로 나누기만 하면 된다.
  const upcoming = numbers.filter((number) => !number.drawn)
  const past = numbers.filter((number) => number.drawn)
  return (
    <>
      <NumberRows numbers={upcoming} />
      {past.length > 0 && (
        <section>
          <h2 className="px-5 pt-7 pb-1 text-[17px] font-bold">지난 번호</h2>
          <NumberRows numbers={past} />
        </section>
      )}
    </>
  )
}

function NumberRows({ numbers }: { numbers: MyNumber[] }) {
  return (
    <ul>
      {numbers.map((number) => (
        <li key={number.id} className="border-b border-line">
          <Link to={`/my/numbers/${number.id}`} className="flex items-center justify-between gap-3 px-5 py-4 -outline-offset-3">
            <span className="flex min-w-0 flex-col gap-2.5">
              <span>
                <span className="block truncate text-[17px] font-semibold">{number.title}</span>
                <span className="block text-[15px] text-sub">{whenLabel(number)}</span>
              </span>
              <LottoBalls numbers={number.numbers} size="small" />
              <LatestResult number={number} />
            </span>
            <ChevronIcon className="-rotate-90" />
          </Link>
        </li>
      ))}
    </ul>
  )
}

/** 가장 최근 결과 한 줄. 아직 확인한 회차가 없으면 비워 둔다. */
function LatestResult({ number: { latestResult, targetDrawNo } }: { number: MyNumber }) {
  if (!latestResult) return null
  // 한 회차만 확인한 번호는 위에 회차가 적혀 있어 되풀이하지 않는다.
  const drawText = latestResult.drawNo === targetDrawNo ? '' : `${latestResult.drawNo}회 `
  return (
    <span className={`text-[15px] ${latestResult.rank ? 'font-bold text-brand' : 'text-sub'}`}>
      {drawText}
      {resultLabel(latestResult)}
    </span>
  )
}

/** 최근 회차의 결과를 모아 보는 화면으로 가는 링크. 결과가 없거나 받지 못하면 번호 목록만 보여준다. */
function LatestResultLink() {
  const latest = useResultDraws().data?.[0]
  if (!latest) return null
  return (
    <Link
      to="/my/results"
      className="mx-5 mt-1 mb-2 flex items-center justify-between gap-3 rounded-xl bg-brand-tint px-4 py-3.5"
    >
      <span>
        <span className="block font-semibold">{latest.drawNo}회 당첨 결과</span>
        <span className={`block text-[15px] ${latest.wonCount > 0 ? 'font-bold text-brand' : 'text-sub'}`}>
          {summaryLabel(latest)}
        </span>
      </span>
      <ChevronIcon className="-rotate-90" />
    </Link>
  )
}

function whenLabel({ targetDrawNo, targetDrawDate, drawn }: MyNumber): string {
  if (!targetDrawNo || !targetDrawDate) return '매주 확인'
  if (drawn) return drawLabel(targetDrawNo, targetDrawDate)
  return `${targetDrawNo}회만 확인, ${formatMonthDay(targetDrawDate)} 추첨`
}

function Empty() {
  return (
    <div className="flex flex-1 flex-col items-center justify-center px-5 pb-10 text-center">
      <div aria-hidden className="mb-5 flex gap-1.5">
        {Array.from({ length: 6 }, (_, index) => (
          <span key={index} className="size-8 rounded-full border-2 border-dashed border-field" />
        ))}
      </div>
      <h2 className="text-xl font-bold">아직 저장한 번호가 없어요</h2>
      <p className="mt-1 mb-5 text-balance text-sub">번호를 저장하고 매주 당첨 결과를 확인해 보세요.</p>
      <PrimaryLink to="/my/numbers/new">번호 추가</PrimaryLink>
    </div>
  )
}

function ListSkeleton() {
  return (
    <div role="status" aria-label="내 번호를 불러오는 중" className="flex flex-col gap-4 px-5 pt-4 motion-safe:animate-pulse">
      {Array.from({ length: 3 }, (_, index) => (
        <div key={index} className="h-[92px] rounded-lg bg-band" />
      ))}
    </div>
  )
}
