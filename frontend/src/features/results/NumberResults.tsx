import { Fragment, type ReactNode } from 'react'
import { formatMonthDay } from '../../shared/lib/format.ts'
import { OutlineButton } from '../../shared/ui/OutlineButton.tsx'
import { useNumberResults } from './api.ts'
import { ResultItem } from './ResultItem.tsx'

/** 번호 상세 아래의 회차별 결과. 아직 확인한 회차가 없으면 아무것도 보여주지 않는다. */
export function NumberResults({ lottoNumberId, numbers }: { lottoNumberId: number; numbers: number[] }) {
  const { data: results, isError, refetch, hasNextPage, fetchNextPage, isFetchingNextPage } =
    useNumberResults(lottoNumberId)

  if (isError && !results) {
    return (
      <Section>
        <div className="flex flex-col items-center gap-3 px-5 py-4">
          <p role="alert" className="text-sub">
            회차별 결과를 불러오지 못했어요.
          </p>
          <OutlineButton onClick={() => refetch()}>다시 시도</OutlineButton>
        </div>
      </Section>
    )
  }
  if (!results || results.length === 0) return null

  // 최신 회차부터 보므로, 지금 번호와 다른 첫 결과가 고치기 전 결과의 시작이다.
  const firstOld = results.findIndex((result) => result.numbers.join() !== numbers.join())
  return (
    <Section>
      <ul>
        {results.map((result, index) => (
          <Fragment key={result.drawNo}>
            {index === firstOld && (
              <li className="px-5 pt-3.5 text-[15px] text-sub">
                {index === 0 ? '번호를 고치기 전 결과예요.' : '아래는 번호를 고치기 전 결과예요.'}
              </li>
            )}
            <ResultItem result={result}>
              <span className="block text-[17px] font-semibold">{result.drawNo}회</span>
              <span className="block text-[15px] text-sub">{formatMonthDay(result.drawDate)} 추첨</span>
            </ResultItem>
          </Fragment>
        ))}
      </ul>
      {hasNextPage && (
        <div className="flex flex-col px-5 pt-3.5">
          <OutlineButton disabled={isFetchingNextPage} onClick={() => fetchNextPage()}>
            {isFetchingNextPage ? '불러오는 중' : '이전 결과 더 보기'}
          </OutlineButton>
        </div>
      )}
    </Section>
  )
}

function Section({ children }: { children: ReactNode }) {
  return (
    <section className="-mx-5 mt-6 border-t-8 border-band">
      <h2 className="px-5 pt-[18px] pb-0.5 text-[19px] font-bold">회차별 결과</h2>
      {children}
    </section>
  )
}
