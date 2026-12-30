import { useInfiniteQuery, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ApiError, apiGet, authedRequest } from '../../shared/api/client.ts'
import type { components } from '../../shared/api/schema'
import { useSession } from '../../shared/auth/session.ts'
import { resultsKey } from '../results/api.ts'

export type MyNumber = components['schemas']['LottoNumberResponse']
export type MyNumberInput = components['schemas']['LottoNumberRequest']
export type UpcomingDraw = components['schemas']['UpcomingDrawResponse']
/** 용지의 QR로 저장한 번호 */
export type ScannedTicket = components['schemas']['TicketScanResponse']
type MyNumberPage = components['schemas']['PageResponseLottoNumberResponse']

/** 앞으로 확인할 번호를 저장할 수 있는 개수. 서버가 같은 값으로 한 번 더 확인한다. */
const MAX_NUMBERS_TO_CHECK = 100
/** 앞으로 확인할 번호가 먼저 오므로, 100개씩 받으면 첫 페이지만으로 개수가 찼는지 알 수 있다. */
const PAGE_SIZE = MAX_NUMBERS_TO_CHECK

/** 사용자마다 따로 저장해서, 다른 계정으로 로그인했을 때 앞사람 번호가 보이지 않게 한다. */
const listKey = (userId: string | undefined) => ['my-numbers', userId, 'list']
const detailKey = (userId: string | undefined, id: number) => ['my-numbers', userId, 'detail', id]

/** 없는 번호처럼 다시 물어도 같은 오류는 바로 보여주고, 연결 문제일 때만 한 번 더 시도한다. */
const retry = (count: number, error: Error) => count < 1 && !(error instanceof ApiError && error.status < 500)

export function useMyNumbers() {
  const userId = useSession()?.user.id
  return useInfiniteQuery({
    queryKey: listKey(userId),
    queryFn: ({ pageParam, signal }) =>
      authedRequest<MyNumberPage>(`/my/lotto-numbers?page=${pageParam}&size=${PAGE_SIZE}`, { signal }),
    initialPageParam: 0,
    getNextPageParam: (lastPage) => (lastPage.hasNext ? lastPage.page + 1 : undefined),
    select: (data) => data.pages.flatMap((page) => page.content),
    enabled: userId !== undefined,
    retry,
  })
}

export function isFull(numbers: MyNumber[]): boolean {
  return numbers.filter((number) => !number.drawn).length >= MAX_NUMBERS_TO_CHECK
}

export function useMyNumber(id: number) {
  const userId = useSession()?.user.id
  return useQuery({
    queryKey: detailKey(userId, id),
    queryFn: ({ signal }) => authedRequest<MyNumber>(`/my/lotto-numbers/${id}`, { signal }),
    enabled: userId !== undefined,
    retry,
  })
}

/** 번호를 저장할 때 고를 수 있는 회차 */
export function useUpcomingDraws() {
  return useQuery({
    queryKey: ['upcoming-draws'],
    queryFn: ({ signal }) => apiGet<UpcomingDraw[]>('/draws/upcoming', signal),
  })
}

/** `id`가 있으면 그 번호를 고치고, 없으면 새로 저장한다. */
export function useSaveMyNumber(id?: number) {
  const userId = useSession()?.user.id
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (input: MyNumberInput) =>
      id === undefined
        ? authedRequest<MyNumber>('/my/lotto-numbers', { method: 'POST', body: input })
        : authedRequest<MyNumber>(`/my/lotto-numbers/${id}`, { method: 'PATCH', body: input }),
    onSuccess: (saved) => {
      queryClient.setQueryData(detailKey(userId, saved.id), saved)
      // 기다리지 않는다. 목록 화면은 이전 목록을 먼저 보여주고 새 목록이 오면 바꾼다.
      void queryClient.invalidateQueries({ queryKey: listKey(userId) })
      void queryClient.invalidateQueries({ queryKey: resultsKey(userId) })
    },
  })
}

/** 용지의 QR에 적힌 주소를 보내 산 게임을 모두 저장한다. */
export function useScanTicket() {
  const userId = useSession()?.user.id
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (qrText: string) =>
      authedRequest<ScannedTicket>('/my/lotto-numbers/scan', { method: 'POST', body: { qrText } }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: listKey(userId) })
      void queryClient.invalidateQueries({ queryKey: resultsKey(userId) })
    },
  })
}

export function useDeleteMyNumber(id: number) {
  const userId = useSession()?.user.id
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: () => authedRequest<null>(`/my/lotto-numbers/${id}`, { method: 'DELETE' }),
    // 목록을 새로 받은 다음 끝내서, 지운 번호가 목록에 잠깐 남아 보이지 않게 한다.
    onSuccess: () =>
      Promise.all([
        queryClient.invalidateQueries({ queryKey: listKey(userId), refetchType: 'all' }),
        queryClient.invalidateQueries({ queryKey: [...resultsKey(userId), 'draws'], refetchType: 'all' }),
        queryClient.invalidateQueries({ queryKey: [...resultsKey(userId), 'draw'] }),
      ]),
  })
}
