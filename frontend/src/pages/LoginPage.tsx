import { useQueryClient } from '@tanstack/react-query'
import { useState, type SubmitEvent } from 'react'
import { Link, Navigate, useLocation } from 'react-router'
import { useMe } from '../features/member/api.ts'
import { useReturnTo } from '../features/member/useReturnTo.ts'
import { checkEmail } from '../features/member/validation.ts'
import { hasCode } from '../shared/api/client.ts'
import { useSession } from '../shared/auth/session.ts'
import { supabase } from '../shared/auth/supabase.ts'
import { PASSWORD_RESET_OPEN } from '../shared/config/features.ts'
import { focusFirstError } from '../shared/lib/focusFirstError.ts'
import { BackLink } from '../shared/ui/BackLink.tsx'
import { FormLayout } from '../shared/ui/FormLayout.tsx'
import { OutlineLink } from '../shared/ui/OutlineLink.tsx'
import { SubmitButton } from '../shared/ui/SubmitButton.tsx'
import { TextField } from '../shared/ui/TextField.tsx'

/** 로그인한 뒤 어디로 갈지는 회원 정보를 보고 정한다. 회원 정보가 없으면 가입 마무리 화면으로 보낸다. */
export function LoginPage() {
  const { state } = useLocation()
  const returnTo = useReturnTo()
  const session = useSession()
  const me = useMe()
  const queryClient = useQueryClient()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [submitted, setSubmitted] = useState(false)
  const [pending, setPending] = useState(false)
  const [loginError, setLoginError] = useState<string>()

  if (session === undefined) return null
  if (session && me.data) return <Navigate to={returnTo} replace />
  if (session && hasCode(me.error, 'MEMBER_NOT_REGISTERED')) {
    return <Navigate to="/signup/complete" replace state={state} />
  }

  const emailError = checkEmail(email.trim())
  const passwordError = password ? undefined : '비밀번호를 입력해 주세요.'
  const checkingMember = session !== null && me.isFetching
  const formError = loginError ?? (session && !checkingMember ? memberErrorMessage(me.error) : undefined)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitted(true)
    setLoginError(undefined)
    if (emailError || passwordError) return focusFirstError(event.currentTarget)

    setPending(true)
    const { error } = await supabase.auth.signInWithPassword({ email: email.trim(), password })
    if (error) {
      setLoginError(
        error.code === 'invalid_credentials'
          ? '이메일 또는 비밀번호를 확인해 주세요.'
          : error.code === 'email_not_confirmed'
            ? '이메일 인증이 아직 끝나지 않았어요. 받은 메일의 링크를 눌러 주세요.'
            : '로그인하지 못했어요. 잠시 후 다시 시도해 주세요.',
      )
    } else {
      // 앞서 회원 정보를 불러오지 못했던 계정이면 다시 확인한다.
      await queryClient.refetchQueries({ queryKey: ['me'], type: 'active' }, { cancelRefetch: false })
    }
    setPending(false)
  }

  return (
    <FormLayout
      title="로그인"
      description="내 번호를 저장하고 당첨 결과를 확인할 수 있어요."
      back={<BackLink to="/draws" from={['/landing']} />}
    >
      <form noValidate onSubmit={handleSubmit} className="mt-6 flex flex-col gap-4">
        <TextField
          label="이메일"
          type="email"
          autoComplete="email"
          value={email}
          onChange={setEmail}
          error={submitted ? emailError : undefined}
        />
        <TextField
          label="비밀번호"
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
        <div className="mt-2 flex flex-col gap-2.5">
          <SubmitButton pending={pending || checkingMember}>로그인</SubmitButton>
          <OutlineLink large to="/signup" state={state}>
            회원가입
          </OutlineLink>
          {PASSWORD_RESET_OPEN && (
            <Link
              to="/forgot-password"
              state={state}
              className="flex h-11 items-center justify-center self-center px-3 text-[15px] font-medium text-sub"
            >
              비밀번호를 잊으셨나요?
            </Link>
          )}
        </div>
      </form>
    </FormLayout>
  )
}

function memberErrorMessage(error: unknown): string | undefined {
  if (!error) return undefined
  if (hasCode(error, 'AUTH_WITHDRAWN_USER', 'AUTH_SUSPENDED_USER')) return error.message
  if (hasCode(error, 'AUTH_INVALID_TOKEN')) return '로그인이 풀렸어요. 다시 로그인해 주세요.'
  return '회원 정보를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.'
}
