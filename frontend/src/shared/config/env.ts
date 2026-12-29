/** 값이 없거나 잘못되면 화면을 띄우지 않고 바로 알린다. 배포할 때 빠뜨린 값을 일찍 찾기 위해서다. */
function requireUrl(name: string, value: string | undefined): string {
  if (!value || !/^https?:\/\//.test(value)) {
    throw new Error(`${name}에 http(s)로 시작하는 주소를 설정해 주세요.`)
  }
  return value.replace(/\/+$/, '')
}

function requireValue(name: string, value: string | undefined): string {
  if (!value) throw new Error(`${name}을(를) 설정해 주세요.`)
  return value
}

/** 백엔드 주소. 끝의 `/`는 제거한다. */
export const API_BASE_URL = requireUrl('VITE_API_BASE_URL', import.meta.env.VITE_API_BASE_URL)

export const SUPABASE_URL = requireUrl('VITE_SUPABASE_URL', import.meta.env.VITE_SUPABASE_URL)

export const SUPABASE_PUBLISHABLE_KEY = requireValue(
  'VITE_SUPABASE_PUBLISHABLE_KEY',
  import.meta.env.VITE_SUPABASE_PUBLISHABLE_KEY,
)

/** 카카오맵 JavaScript 키 */
export const KAKAO_MAP_KEY = requireValue('VITE_KAKAO_MAP_KEY', import.meta.env.VITE_KAKAO_MAP_KEY)
