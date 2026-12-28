import { Link, useSearchParams } from 'react-router'
import { useMyNumbers, useUpcomingDraws } from '../features/numbers/api.ts'
import { drawLabel, shortDrawLabel } from '../features/numbers/drawLabel.ts'
import { afterTax } from '../features/draws/afterTax.ts'
import { useDrawResults, useResultDraws, type DrawResults, type ResultDraw } from '../features/results/api.ts'
import { ResultItem } from '../features/results/ResultItem.tsx'
import { summaryLabel } from '../features/results/resultLabel.ts'
import { formatNumber } from '../shared/lib/format.ts'
import { ChevronIcon } from '../shared/ui/ChevronIcon.tsx'
import { LottoBalls } from '../shared/ui/LottoBalls.tsx'
import { LoadError } from '../shared/ui/LoadError.tsx'
import { PrimaryLink } from '../shared/ui/PrimaryLink.tsx'

const LOAD_FAILED = '결과를 불러오지 못했어요'

export function MyResultsPage() {
  const { data: draws, isError, error, refetch } = useResultDraws()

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
        <LoadError heading="h2" title={LOAD_FAILED} error={error} onRetry={refetch} />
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
  const { data, isError, error, refetch } = useDrawResults(drawNo)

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
        <LoadError heading="h2" title={LOAD_FAILED} error={error} onRetry={refetch} />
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
  const taxed = results.some(({ result }) => afterTax(result.prizeAmount) < result.prizeAmount)
  return (
    <>
      <div className="px-5 pt-4 pb-2">
        <LottoBalls numbers={numbers} bonusNumber={bonusNumber} size="large" />
        <Link
          to={`/draws/${drawNo}`}
          className="mt-2 flex h-11 items-center justify-center text-[15px] font-medium text-brand"
        >
          당첨금과 당첨점 보기
        </Link>
      </div>
      <section aria-label="내 번호 결과" className="border-t-8 border-band">
        <div role="status" className="border-b border-line px-5 pt-[18px] pb-4">
          <h2 className="text-xl leading-[1.4] font-bold">{summaryLabel({ checkedCount: results.length, wonCount })}</h2>
          {wonCount > 0 ? (
            <>
              <p className="mt-0.5 text-[28px] leading-[1.3] font-bold text-brand">당첨금 {formatNumber(total)}원</p>
              {taxed && <p className="mt-0.5 text-[15px] text-sub">세금을 떼기 전 금액이에요.</p>}
            </>
          ) : (
            <p className="mt-0.5 text-sub">번호 {results.length}개를 확인했어요</p>
          )}
        </div>
        <ul>
          {results.map(({ lottoNumberId, title, result }) => (
            <ResultItem key={lottoNumberId} result={result} to={`/my/numbers/${lottoNumberId}`}>
              <span className="block truncate text-[17px] font-semibold">{title}</span>
            </ResultItem>
          ))}
        </ul>
      </section>
    </>
  )
}

function Empty() {
  const numbers = useMyNumbers()
  const next = useUpcomingDraws().data?.[0]
  if (numbers.isPending) {
    return (
      <div className="px-5">
        <Skeleton />
      </div>
    )
  }

  // 번호를 받지 못했으면 있는지 알 수 없으므로 번호 목록으로 보낸다.
  const hasNumbers = numbers.data?.length !== 0
  const draw = next ? shortDrawLabel(next) : '다음'
  return (
    <div className="flex flex-1 flex-col items-center justify-center px-5 pb-10 text-center">
      <h2 className="text-xl font-bold">{hasNumbers ? '아직 확인한 결과가 없어요' : '아직 저장한 번호가 없어요'}</h2>
      <p className="mt-1 mb-5 text-balance text-sub">
        {hasNumbers
          ? `${draw} 추첨이 끝나면 저장한 번호의 결과를 여기에서 볼 수 있어요.`
          : `번호를 저장하면 ${draw} 추첨부터 당첨 결과를 확인해 드려요.`}
      </p>
      {hasNumbers ? (
        <PrimaryLink to="/my/numbers">내 번호 보기</PrimaryLink>
      ) : (
        <PrimaryLink to="/my/numbers/new">번호 추가</PrimaryLink>
      )}
    </div>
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
