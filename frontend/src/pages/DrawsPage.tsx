import { useDraws } from '../features/draws/api.ts'
import { LatestDraw } from '../features/draws/LatestDraw.tsx'
import { PastDrawItem } from '../features/draws/PastDrawItem.tsx'
import { useHistoryState } from '../shared/lib/useHistoryState.ts'
import { LoadError } from '../shared/ui/LoadError.tsx'
import { Message } from '../shared/ui/Message.tsx'
import { OutlineButton } from '../shared/ui/OutlineButton.tsx'

export function DrawsPage() {
  const {
    data: draws,
    isPending,
    isError,
    error,
    refetch,
    hasNextPage,
    fetchNextPage,
    isFetchingNextPage,
    isFetchNextPageError,
  } = useDraws()
  const [openDrawNo, setOpenDrawNo] = useHistoryState<number | null>('openDrawNo', null)

  if (isPending) return <DrawsSkeleton />

  // 이미 받은 회차가 있으면 뒤쪽 요청이 실패해도 화면은 그대로 보여준다.
  if (isError && !draws) return <LoadError title="당첨번호를 불러오지 못했어요" error={error} onRetry={refetch} />

  const [latest, ...past] = draws
  if (!latest) return <Message title="아직 저장된 회차가 없어요" description="추첨 결과가 들어오면 여기에 보여드릴게요." />

  return (
    <>
      <title>{`${latest.drawNo}회 당첨번호 | LottoMate`}</title>
      <LatestDraw key={latest.drawNo} draw={latest} />
      {past.length > 0 && (
        <section className="border-t-8 border-band">
          <h2 className="px-5 pt-4 pb-1.5 text-[19px] font-bold">지난 회차</h2>
          <ul>
            {past.map((draw) => (
              <PastDrawItem
                key={draw.drawNo}
                draw={draw}
                open={openDrawNo === draw.drawNo}
                onToggle={() => setOpenDrawNo(openDrawNo === draw.drawNo ? null : draw.drawNo)}
              />
            ))}
          </ul>
          {hasNextPage && (
            <div className="flex flex-col gap-2 px-5 pt-3.5 pb-6">
              {isFetchNextPageError && (
                <p role="alert" className="text-center text-[15px] text-sub">
                  이전 회차를 불러오지 못했어요. 다시 눌러 주세요.
                </p>
              )}
              <OutlineButton disabled={isFetchingNextPage} onClick={() => fetchNextPage()}>
                {isFetchingNextPage ? '불러오는 중' : '이전 회차 더 보기'}
              </OutlineButton>
            </div>
          )}
        </section>
      )}
    </>
  )
}

function DrawsSkeleton() {
  return (
    <div role="status" aria-label="당첨번호를 불러오는 중" className="flex flex-col gap-4 px-5 pt-[22px] motion-safe:animate-pulse">
      <div className="h-[60px] w-52 rounded-lg bg-band" />
      <div className="flex justify-between">
        {Array.from({ length: 7 }, (_, index) => (
          <div key={index} className="aspect-square w-[12%] max-w-[46px] rounded-full bg-band" />
        ))}
      </div>
      <div className="h-64 rounded-lg bg-band" />
    </div>
  )
}
