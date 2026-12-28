import { Navigate } from 'react-router'
import { useSession } from '../shared/auth/session.ts'

/** 서비스에 처음 들어오는 주소. 화면 없이, 로그인했으면 회차로 아니면 랜딩으로 보낸다. */
export function StartPage() {
  const session = useSession()
  if (session === undefined) return null
  return <Navigate to={session ? '/draws' : '/landing'} replace />
}
