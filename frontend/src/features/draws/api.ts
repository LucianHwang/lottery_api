import { useInfiniteQuery, useQuery } from '@tanstack/react-query'
import { apiGet } from '../../shared/api/client.ts'
import type { components } from '../../shared/api/schema'

export type Draw = components['schemas']['DrawResponse']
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
  })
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
