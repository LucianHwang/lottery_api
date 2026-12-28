import { createClient } from '@supabase/supabase-js'
import { SUPABASE_PUBLISHABLE_KEY, SUPABASE_URL } from '../config/env.ts'

/**
 * 비밀번호 재설정 메일의 링크로 들어왔는지. 아래 라이브러리가 주소에서 로그인 정보를 읽고 지우므로 그 전에 확인한다.
 */
export const openedFromRecoveryLink = new URLSearchParams(window.location.hash.slice(1)).get('type') === 'recovery'

/** 로그인에만 쓴다. 토큰 저장과 갱신도 이 라이브러리가 맡는다. 데이터는 백엔드 API로만 가져온다. */
export const supabase = createClient(SUPABASE_URL, SUPABASE_PUBLISHABLE_KEY)
