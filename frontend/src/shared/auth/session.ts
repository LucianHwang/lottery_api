import type { Session } from '@supabase/supabase-js'
import { createContext, useContext } from 'react'

/** 로그인 상태. `undefined`는 저장된 로그인을 아직 확인하는 중, `null`은 로그인하지 않은 상태다. */
export const SessionContext = createContext<Session | null | undefined>(undefined)

export function useSession() {
  return useContext(SessionContext)
}
