import { Link, useSearchParams } from 'react-router'
import { useUpcomingDraws } from '../features/numbers/api.ts'
import { drawLabel } from '../features/numbers/drawLabel.ts'
import { useDrawResults, useResultDraws, type DrawResults, type ResultDraw } from '../features/results/api.ts'
import { ResultItem } from '../features/results/ResultItem.tsx'
import { summaryLabel } from '../features/results/resultLabel.ts'
import { formatMonthDay, formatNumber } from '../shared/lib/format.ts'
import { ChevronIcon } from '../shared/ui/ChevronIcon.tsx'
import { LottoBalls } from '../shared/ui/LottoBalls.tsx'
import { Message } from '../shared/ui/Message.tsx'
import { OutlineButton } from '../shared/ui/OutlineButton.tsx'

export function MyResultsPage() {
  const { data: draws, isError, refetch } = useResultDraws()

  return (
    <>
      <title>내 당첨 결과 | LottoMate</title>
      <header className="min-h-[76px] px-5 pt-5 pb-3">
        <h1 className="text-[28px] leading-[1.3] font-bold">내 당첨 결과</h1>
      </header>
      {draws ? (
        draws.length > 0 ? (
          <Results draws={draws} />
        ) : (
          <Empty />
        )
      ) : isError ? (
        <LoadError onRetry={refetch} />
      ) : (
        <div className="px-5">
          <div className="h-[52px] rounded-xl bg-band motion-safe:animate-pulse" />
          <Skeleton />
        </div>
      )}
    </>
  )
}

/** 고른 회차를 주소(`?drawNo=`)에 두어, 다른 화면에서 회차를 정해 열거나 뒤로 돌아와도 그대로 보인다. */
function Results({ draws }: { draws: ResultDraw[] }) {
  const [params, setParams] = useSearchParams()
  const requested = params.get('drawNo')
  const found = draws.find((draw) => String(draw.drawNo) === requested)
  const drawNo = (found ?? draws[0]).drawNo
  const { data, isError, refetch } = useDrawResults(drawNo)

  return (
    <>
      {requested && !found && (
        <p role="status" className="px-5 pb-3 text-[15px] text-sub">
          그 회차에는 확인한 내 번호가 없어서 최신 결과를 보여드려요.
        </p>
      )}
      <div className="relative mx-5">
        <select
          aria-label="회차 고르기"
          value={drawNo}
          onChange={(event) => setParams({ drawNo: event.target.value }, { replace: true, preventScrollReset: true })}
          className="h-[52px] w-full cursor-pointer appearance-none rounded-xl border border-field bg-white pr-11 pl-3.5"
        >
          {draws.map((draw) => (
            <option key={draw.drawNo} value={draw.drawNo}>
              {drawLabel(draw.drawNo, draw.drawDate)}
            </option>
          ))}
        </select>
        <ChevronIcon className="pointer-events-none absolute top-4 right-3.5" />
      </div>
      {data ? (
        <DrawResult data={data} />
      ) : isError ? (
        <LoadError onRetry={refetch} />
      ) : (
        <div className="px-5">
          <Skeleton />
        </div>
      )}
    </>
  )
}

function DrawResult({ data: { drawNo, numbers, bonusNumber, results } }: { data: DrawResults }) {
  const wonCount = results.filter(({ result }) => result.rank).length
  const total = results.reduce((sum, { result }) => sum + result.prizeAmount, 0)
  return (
    <>
      <div className="px-5 pt-4 pb-2">
        <LottoBalls numbers={numbers} bonusNumber={bonusNumber} size="large" />
        <Link
          to={`/draws/${drawNo}`}
          state={{ backTo: `/my/results?drawNo=${drawNo}` }}
          className="mt-2 flex h-11 items-center justify-center text-[15px] font-medium text-brand"
        >
          당첨금과 당첨점 보기
        </Link>
      </div>
      <section aria-label="내 번호 결과" className="border-t-8 border-band">
        <div role="status" className="border-b border-line px-5 pt-[18px] pb-4">
          <h2 className="text-xl leading-[1.4] font-bold">{summaryLabel({ checkedCount: results.length, wonCount })}</h2>
          <p className="mt-0.5 text-sub">
            {wonCount > 0 ? `당첨금 ${formatNumber(total)}원` : `번호 ${results.length}개를 확인했어요`}
          </p>
        </div>
        <ul>
          {results.map(({ lottoNumberId, title, result }) => (
            <ResultItem key={lottoNumberId} result={result}>
              <span className="block truncate text-[17px] font-semibold">{title}</span>
            </ResultItem>
          ))}
        </ul>
      </section>
    </>
  )
}

function Empty() {
  const next = useUpcomingDraws().data?.[0]
  return (
    <div className="flex flex-1 flex-col items-center justify-center px-5 pb-10 text-center">
      <h2 className="text-xl font-bold">아직 확인한 결과가 없어요</h2>
      <p className="mt-1 mb-5 text-sub">
        {next ? `${next.drawNo}회 ` : ''}추첨이 끝나면 저장한 번호의 결과를 여기에서 볼 수 있어요.
        {next && ` 추첨은 ${formatMonthDay(next.drawDate)}이에요.`}
      </p>
      <Link
        to="/my/numbers"
        className="flex h-[52px] items-center justify-center rounded-xl bg-brand px-7 text-[17px] font-semibold text-white"
      >
        내 번호 보기
      </Link>
    </div>
  )
}

function LoadError({ onRetry }: { onRetry: () => unknown }) {
  return (
    <Message title="결과를 불러오지 못했어요" description="인터넷 연결을 확인하고 다시 시도해 주세요.">
      <OutlineButton onClick={() => onRetry()}>다시 시도</OutlineButton>
    </Message>
  )
}

function Skeleton() {
  return (
    <div role="status" aria-label="결과를 불러오는 중" className="flex flex-col gap-4 pt-4 motion-safe:animate-pulse">
      <div className="h-[46px] rounded-full bg-band" />
      <div className="h-64 rounded-lg bg-band" />
    </div>
  )
}
