import { supabase } from '../auth/supabase.ts'
import { API_BASE_URL } from '../config/env.ts'

/** 백엔드가 돌려준 오류. `code`는 docs/api-draft.md의 에러 코드다. */
export class ApiError extends Error {
  readonly status: number
  readonly code: string | undefined

  constructor(status: number, code: string | undefined, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
  }
}

/** 백엔드가 이 코드들 중 하나로 거절했는지 */
export function hasCode(error: unknown, ...codes: string[]): error is ApiError {
  return error instanceof ApiError && error.code !== undefined && codes.includes(error.code)
}

/** 로그인 없이 볼 수 있는 정보를 가져온다. */
export function apiGet<T>(path: string, signal?: AbortSignal): Promise<T> {
  return request<T>(path, { signal })
}

/** 로그인한 사람만 쓸 수 있는 API를 부른다. 만료된 토큰은 `getSession`이 새로 받아 온다. */
export async function authedRequest<T>(
  path: string,
  { method = 'GET', body, signal }: { method?: string; body?: unknown; signal?: AbortSignal } = {},
): Promise<T> {
  const { data } = await supabase.auth.getSession()
  const headers: Record<string, string> = { Authorization: `Bearer ${data.session?.access_token ?? ''}` }
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  return request<T>(path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body), signal })
}

/** 요청을 보내고 응답의 `data`만 돌려준다. */
async function request<T>(path: string, init: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}/api/v1${path}`, init)
  const body = await response.json().catch(() => null)

  if (!response.ok || !body?.success) {
    throw new ApiError(response.status, body?.error?.code, body?.error?.message ?? '요청을 처리하지 못했습니다.')
  }
  return body.data as T
}
