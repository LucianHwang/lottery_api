import { useInfiniteQuery, useQuery } from '@tanstack/react-query'
import { authedRequest } from '../../shared/api/client.ts'
import type { components } from '../../shared/api/schema'
import { useSession } from '../../shared/auth/session.ts'

export type LottoResult = components['schemas']['LottoResultResponse']
export type ResultDraw = components['schemas']['ResultDrawResponse']
export type DrawResults = components['schemas']['MyDrawResultsResponse']
type LottoResultPage = components['schemas']['PageResponseLottoResultResponse']

/** 번호를 고치거나 지우면 이 키로 시작하는 결과를 모두 다시 받는다. */
export const resultsKey = (userId: string | undefined) => ['my-results', userId]

/** 내 결과가 있는 회차. 최신 회차가 먼저 온다. */
export function useResultDraws() {
  const userId = useSession()?.user.id
  return useQuery({
    queryKey: [...resultsKey(userId), 'draws'],
    queryFn: ({ signal }) => authedRequest<ResultDraw[]>('/my/lotto-results/draws', { signal }),
    enabled: userId !== undefined,
    retry: 1,
  })
}

/** 한 회차의 당첨번호와 내 번호들의 결과 */
export function useDrawResults(drawNo: number) {
  const userId = useSession()?.user.id
  return useQuery({
    queryKey: [...resultsKey(userId), 'draw', drawNo],
    queryFn: ({ signal }) => authedRequest<DrawResults>(`/draws/${drawNo}/my-results`, { signal }),
    enabled: userId !== undefined,
    retry: 1,
  })
}

/** 번호 하나의 회차별 결과. 최신 회차부터 10개씩 받는다. */
export function useNumberResults(lottoNumberId: number) {
  const userId = useSession()?.user.id
  return useInfiniteQuery({
    queryKey: [...resultsKey(userId), 'number', lottoNumberId],
    queryFn: ({ pageParam, signal }) =>
      authedRequest<LottoResultPage>(`/my/lotto-numbers/${lottoNumberId}/results?page=${pageParam}`, { signal }),
    initialPageParam: 0,
    getNextPageParam: (lastPage) => (lastPage.hasNext ? lastPage.page + 1 : undefined),
    select: (data) => data.pages.flatMap((page) => page.content),
    enabled: userId !== undefined,
    retry: 1,
  })
}
