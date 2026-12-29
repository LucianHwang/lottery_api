import { useMemo, type FormEvent } from 'react'
import { useLocation, useSearchParams } from 'react-router'
import { useDraws } from '../features/draws/api.ts'
import { useStore, type Store } from '../features/stores/api.ts'
import type { Point } from '../features/stores/kakaoMaps.ts'
import { markerSrc } from '../features/stores/markerImage.ts'
import { SelectedStore } from '../features/stores/SelectedStore.tsx'
import { markerKind, RADII, WIN_FILTERS, type WinFilter } from '../features/stores/storeLabels.ts'
import { StoreList, StoreListSkeleton } from '../features/stores/StoreList.tsx'
import { StoreMap, type MapArea } from '../features/stores/StoreMap.tsx'
import { useMapStores, type Origin } from '../features/stores/useMapStores.ts'
import { LoadError } from '../shared/ui/LoadError.tsx'
import { Message } from '../shared/ui/Message.tsx'
import { OutlineButton } from '../shared/ui/OutlineButton.tsx'
import { SmallSelect } from '../shared/ui/SmallSelect.tsx'

interface MapView {
  origin: Origin
  radius: number
  filter: WinFilter
}

const NO_STORES: never[] = []

/**
 * 판매점 지도. 고른 판매점은 주소(`?storeId=`)에, 보던 지역과 필터는 방문 기록에 둔다.
 * 그래서 다른 화면에 갔다가 뒤로 와도 보던 그대로 나온다.
 */
export function MapPage() {
  const location = useLocation()
  const [params, setParams] = useSearchParams()
  const selectedId = Number(params.get('storeId')) || undefined
  const firstView = useMemo<MapView>(
    () => ({
      origin: selectedId ? { type: 'store', storeId: selectedId } : { type: 'me' },
      radius: RADII[0],
      filter: 'all',
    }),
    [selectedId],
  )
  const view: MapView = location.state?.view ?? firstView
  const { origin, radius, filter } = view

  const result = useMapStores(origin, radius)
  const { center, stores, byKeyword } = result
  const { data: selectedDetail } = useStore(selectedId)
  const latestDrawNo = useDraws().data?.[0]?.drawNo

  const shown = useMemo(() => stores?.filter(WIN_FILTERS[filter].test), [stores, filter])
  // 검색 결과는 당첨이 많은 순서라, 마지막 줄이 조건에 맞지 않으면 그 뒤에도 맞는 곳이 없다.
  const lastStore = stores?.at(-1)
  const hasMore = result.hasMore && lastStore !== undefined && WIN_FILTERS[filter].test(lastStore)

  const lat = center?.lat
  const lng = center?.lng
  // origin은 새로 찾을 때마다 새 객체가 된다. 그래서 같은 곳을 다시 찾아도 지도가 그리로 돌아온다.
  const area = useMemo<MapArea | undefined>(() => {
    // 지도를 보면서 찾았으면 보던 화면을 바꾸지 않는다.
    if (origin.type === 'screen') return { screen: origin }
    if (lat !== undefined && lng !== undefined) return { points: cornersOf({ lat, lng }, radius) }
    return byKeyword && stores ? { points: cornersAround(stores) } : undefined
  }, [origin, lat, lng, radius, byKeyword, stores])

  const selectedInList = stores?.find((store) => store.storeId === selectedId)
  const selected = selectedInList
    ? {
        storeId: selectedInList.storeId,
        lat: selectedInList.latitude,
        lng: selectedInList.longitude,
        kind: markerKind(selectedInList.lastWinDrawNo, latestDrawNo),
      }
    : selectedDetail?.latitude != null && selectedDetail.longitude != null
      ? {
          storeId: selectedDetail.storeId,
          lat: selectedDetail.latitude,
          lng: selectedDetail.longitude,
          kind: markerKind(selectedDetail.winHistories[0]?.drawNo, latestDrawNo),
        }
      : undefined

  function show(next: Partial<MapView>, storeId?: number) {
    setParams(storeId ? { storeId: String(storeId) } : {}, {
      replace: true,
      preventScrollReset: true,
      state: { view: { ...view, ...next } },
    })
  }


  function handleSearch(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const input = event.currentTarget.elements.namedItem('keyword') as HTMLInputElement
    const keyword = input.value.trim().replace(/\s+/g, ' ')
    if (!keyword) return input.focus()
    // 휴대폰 키보드를 닫아 결과가 보이게 한다.
    input.blur()
    show({ origin: { type: 'keyword', keyword } })
  }

  function showMyPosition() {
    if (result.locationFailed || result.myPosition) result.refetchPosition()
    show({ origin: { type: 'me' } })
  }

  // 지도에 보이는 화면에서 찾았으면 반경을 쓰지 않는다.
  const onScreen = origin.type === 'screen'
  const nextRadius = RADII.find((value) => value > radius)
  const keyword = origin.type === 'keyword' ? origin.keyword : ''

  return (
    // 지도와 목록이 한 화면에 들어오게 하단 메뉴(58px과 선 1px)를 뺀 높이로 맞춘다.
    <div className="flex h-[calc(100dvh-59px-env(safe-area-inset-bottom))] min-h-[480px] flex-col pt-[env(safe-area-inset-top)]">
      <title>판매점 지도 | LottoMate</title>
      <h1 className="sr-only">판매점 지도</h1>

      <form key={keyword} role="search" onSubmit={handleSearch} className="relative px-5 py-2.5">
        <input
          name="keyword"
          type="search"
          aria-label="지역, 역, 판매점 검색"
          placeholder="예: 서울 강남구, 판교역"
          defaultValue={keyword}
          maxLength={50}
          enterKeyHint="search"
          autoComplete="off"
          className="h-12 w-full rounded-xl border border-field bg-white pr-12 pl-3.5"
        />
        <button type="submit" aria-label="검색" className="absolute top-3 right-[22px] flex size-11 items-center justify-center">
          <svg aria-hidden width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
            <circle cx="11" cy="11" r="6.5" />
            <path d="M16 16 L20.5 20.5" />
          </svg>
        </button>
      </form>

      <div className="relative isolate h-[44%] shrink-0 overflow-hidden bg-band">
        {result.maps.isSuccess && (
          <StoreMap
            stores={shown ?? NO_STORES}
            latestDrawNo={latestDrawNo}
            selected={selected}
            myPosition={result.myPosition}
            area={area}
            onSelect={(storeId) => show({}, storeId)}
            onSearchHere={(screen) => show({ origin: { type: 'screen', ...screen } })}
          />
        )}
        {result.maps.isError && (
          <div className="flex h-full flex-col">
            <Message
              heading="h2"
              title="지도를 불러오지 못했어요"
              description="잠시 후 다시 시도해 주세요. 판매점은 아래 목록에서 볼 수 있어요."
            >
              <OutlineButton onClick={() => result.maps.refetch()}>다시 시도</OutlineButton>
            </Message>
          </div>
        )}
        {result.maps.isSuccess && (
          <button
            type="button"
            aria-label="현재 위치로"
            onClick={showMyPosition}
            className="absolute right-2.5 bottom-2.5 z-10 flex size-11 items-center justify-center rounded-xl border border-outline bg-white"
          >
            <svg aria-hidden width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
              <circle cx="12" cy="12" r="6" />
              <path d="M12 2.5 V6 M12 18 V21.5 M2.5 12 H6 M18 12 H21.5" />
            </svg>
          </button>
        )}
      </div>

      <div className="relative min-h-0 flex-1">
        <div inert={selectedId !== undefined} className="absolute inset-0 flex flex-col overflow-y-auto">
          {result.locationFailed ? (
            <Message
              heading="h2"
              title="현재 위치를 사용할 수 없어요"
              description="지역이나 역 이름을 검색해서 주변 판매점을 찾아보세요."
            />
          ) : result.locating ? (
            <>
              <p role="status" className="px-5 pt-4 pb-2 text-sub">
                현재 위치를 확인하고 있어요. 위치를 허용하지 않아도 지역을 검색할 수 있어요.
              </p>
              <StoreListSkeleton />
            </>
          ) : result.error && !stores ? (
            <LoadError heading="h2" title="판매점을 불러오지 못했어요" error={result.error} onRetry={result.retry} />
          ) : (
            <>
              <div className="px-5 pt-3 pb-2">
                <h2 className="text-[19px] font-bold wrap-anywhere">
                  {result.title}
                  {shown && (
                    <span className="ml-1.5 font-semibold text-sub">
                      {countLabel(filter === 'all' ? result.total : shown.length, filter !== 'all' && hasMore)}
                    </span>
                  )}
                </h2>
                <div className="mt-2 flex gap-2">
                  {!byKeyword && !onScreen && (
                    <SmallSelect
                      aria-label="반경"
                      value={radius}
                      onChange={(event) => show({ radius: Number(event.target.value) })}
                    >
                      {RADII.map((value) => (
                        <option key={value} value={value}>
                          {value / 1000}km 안
                        </option>
                      ))}
                    </SmallSelect>
                  )}
                  <SmallSelect
                    aria-label="당첨 횟수"
                    value={filter}
                    onChange={(event) => show({ filter: event.target.value as WinFilter })}
                  >
                    {Object.entries(WIN_FILTERS).map(([value, { label }]) => (
                      <option key={value} value={value}>
                        {label}
                      </option>
                    ))}
                  </SmallSelect>
                </div>
                {result.tooWide && (
                  <p className="mt-2 text-sm text-sub">화면이 넓어서 가운데에서 10km까지만 찾았어요.</p>
                )}
                {latestDrawNo && (
                  <p className="mt-2 flex items-center text-sm text-sub">
                    <img src={markerSrc('current')} alt="" className="mr-1 -ml-1 size-7" />
                    {latestDrawNo}회 1등이나 2등이 나온 곳
                  </p>
                )}
              </div>
              {!shown ? (
                <StoreListSkeleton />
              ) : shown.length > 0 ? (
                <StoreList
                  key={`${JSON.stringify(origin)}-${radius}-${filter}`}
                  stores={shown}
                  latestDrawNo={latestDrawNo}
                  selectedId={selectedId}
                  onSelect={(storeId) => show({}, storeId)}
                  hasMore={hasMore}
                  loadingMore={result.loadingMore}
                  loadMoreFailed={result.loadMoreFailed}
                  onLoadMore={result.loadMore}
                />
              ) : stores?.length ? (
                <Message heading="h2" title="조건에 맞는 판매점이 없어요" description="당첨 횟수 조건을 바꿔 보세요.">
                  <OutlineButton onClick={() => show({ filter: 'all' })}>모든 판매점 보기</OutlineButton>
                </Message>
              ) : byKeyword ? (
                <Message heading="h2" title="검색 결과가 없어요" description="지역이나 역 이름으로 다시 검색해 보세요." />
              ) : onScreen ? (
                <Message heading="h2" title="이 지역에 판매점이 없어요" description="지도를 옮기거나 축소해서 다시 찾아보세요." />
              ) : (
                <Message heading="h2" title="주변에 판매점이 없어요" description="더 넓게 찾거나 다른 지역을 검색해 보세요.">
                  {nextRadius && (
                    <OutlineButton onClick={() => show({ radius: nextRadius })}>{nextRadius / 1000}km로 넓히기</OutlineButton>
                  )}
                </Message>
              )}
            </>
          )}
        </div>
        {selectedId !== undefined && (
          <SelectedStore
            storeId={selectedId}
            distanceMeters={origin.type === 'me' ? selectedInList?.distanceMeters : undefined}
            // 주소에 적힌 판매점을 찾지 못했으면 닫았을 때 보여줄 목록이 없으므로 내 주변으로 간다.
            onClose={() => show(center || byKeyword ? {} : { origin: { type: 'me' } })}
          />
        )}
      </div>
    </div>
  )
}

function countLabel(count: number | undefined, more: boolean): string {
  if (count === undefined) return ''
  return `${count.toLocaleString('ko-KR')}곳${more ? ' 이상' : ''}`
}

/** 검색된 판매점이 모인 네모의 두 모서리. "서울"로 찾으면 다른 지역의 "서울복권"도 나오므로, 많으면 양 끝 5%씩은 뺀다. */
function cornersAround(stores: Store[]): Point[] {
  if (stores.length === 0) return []
  const skip = stores.length < 20 ? 0 : Math.floor(stores.length * 0.05)
  const lats = stores.map((store) => store.latitude).sort((a, b) => a - b)
  const lngs = stores.map((store) => store.longitude).sort((a, b) => a - b)
  return [
    { lat: lats[skip], lng: lngs[skip] },
    { lat: lats[lats.length - 1 - skip], lng: lngs[lngs.length - 1 - skip] },
  ]
}

/** 반경이 모두 들어오는 네모의 두 모서리. 위도 1도는 약 111km이고, 경도 1도는 북쪽으로 갈수록 짧다. */
function cornersOf({ lat, lng }: Point, radius: number): Point[] {
  const latRange = radius / 111_000
  const lngRange = latRange / Math.cos((lat * Math.PI) / 180)
  return [
    { lat: lat - latRange, lng: lng - lngRange },
    { lat: lat + latRange, lng: lng + lngRange },
  ]
}
