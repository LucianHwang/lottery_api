import type { Session } from '@supabase/supabase-js'
import { useEffect, useState, type ReactNode } from 'react'
import { SessionContext } from './session.ts'
import { supabase } from './supabase.ts'

/** 로그인 상태가 바뀔 때마다 아래의 모든 화면에 알려준다. */
export function SessionProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>()

  useEffect(() => {
    // 처음 한 번은 저장돼 있던 로그인 상태를, 그다음부터는 로그인과 로그아웃을 알려준다.
    const { data } = supabase.auth.onAuthStateChange((_event, next) => setSession(next))
    return () => data.subscription.unsubscribe()
  }, [])

  return <SessionContext value={session}>{children}</SessionContext>
}
