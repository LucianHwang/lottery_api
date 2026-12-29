import { useEffect, useRef, useState, type ReactNode } from 'react'
import { OutlineButton } from '../../shared/ui/OutlineButton.tsx'
import type { Store } from './api.ts'
import { formatDistance } from './storeLabels.ts'

const PAGE_SIZE = 30

interface StoreListProps {
  stores: Store[]
  latestDrawNo: number | undefined
  selectedId: number | undefined
  onSelect: (storeId: number) => void
  /** 서버에 더 있을 때 */
  hasMore: boolean
  loadingMore: boolean
  loadMoreFailed: boolean
  onLoadMore: () => unknown
}

export function StoreList(props: StoreListProps) {
  const { stores, latestDrawNo, selectedId, onSelect, hasMore, loadingMore, loadMoreFailed, onLoadMore } = props
  const [count, setCount] = useState(PAGE_SIZE)
  const listRef = useRef<HTMLUListElement>(null)

  // 판매점 정보를 닫으면 누르던 줄로 초점을 돌려준다.
  const previousId = useRef(selectedId)
  useEffect(() => {
    if (selectedId === undefined && previousId.current !== undefined) {
      listRef.current
        ?.querySelector<HTMLElement>(`[data-store-id="${previousId.current}"]`)
        ?.focus({ preventScroll: true })
    }
    previousId.current = selectedId
  }, [selectedId])

  function showMore() {
    // 받아 둔 것을 다 보여줬을 때만 서버에 더 요청한다.
    if (count + PAGE_SIZE > stores.length && hasMore) onLoadMore()
    setCount(count + PAGE_SIZE)
  }

  return (
    <>
      <ul ref={listRef}>
        {stores.slice(0, count).map((store) => (
          <li key={store.storeId} className="border-b border-line">
            <button
              type="button"
              data-store-id={store.storeId}
              onClick={() => onSelect(store.storeId)}
              className="flex w-full items-start justify-between gap-3.5 px-5 py-3 text-left -outline-offset-3"
            >
              <span className="min-w-0 wrap-anywhere">
                <span className="block text-[17px] font-semibold">{store.storeName}</span>
                <span className="block text-sm text-sub">{store.address}</span>
                <WinSummary store={store} latestDrawNo={latestDrawNo} />
              </span>
              {store.distanceMeters != null && (
                <span className="shrink-0 pt-0.5 text-[15px] text-sub tabular-nums">
                  {formatDistance(store.distanceMeters)}
                </span>
              )}
            </button>
          </li>
        ))}
      </ul>
      {(count < stores.length || hasMore) && (
        <div className="flex flex-col gap-2 px-5 pt-3.5 pb-6">
          {loadMoreFailed && (
            <p role="alert" className="text-center text-[15px] text-sub">
              판매점을 더 불러오지 못했어요. 다시 눌러 주세요.
            </p>
          )}
          <OutlineButton disabled={loadingMore} onClick={showMore}>
            {loadingMore ? '불러오는 중' : '판매점 더 보기'}
          </OutlineButton>
        </div>
      )}
    </>
  )
}

function WinSummary({ store, latestDrawNo }: { store: Store; latestDrawNo: number | undefined }) {
  const labels: ReactNode[] = []
  if (store.firstWinCount > 0) labels.push(`1등 ${store.firstWinCount}건`)
  if (store.secondWinCount > 0) labels.push(`2등 ${store.secondWinCount}건`)
  if (labels.length === 0) return null
  if (latestDrawNo !== undefined && store.lastWinDrawNo === latestDrawNo) labels.push(`${latestDrawNo}회 당첨`)
  return <span className="mt-0.5 block text-[15px] font-semibold text-brand">{labels.join(' · ')}</span>
}

export function StoreListSkeleton() {
  return (
    <div role="status" aria-label="판매점을 불러오는 중" className="flex flex-col gap-3 px-5 pt-2 motion-safe:animate-pulse">
      {Array.from({ length: 4 }, (_, index) => (
        <div key={index} className="h-[60px] rounded-lg bg-band" />
      ))}
    </div>
  )
}
