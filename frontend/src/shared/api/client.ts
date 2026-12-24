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

/** GET 요청을 보내고 응답의 `data`만 돌려준다. */
export async function apiGet<T>(path: string, signal?: AbortSignal): Promise<T> {
  const response = await fetch(`${API_BASE_URL}/api/v1${path}`, { signal })
  const body = await response.json().catch(() => null)

  if (!response.ok || !body?.success) {
    throw new ApiError(response.status, body?.error?.code, body?.error?.message ?? '요청을 처리하지 못했습니다.')
  }
  return body.data as T
}
