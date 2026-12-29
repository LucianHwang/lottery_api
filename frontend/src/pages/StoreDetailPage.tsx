import { useParams } from 'react-router'
import { useDraws } from '../features/draws/api.ts'
import { useStore, type StoreDetail } from '../features/stores/api.ts'
import { DirectionsLink } from '../features/stores/DirectionsLink.tsx'
import { markerKind } from '../features/stores/storeLabels.ts'
import { StoreMiniMap } from '../features/stores/StoreMiniMap.tsx'
import { WinHistory } from '../features/stores/WinHistory.tsx'
import { ApiError } from '../shared/api/client.ts'
import { BackLink } from '../shared/ui/BackLink.tsx'
import { LoadError } from '../shared/ui/LoadError.tsx'
import { Message } from '../shared/ui/Message.tsx'
import { OutlineLink } from '../shared/ui/OutlineLink.tsx'

/** 판매점 하나. 지도에서 고른 판매점의 상세 보기로 온다. */
export function StoreDetailPage() {
  const { storeId = '' } = useParams()
  // 숫자가 아닌 주소는 서버에 묻지 않는다.
  const id = /^\d+$/.test(storeId) ? Number(storeId) : undefined
  const { data: store, error, refetch } = useStore(id)
  const notFound = id === undefined || (error instanceof ApiError && error.status < 500)

  return (
    <>
      <title>{`${store?.storeName ?? '판매점 정보'} | LottoMate`}</title>
      <header className="flex h-14 items-center px-2">
        <BackLink to={store ? `/map?storeId=${store.storeId}` : '/map'} from={['/map']} />
      </header>
      {store ? (
        <StoreContent store={store} />
      ) : notFound ? (
        <Message title="판매점을 찾을 수 없어요" description="지도에서 다른 판매점을 찾아보세요.">
          <OutlineLink to="/map">지도 보기</OutlineLink>
        </Message>
      ) : error ? (
        <LoadError title="판매점을 불러오지 못했어요" error={error} onRetry={refetch} />
      ) : (
        <div role="status" aria-label="판매점을 불러오는 중" className="flex flex-col gap-4 px-5 pt-1 motion-safe:animate-pulse">
          <div className="h-[60px] w-52 rounded-lg bg-band" />
          <div className="h-[52px] rounded-lg bg-band" />
          <div className="h-44 rounded-lg bg-band" />
        </div>
      )}
    </>
  )
}

function StoreContent({ store }: { store: StoreDetail }) {
  const latestDrawNo = useDraws().data?.[0]?.drawNo

  return (
    <>
      <div className="px-5 pt-1 pb-5 wrap-anywhere">
        <h1 className="text-[28px] leading-[1.3] font-bold">{store.storeName}</h1>
        <p className="mt-1 text-sub">{store.address}</p>
        {store.phoneNumber && (
          <a
            href={`tel:${store.phoneNumber}`}
            className="inline-flex h-11 items-center font-medium underline underline-offset-4"
          >
            {store.phoneNumber}
          </a>
        )}
        {!store.active && <p className="mt-1 font-semibold">지금은 로또를 팔지 않는 곳이에요.</p>}
        <DirectionsLink store={store} className="mt-3">
          카카오맵으로 길찾기
        </DirectionsLink>
      </div>
      {store.latitude != null && store.longitude != null && (
        <StoreMiniMap
          storeId={store.storeId}
          lat={store.latitude}
          lng={store.longitude}
          kind={markerKind(store.winHistories[0]?.drawNo, latestDrawNo)}
        />
      )}
      <WinHistory store={store} />
    </>
  )
}
