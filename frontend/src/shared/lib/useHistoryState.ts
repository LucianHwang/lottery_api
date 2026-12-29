import { useLocation, useNavigate } from 'react-router'

/**
 * 방문 기록에 두는 상태. 쓰는 법은 useState와 같지만, 다른 화면에 갔다가 뒤로 와도 남아 있다.
 * 링크로 새로 들어오면 처음 값부터 시작한다. 한 화면에서 여러 개를 쓰면 key를 다르게 한다.
 * 한 번에 하나만 바꿀 수 있으므로, 함께 바뀌는 값은 객체 하나로 묶는다.
 */
export function useHistoryState<T>(key: string, initial: T): [T, (value: T) => void] {
  const { search, state } = useLocation()
  const navigate = useNavigate()

  function setValue(value: T) {
    navigate({ search }, { replace: true, preventScrollReset: true, state: { ...state, [key]: value } })
  }

  return [state?.[key] ?? initial, setValue]
}
