const apiBaseUrl = import.meta.env.VITE_API_BASE_URL

if (!apiBaseUrl || !/^https?:\/\//.test(apiBaseUrl)) {
  throw new Error('VITE_API_BASE_URL에 http(s)로 시작하는 백엔드 주소를 설정해 주세요.')
}

/** 백엔드 주소. 끝의 `/`는 제거한다. */
export const API_BASE_URL = apiBaseUrl.replace(/\/+$/, '')
