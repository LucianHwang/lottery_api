import { useInfiniteQuery, useQuery } from '@tanstack/react-query'
import { ApiError, apiGet } from '../../shared/api/client.ts'
import type { components } from '../../shared/api/schema'

export type Draw = components['schemas']['DrawResponse']
type DrawDetail = components['schemas']['DrawDetailResponse']
export type WinningStore = components['schemas']['WinningStoreResponse']
type DrawPage = components['schemas']['PageResponseDrawResponse']

const PAGE_SIZE = 10

/** 추첨이 끝난 회차를 최신 회차부터 가져온다. `fetchNextPage`를 부르면 다음 10개를 이어서 가져온다. */
export function useDraws() {
  return useInfiniteQuery({
    queryKey: ['draws'],
    queryFn: ({ pageParam, signal }) => apiGet<DrawPage>(`/draws?page=${pageParam}&size=${PAGE_SIZE}`, signal),
    initialPageParam: 0,
    getNextPageParam: (lastPage) => (lastPage.hasNext ? lastPage.page + 1 : undefined),
    select: (data) => data.pages.flatMap((page) => page.content),
    retry: 1,
  })
}

/** 회차 하나. 추첨 전 회차도 오류가 아니라 정상 응답으로 온다. 없는 회차는 다시 물어도 같으므로 바로 알려준다. */
export function useDraw(drawNo: number) {
  return useQuery({
    queryKey: ['draw', drawNo],
    queryFn: ({ signal }) => apiGet<DrawDetail>(`/draws/${drawNo}`, signal),
    retry: (count, error) => count < 1 && !(error instanceof ApiError && error.status < 500),
  })
}

/** 추첨이 끝난 회차인지. 끝났으면 번호와 당첨금이 모두 있다. */
export function isDrawn(draw: DrawDetail): draw is Draw {
  return draw.drawStatus === 'PRIZE_CONFIRMED'
}

/** 한 회차의 1등과 2등 당첨점을 모두 가져온다. 한 번 저장된 당첨점은 바뀌지 않으므로 다시 묻지 않는다. */
export function useWinningStores(drawNo: number, enabled: boolean) {
  return useQuery({
    queryKey: ['winning-stores', drawNo],
    queryFn: ({ signal }) => apiGet<WinningStore[]>(`/stores/winning?drawNo=${drawNo}`, signal),
    staleTime: Infinity,
    enabled,
  })
}
