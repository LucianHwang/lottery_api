import { useInfiniteQuery, useQuery } from '@tanstack/react-query'
import { ApiError, apiGet } from '../../shared/api/client.ts'
import type { components } from '../../shared/api/schema'
import { findPlace, loadKakaoMaps, type Point } from './kakaoMaps.ts'

export type Store = components['schemas']['StoreResponse']
export type StoreDetail = components['schemas']['StoreDetailResponse']
type StorePage = components['schemas']['PageResponseStoreResponse']

/** 반경 안의 판매점 전부. 가까운 순서로 온다. */
export function useNearbyStores(center: Point | undefined, radius: number) {
  return useQuery({
    queryKey: ['stores', 'nearby', center?.lat, center?.lng, radius],
    queryFn: ({ signal }) =>
      apiGet<Store[]>(`/stores/nearby?lat=${center!.lat}&lng=${center!.lng}&radius=${radius}`, signal),
    enabled: center !== undefined,
    retry: 1,
  })
}

/** 이름이나 주소로 찾은 판매점. 당첨이 많은 순서로 100곳씩 온다. */
export function useStoreSearch(keyword: string, enabled: boolean) {
  return useInfiniteQuery({
    queryKey: ['stores', 'search', keyword],
    queryFn: ({ pageParam, signal }) =>
      apiGet<StorePage>(`/stores/search?keyword=${encodeURIComponent(keyword)}&page=${pageParam}&size=100`, signal),
    initialPageParam: 0,
    getNextPageParam: (lastPage) => (lastPage.hasNext ? lastPage.page + 1 : undefined),
    enabled,
    retry: 1,
  })
}

/** 판매점 하나. 없는 판매점은 다시 물어도 같으므로 바로 알려준다. */
export function useStore(storeId: number | undefined) {
  return useQuery({
    queryKey: ['stores', storeId],
    queryFn: ({ signal }) => apiGet<StoreDetail>(`/stores/${storeId}`, signal),
    enabled: storeId !== undefined,
    retry: (count, error) => count < 1 && !(error instanceof ApiError && error.status < 500),
  })
}

export function useKakaoMaps() {
  return useQuery({ queryKey: ['kakao-maps'], queryFn: loadKakaoMaps, staleTime: Infinity, gcTime: Infinity, retry: false })
}

export function usePlace(keyword: string, enabled: boolean) {
  return useQuery({ queryKey: ['place', keyword], queryFn: () => findPlace(keyword), staleTime: Infinity, enabled })
}

/** 현재 위치. 처음 부를 때 브라우저가 허용할지 묻는다. 보던 지도가 움직이지 않도록 저절로 다시 묻지 않는다. */
export function useMyPosition(enabled: boolean) {
  return useQuery({
    queryKey: ['my-position'],
    queryFn: () =>
      new Promise<Point>((resolve, reject) => {
        navigator.geolocation.getCurrentPosition(
          ({ coords }) => resolve({ lat: coords.latitude, lng: coords.longitude }),
          () => reject(new Error('현재 위치를 알 수 없습니다.')),
          { timeout: 10_000, maximumAge: 60_000 },
        )
      }),
    enabled,
    retry: false,
    staleTime: 5 * 60_000,
    refetchOnWindowFocus: false,
    refetchOnReconnect: false,
  })
}
