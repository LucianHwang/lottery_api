import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ApiError, authedRequest, hasCode } from '../../shared/api/client.ts'
import type { components } from '../../shared/api/schema'
import { useSession } from '../../shared/auth/session.ts'

export type Member = components['schemas']['MemberResponse']
type MemberCreateRequest = components['schemas']['MemberCreateRequest']
type MemberUpdateRequest = components['schemas']['MemberUpdateRequest']

/** 사용자마다 따로 저장해서, 다른 계정으로 로그인했을 때 앞사람 정보가 보이지 않게 한다. */
export const meKey = (userId: string | undefined) => ['me', userId]

/** 로그인한 사람의 회원 정보 */
export function useMe() {
  const userId = useSession()?.user.id
  return useQuery({
    queryKey: meKey(userId),
    queryFn: ({ signal }) => authedRequest<Member>('/members/me', { signal }),
    enabled: userId !== undefined,
    staleTime: 60_000,
    // 회원 정보가 없거나 탈퇴한 경우는 다시 물어도 같으므로 연결 문제일 때만 한 번 더 시도한다.
    retry: (count, error) => count < 1 && !(error instanceof ApiError && error.status < 500),
  })
}

/** 내 정보를 고친다. 서버가 돌려준 값으로 바꿔 두므로 다른 화면에도 바로 반영된다. */
export function useUpdateMe() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (request: MemberUpdateRequest) =>
      authedRequest<Member>('/members/me', { method: 'PATCH', body: request }),
    onSuccess: (member) => queryClient.setQueryData(meKey(member.id), member),
  })
}

/** 탈퇴 처리하고 로그인 계정까지 삭제한다. 부르기 전에 비밀번호로 본인인지 확인한다. */
export async function withdrawMember(): Promise<void> {
  try {
    await authedRequest<null>('/members/me', { method: 'DELETE' })
  } catch (error) {
    // 탈퇴는 됐는데 응답을 받지 못해 다시 누른 경우
    if (!hasCode(error, 'AUTH_WITHDRAWN_USER')) throw error
  }
}

export async function registerMember(request: MemberCreateRequest): Promise<Member> {
  try {
    return await authedRequest<Member>('/members', { method: 'POST', body: request })
  } catch (error) {
    // 저장은 됐는데 응답을 받지 못해 다시 누른 경우
    if (hasCode(error, 'MEMBER_ALREADY_EXISTS')) return authedRequest<Member>('/members/me')
    throw error
  }
}
