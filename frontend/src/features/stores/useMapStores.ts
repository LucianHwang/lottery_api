import { useMemo } from 'react'
import { useKakaoMaps, useMyPosition, useNearbyStores, usePlace, useStore, useStoreSearch, type Store } from './api.ts'
import type { MapScreen, Point } from './kakaoMaps.ts'

/** 어디의 판매점을 보여줄지 */
export type Origin =
  | { type: 'me' }
  | ({ type: 'screen' } & MapScreen)
  | { type: 'store'; storeId: number }
  | { type: 'keyword'; keyword: string }

/** 서버가 한 번에 찾아 주는 가장 넓은 반경(m) */
const MAX_RADIUS = 10_000

/**
 * 지도에 보여줄 판매점을 가져온다. 결과는 세 가지다.
 * - 지도에서 찾았으면 그 화면에 보이는 판매점
 * - 중심이 있으면(내 위치, 판매점, 역) 그 주변 판매점
 * - 지역이나 이름으로 검색했으면 검색된 판매점
 */
export function useMapStores(origin: Origin, radius: number) {
  const keyword = origin.type === 'keyword' ? origin.keyword : ''

  const maps = useKakaoMaps()
  const position = useMyPosition(origin.type === 'me')
  const originStore = useStore(origin.type === 'store' ? origin.storeId : undefined)

  // 역 이름은 판매점 주소에 거의 없어서 카카오맵에서 좌표를 찾는다. 지도를 못 불러왔으면 판매점 검색만 한다.
  const place = usePlace(keyword, keyword !== '' && maps.isSuccess)
  const placeSettled = place.isSuccess || place.isError || maps.isError
  const search = useStoreSearch(keyword, keyword !== '' && placeSettled && !place.data?.isStation)
  const found = useMemo(() => search.data?.pages.flatMap((page) => page.content), [search.data])

  let center: Point | undefined
  let title = '내 주변'
  if (origin.type === 'me') {
    center = position.data
  } else if (origin.type === 'screen') {
    center = origin
    title = '이 지역'
  } else if (origin.type === 'store') {
    const store = originStore.data
    if (store?.latitude && store.longitude) center = { lat: store.latitude, lng: store.longitude }
    title = store ? `${store.storeName} 주변` : '판매점 주변'
  } else if (place.data && (place.data.isStation || found?.length === 0)) {
    center = place.data
    title = `${place.data.name} 주변`
  } else {
    title = `‘${keyword}’ 검색 결과`
  }

  // 서버는 원으로만 찾으므로, 화면 모서리까지 닿는 원으로 찾은 다음 화면 밖은 뺀다.
  const screen = origin.type === 'screen' ? origin : undefined
  const screenRadius = screen && distanceToCorner(screen)
  const nearby = useNearbyStores(center, screenRadius ? Math.min(screenRadius, MAX_RADIUS) : radius)
  const around = useMemo(
    () => (screen ? nearby.data?.filter((store) => isInside(store, screen)) : nearby.data),
    [nearby.data, screen],
  )
  const byKeyword = origin.type === 'keyword' && !center
  const source = byKeyword ? search : center ? nearby : originStore

  return {
    maps,
    title,
    center,
    /** 이름이나 주소로 찾은 결과인지. 거리가 없고 당첨이 많은 순서다. */
    byKeyword,
    /** 화면이 너무 넓어서 가운데 10km만 찾았는지 */
    tooWide: screenRadius !== undefined && screenRadius > MAX_RADIUS,
    stores: byKeyword ? found : around,
    /** 필터를 걸기 전의 전체 수 */
    total: byKeyword ? search.data?.pages[0]?.totalElements : around?.length,
    locating: origin.type === 'me' && !center && position.isFetching,
    locationFailed: origin.type === 'me' && !center && position.isError && !position.isFetching,
    myPosition: position.data,
    refetchPosition: position.refetch,
    error: source.error,
    retry: source.refetch,
    hasMore: byKeyword && search.hasNextPage,
    loadMore: search.fetchNextPage,
    loadingMore: search.isFetchingNextPage,
    loadMoreFailed: search.isFetchNextPageError,
  }
}

/** 화면 가운데에서 모서리까지의 거리(m). 위도 1도는 약 111km이고, 경도 1도는 남쪽일수록 길어서 남쪽 모서리로 잰다. */
function distanceToCorner({ lat, lng, south, east }: MapScreen): number {
  const height = (lat - south) * 111_200
  const width = (east - lng) * 111_200 * Math.cos((south * Math.PI) / 180)
  return Math.max(100, Math.ceil(Math.hypot(height, width)))
}

function isInside({ latitude, longitude }: Store, { south, west, north, east }: MapScreen): boolean {
  return latitude >= south && latitude <= north && longitude >= west && longitude <= east
}
