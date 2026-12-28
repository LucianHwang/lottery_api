import { useState, type SubmitEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { checkNewPassword, checkPasswordAgain } from '../features/member/validation.ts'
import { useSession } from '../shared/auth/session.ts'
import { openedFromRecoveryLink, supabase } from '../shared/auth/supabase.ts'
import { focusFirstError } from '../shared/lib/focusFirstError.ts'
import { BackLink } from '../shared/ui/BackLink.tsx'
import { FormLayout } from '../shared/ui/FormLayout.tsx'
import { SubmitButton } from '../shared/ui/SubmitButton.tsx'
import { TextField } from '../shared/ui/TextField.tsx'

/** 재설정 메일의 링크로 여는 화면. 링크를 누르면 Supabase가 로그인시켜 주므로 새 비밀번호만 받는다. */
export function ResetPasswordPage() {
  const navigate = useNavigate()
  const session = useSession()
  const [password, setPassword] = useState('')
  const [passwordAgain, setPasswordAgain] = useState('')
  const [submitted, setSubmitted] = useState(false)
  const [pending, setPending] = useState(false)
  const [formError, setFormError] = useState<string>()

  if (session === undefined) return null
  // 링크가 만료됐거나, 이미 썼거나, 주소를 직접 입력한 경우
  if (!session || !openedFromRecoveryLink) {
    return (
      <FormLayout
        title="링크를 다시 받아 주세요"
        description="링크가 만료됐거나 이미 사용한 링크예요."
        back={<BackLink to="/login" />}
      >
        <Link
          to="/forgot-password"
          replace
          className="mt-6 flex h-[52px] items-center justify-center rounded-xl bg-brand text-[17px] font-semibold text-white"
        >
          메일 다시 받기
        </Link>
      </FormLayout>
    )
  }

  const errors = {
    password: checkNewPassword(password),
    passwordAgain: checkPasswordAgain(password, passwordAgain),
  }
  const shown: Partial<typeof errors> = submitted ? errors : {}

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitted(true)
    setFormError(undefined)
    if (errors.password || errors.passwordAgain) return focusFirstError(event.currentTarget)

    setPending(true)
    const { error } = await supabase.auth.updateUser({ password })
    if (!error) return navigate('/draws', { replace: true, state: { toast: '비밀번호를 바꿨어요.' } })
    setPending(false)
    setFormError(
      error.code === 'same_password'
        ? '지금 비밀번호와 다른 비밀번호로 정해 주세요.'
        : error.code === 'weak_password'
          ? '더 어려운 비밀번호로 정해 주세요.'
          : '비밀번호를 바꾸지 못했어요. 잠시 후 다시 시도해 주세요.',
    )
  }

  return (
    <FormLayout title="새 비밀번호" description={`${session.user.email} 계정의 비밀번호를 새로 정해 주세요.`}>
      <form noValidate onSubmit={handleSubmit} className="mt-6 flex flex-col gap-4">
        <TextField
          label="새 비밀번호"
          hint="8자 이상"
          type="password"
          autoComplete="new-password"
          revealable
          value={password}
          onChange={setPassword}
          error={shown.password}
        />
        <TextField
          label="새 비밀번호 확인"
          type="password"
          autoComplete="new-password"
          value={passwordAgain}
          onChange={setPasswordAgain}
          error={shown.passwordAgain}
        />
        {formError && (
          <p role="alert" className="-mt-1.5 text-[15px] text-error">
            {formError}
          </p>
        )}
        <SubmitButton pending={pending}>비밀번호 바꾸기</SubmitButton>
      </form>
    </FormLayout>
  )
}
