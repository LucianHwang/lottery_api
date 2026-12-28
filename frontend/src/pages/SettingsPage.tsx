import { Link } from 'react-router'
import { useMe } from '../features/member/api.ts'
import { supabase } from '../shared/auth/supabase.ts'
import { ChevronIcon } from '../shared/ui/ChevronIcon.tsx'

export function SettingsPage() {
  // RequireMember가 회원 정보를 받은 다음 이 화면을 보여주므로 기다리는 화면은 따로 두지 않는다.
  const { data: me } = useMe()
  if (!me) return null

  return (
    <>
      <title>설정 | LottoMate</title>
      <header className="flex min-h-[76px] items-center px-5 pt-5 pb-3">
        <h1 className="text-[28px] leading-[1.3] font-bold">설정</h1>
      </header>
      <ul>
        <li className="border-b border-line">
          <Link to="/settings/profile" className="flex items-center justify-between gap-3 px-5 py-4">
            <span className="min-w-0">
              <span className="block text-[17px] font-semibold">내 정보</span>
              <span className="block truncate text-[15px] text-sub">{me.nickname}</span>
            </span>
            <ChevronIcon className="-rotate-90" />
          </Link>
        </li>
        <li className="border-b border-line">
          {/* 로그아웃하면 RequireMember가 로그인 화면으로 보낸다. */}
          <button
            type="button"
            onClick={() => supabase.auth.signOut({ scope: 'local' })}
            className="w-full px-5 py-4 text-left text-[17px] font-semibold"
          >
            로그아웃
          </button>
        </li>
        <li className="border-b border-line">
          <Link to="/settings/withdrawal" className="block px-5 py-4 text-[17px] font-semibold text-sub">
            회원 탈퇴
          </Link>
        </li>
      </ul>
    </>
  )
}
