import { useInfiniteQuery } from '@tanstack/react-query'
import { apiGet } from '../../shared/api/client.ts'
import type { components } from '../../shared/api/schema'

export type Draw = components['schemas']['DrawResponse']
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
