import { Navigate, Outlet, useLocation } from 'react-router'
import { hasCode } from '../../shared/api/client.ts'
import { useSession } from '../../shared/auth/session.ts'
import { Message } from '../../shared/ui/Message.tsx'
import { OutlineButton } from '../../shared/ui/OutlineButton.tsx'
import { useMe } from './api.ts'

/** 로그인 화면에서 안내하거나 다시 로그인해야 풀리는 경우 */
const LOGIN_REQUIRED = ['AUTH_INVALID_TOKEN', 'MEMBER_NOT_REGISTERED', 'AUTH_WITHDRAWN_USER', 'AUTH_SUSPENDED_USER']

/** 로그인이 필요한 화면을 감싼다. 로그인하면 원래 보려던 화면으로 돌아올 수 있게 주소를 함께 넘긴다. */
export function RequireMember() {
  const location = useLocation()
  const session = useSession()
  const me = useMe()

  if (session === undefined) return null
  if (session === null || hasCode(me.error, ...LOGIN_REQUIRED)) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }
  if (me.isPending) return null
  if (me.isError) {
    return (
      <Message title="회원 정보를 불러오지 못했어요" description="인터넷 연결을 확인하고 다시 시도해 주세요.">
        <OutlineButton onClick={() => me.refetch()}>다시 시도</OutlineButton>
      </Message>
    )
  }
  return <Outlet />
}
