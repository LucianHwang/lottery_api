import type { ReactNode } from 'react'
import { Navigate, Outlet, useLocation } from 'react-router'
import { hasCode } from '../../shared/api/client.ts'
import { useSession } from '../../shared/auth/session.ts'
import { BackLink } from '../../shared/ui/BackLink.tsx'
import { LoadError } from '../../shared/ui/LoadError.tsx'
import { ScreenFrame, ScreenSkeleton } from '../../shared/ui/ScreenFrame.tsx'
import { useMe } from './api.ts'

/** 로그인 화면에서 안내하거나 다시 로그인해야 풀리는 경우 */
const LOGIN_REQUIRED = ['AUTH_INVALID_TOKEN', 'MEMBER_NOT_REGISTERED', 'AUTH_WITHDRAWN_USER', 'AUTH_SUSPENDED_USER']

/**
 * 로그인이 필요한 화면을 감싼다. 로그인하면 원래 보려던 화면으로 돌아올 수 있게 주소를 함께 넘긴다.
 * 하단 메뉴가 없는 화면은 `framed`를 주어, 기다리는 동안에도 흰 화면과 뒤로 가기를 보여준다.
 */
export function RequireMember({ framed = false }: { framed?: boolean }) {
  const location = useLocation()
  const session = useSession()
  const me = useMe()

  const show = (content: ReactNode) =>
    framed ? <ScreenFrame back={<BackLink to="/draws" />}>{content}</ScreenFrame> : content

  if (session === undefined) return show(<ScreenSkeleton />)
  if (session === null || hasCode(me.error, ...LOGIN_REQUIRED)) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }
  if (me.isPending) return show(<ScreenSkeleton />)
  if (me.isError) {
    return show(<LoadError title="회원 정보를 불러오지 못했어요" error={me.error} onRetry={me.refetch} />)
  }
  return <Outlet />
}
