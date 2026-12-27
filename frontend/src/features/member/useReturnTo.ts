import { useLocation, type Location } from 'react-router'

/** 로그인이 끝나면 돌아갈 화면. 로그인이 필요한 화면에서 왔으면 그 화면, 아니면 회차 화면이다. */
export function useReturnTo(): Location | string {
  return useLocation().state?.from ?? '/draws'
}
