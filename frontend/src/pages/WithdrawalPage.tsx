import { useState, type SubmitEvent } from 'react'
import { useNavigate } from 'react-router'
import { useMe, withdrawMember } from '../features/member/api.ts'
import { supabase } from '../shared/auth/supabase.ts'
import { focusFirstError } from '../shared/lib/focusFirstError.ts'
import { BackLink } from '../shared/ui/BackLink.tsx'
import { FormLayout } from '../shared/ui/FormLayout.tsx'
import { SubmitButton } from '../shared/ui/SubmitButton.tsx'
import { TextField } from '../shared/ui/TextField.tsx'

export function WithdrawalPage() {
  const navigate = useNavigate()
  const { data: me } = useMe()
  const [password, setPassword] = useState('')
  const [submitted, setSubmitted] = useState(false)
  const [pending, setPending] = useState(false)
  const [formError, setFormError] = useState<string>()

  // RequireMember가 회원 정보를 받은 다음 이 화면을 보여준다.
  if (!me) return null
  const { email } = me
  const passwordError = password ? undefined : '비밀번호를 입력해 주세요.'

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitted(true)
    setFormError(undefined)
    if (passwordError) return focusFirstError(event.currentTarget)

    setPending(true)
    try {
      // 비밀번호는 Supabase만 알고 있으므로 다시 로그인해 본인인지 확인한다.
      const { error } = await supabase.auth.signInWithPassword({ email, password })
      if (error?.code === 'invalid_credentials') {
        setPending(false)
        return setFormError('비밀번호를 확인해 주세요.')
      }
      if (error) throw error
      await withdrawMember()
    } catch {
      setPending(false)
      return setFormError('탈퇴하지 못했어요. 잠시 후 다시 시도해 주세요.')
    }
    // 이 화면이 남아 있을 때 로그아웃되면 RequireMember가 로그인 화면으로 보낸다.
    // flushSync로 화면을 바로 바꾼 다음 로그아웃한다.
    await navigate('/draws', {
      replace: true,
      flushSync: true,
      state: { toast: '탈퇴했어요. 이용해 주셔서 고마워요.' },
    })
    await supabase.auth.signOut({ scope: 'local' })
  }

  return (
    <FormLayout title="회원 탈퇴" back={<BackLink to="/settings" />}>
      <ul className="mt-4 flex list-disc flex-col gap-1.5 pl-5">
        <li>저장한 번호와 당첨 결과를 다시 볼 수 없어요.</li>
        <li>탈퇴하면 되돌릴 수 없어요. 같은 이메일로 다시 가입해도 이전 기록은 이어지지 않아요.</li>
      </ul>
      <form noValidate onSubmit={handleSubmit} className="mt-7 flex flex-col gap-4">
        <TextField
          label="비밀번호"
          hint="본인 확인을 위해 입력해 주세요"
          type="password"
          autoComplete="current-password"
          revealable
          value={password}
          onChange={setPassword}
          error={submitted ? passwordError : undefined}
        />
        {formError && (
          <p role="alert" className="-mt-1.5 text-[15px] text-error">
            {formError}
          </p>
        )}
        <SubmitButton pending={pending} danger>
          탈퇴하기
        </SubmitButton>
      </form>
    </FormLayout>
  )
}
