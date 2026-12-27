import { createClient } from '@supabase/supabase-js'
import { SUPABASE_PUBLISHABLE_KEY, SUPABASE_URL } from '../config/env.ts'

/** 로그인에만 쓴다. 토큰 저장과 갱신도 이 라이브러리가 맡는다. 데이터는 백엔드 API로만 가져온다. */
export const supabase = createClient(SUPABASE_URL, SUPABASE_PUBLISHABLE_KEY)
