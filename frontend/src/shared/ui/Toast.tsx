import { useEffect } from 'react'
import { useLocation, useNavigate } from 'react-router'

/** 화면을 옮기면서 `state: { toast: '문구' }`를 넘기면 잠깐 보여준다. */
export function Toast() {
  const { pathname, search, state } = useLocation()
  const navigate = useNavigate()
  const message: string | undefined = state?.toast

  useEffect(() => {
    if (!message) return
    // 새로고침해도 다시 나오지 않게 넘겨받은 문구를 지운다.
    const timer = setTimeout(() => navigate(pathname + search, { replace: true, preventScrollReset: true }), 3000)
    return () => clearTimeout(timer)
  }, [message, navigate, pathname, search])

  if (!message) return null
  return (
    <p
      role="status"
      className="fixed inset-x-0 bottom-[calc(90px+env(safe-area-inset-bottom))] mx-auto w-[calc(100%-40px)] max-w-[440px] rounded-xl bg-ink px-4 py-3.5 text-center text-white"
    >
      {message}
    </p>
  )
}
