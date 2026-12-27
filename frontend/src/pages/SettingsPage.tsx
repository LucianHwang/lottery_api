import { supabase } from '../shared/auth/supabase.ts'
import { OutlineButton } from '../shared/ui/OutlineButton.tsx'
import { ComingSoonPage } from './ComingSoonPage.tsx'

/** 설정 화면을 만들기 전까지 로그아웃만 할 수 있게 둔다. 로그아웃하면 RequireMember가 로그인 화면으로 보낸다. */
export function SettingsPage() {
  return (
    <ComingSoonPage name="설정">
      <OutlineButton onClick={() => supabase.auth.signOut({ scope: 'local' })}>로그아웃</OutlineButton>
    </ComingSoonPage>
  )
}
