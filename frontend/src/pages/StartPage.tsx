import { Navigate } from 'react-router'
import { useSession } from '../shared/auth/session.ts'

/** 서비스에 처음 들어오는 주소. 화면 없이 회차로 보낸다. */
export function StartPage() {
  const session = useSession()
  // 메일의 링크로 들어오면 주소에 로그인 정보가 붙어 있다. 다 읽기 전에 옮기면 사라지므로 기다린다.
  if (session === undefined) return null
  return <Navigate to="/draws" replace />
}
