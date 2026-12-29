import { useEffect, useRef } from 'react'
import { hasCode } from '../../shared/api/client.ts'
import { filledClass } from '../../shared/ui/buttonClass.ts'
import { LoadError } from '../../shared/ui/LoadError.tsx'
import { Message } from '../../shared/ui/Message.tsx'
import { useStore, type StoreDetail } from './api.ts'
import { formatDistance } from './storeLabels.ts'

interface SelectedStoreProps {
  storeId: number
  distanceMeters: number | undefined
  onClose: () => void
}

/** 지도나 목록에서 고른 판매점의 정보. 목록 위를 덮는다. */
export function SelectedStore({ storeId, distanceMeters, onClose }: SelectedStoreProps) {
  const { data: store, isError, error, refetch } = useStore(storeId)
  const panelRef = useRef<HTMLElement>(null)

  // 목록이 가려지므로 스크린리더와 키보드의 초점을 이쪽으로 옮긴다.
  useEffect(() => panelRef.current?.focus({ preventScroll: true }), [storeId])

  return (
    <section
      ref={panelRef}
      tabIndex={-1}
      aria-label="선택한 판매점"
      className="absolute inset-0 flex flex-col overflow-y-auto bg-white outline-none"
    >
      <button
        type="button"
        aria-label="판매점 정보 닫기"
        onClick={onClose}
        className="absolute top-2 right-2.5 flex size-11 items-center justify-center -outline-offset-3"
      >
        <svg aria-hidden width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
          <path d="M6 6 L18 18 M18 6 L6 18" />
        </svg>
      </button>
      {store ? (
        <StoreInfo store={store} distanceMeters={distanceMeters} />
      ) : hasCode(error, 'STORE_NOT_FOUND') ? (
        <Message heading="h2" title="판매점을 찾을 수 없어요" description="다른 판매점을 골라 주세요." />
      ) : isError ? (
        <LoadError heading="h2" title="판매점을 불러오지 못했어요" error={error} onRetry={refetch} />
      ) : (
        <div role="status" aria-label="판매점을 불러오는 중" className="flex flex-col gap-3 px-5 pt-4 motion-safe:animate-pulse">
          <div className="h-8 w-40 rounded-lg bg-band" />
          <div className="h-28 rounded-lg bg-band" />
        </div>
      )}
    </section>
  )
}

function StoreInfo({ store, distanceMeters }: { store: StoreDetail; distanceMeters: number | undefined }) {
  const lastWin = store.winHistories[0]
  return (
    <div className="flex flex-1 flex-col px-5 pt-4 pb-4 wrap-anywhere">
      <h2 className="pr-11 text-xl leading-[1.4] font-bold">{store.storeName}</h2>
      <p className="mt-1 text-sub">{store.address}</p>
      <p className="flex flex-wrap items-center gap-x-3 text-[15px] text-sub">
        {distanceMeters != null && <span>{formatDistance(distanceMeters)}</span>}
        {store.phoneNumber && (
          <a href={`tel:${store.phoneNumber}`} className="flex h-11 items-center font-medium text-ink underline underline-offset-4">
            {store.phoneNumber}
          </a>
        )}
      </p>
      {!store.active && <p className="mt-1 font-semibold">지금은 로또를 팔지 않는 곳이에요.</p>}
      <div className="mt-2 mb-4">
        {lastWin ? (
          <>
            <p className="text-[17px] font-bold text-brand">
              1등 {store.firstWinCount}건 · 2등 {store.secondWinCount}건
            </p>
            <p className="text-sm text-sub">
              {store.countedFromDrawNo}회부터 센 결과예요. 최근 당첨은 {lastWin.drawNo}회 {lastWin.rank}등이에요.
            </p>
          </>
        ) : (
          <p className="text-sub">
            {store.countedFromDrawNo ? `${store.countedFromDrawNo}회부터 ` : ''}1등이나 2등이 나온 적이 없어요.
          </p>
        )}
      </div>
      {store.latitude != null && store.longitude != null && (
        <a
          href={`https://map.kakao.com/link/to/${encodeURIComponent(store.storeName)},${store.latitude},${store.longitude}`}
          target="_blank"
          rel="noreferrer"
          className={`${filledClass()} mt-auto shrink-0`}
        >
          카카오맵으로 길찾기
        </a>
      )}
    </div>
  )
}
