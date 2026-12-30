import { useQueryClient } from '@tanstack/react-query'
import { useState, type SubmitEvent } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router'
import { AgreementFields } from '../features/member/AgreementFields.tsx'
import { meKey, registerMember } from '../features/member/api.ts'
import { PasswordAgainField } from '../features/member/PasswordAgainField.tsx'
import { useReturnTo } from '../features/member/useReturnTo.ts'
import {
  checkAgreements,
  checkEmail,
  checkNewPassword,
  checkNickname,
  checkPasswordAgain,
} from '../features/member/validation.ts'
import { useSession } from '../shared/auth/session.ts'
import { supabase } from '../shared/auth/supabase.ts'
import { focusFirstError } from '../shared/lib/focusFirstError.ts'
import { BackLink } from '../shared/ui/BackLink.tsx'
import { FormLayout } from '../shared/ui/FormLayout.tsx'
import { SubmitButton } from '../shared/ui/SubmitButton.tsx'
import { TextField } from '../shared/ui/TextField.tsx'

/** Supabase에 계정을 만든 다음, 닉네임과 동의 내역을 백엔드에 저장한다. */
export function SignupPage() {
  const { state } = useLocation()
  const returnTo = useReturnTo()
  const navigate = useNavigate()
  const session = useSession()
  const queryClient = useQueryClient()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [passwordAgain, setPasswordAgain] = useState('')
  const [nickname, setNickname] = useState('')
  const [agreements, setAgreements] = useState({ terms: false, privacy: false })
  const [submitted, setSubmitted] = useState(false)
  const [pending, setPending] = useState(false)
  const [takenEmail, setTakenEmail] = useState<string>()
  const [formError, setFormError] = useState<string>()
  const [mailSent, setMailSent] = useState(false)

  // 이미 로그인한 사람은 가입할 필요가 없다. 가입을 처리하는 동안에는 이 화면이 이동을 맡는다.
  if (session && !pending) return <Navigate to="/login" replace state={state} />

  const errors = {
    email:
      checkEmail(email.trim()) ??
      (email.trim() === takenEmail ? '이미 가입된 이메일이에요. 로그인해 주세요.' : undefined),
    password: checkNewPassword(password),
    passwordAgain: checkPasswordAgain(password, passwordAgain),
    nickname: checkNickname(nickname),
    agreements: checkAgreements(agreements),
  }
  const shown: Partial<typeof errors> = submitted ? errors : {}

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    setSubmitted(true)
    setFormError(undefined)
    if (Object.values(errors).some(Boolean)) return focusFirstError(form)

    setPending(true)
    const { data, error } = await supabase.auth.signUp({ email: email.trim(), password })
    if (error || !data.session) {
      setPending(false)
      // 이메일 인증이 켜져 있으면 계정은 만들어졌지만 아직 로그인되지 않는다.
      if (!error) return setMailSent(true)
      if (error.code === 'user_already_exists' || error.code === 'email_exists') {
        setTakenEmail(email.trim())
        return focusFirstError(form)
      }
      return setFormError(
        error.code === 'weak_password'
          ? '더 어려운 비밀번호로 정해 주세요.'
          : '가입하지 못했어요. 잠시 후 다시 시도해 주세요.',
      )
    }

    try {
      const member = await registerMember({
        nickname: nickname.trim(),
        termsAgreed: agreements.terms,
        privacyAgreed: agreements.privacy,
      })
      queryClient.setQueryData(meKey(member.id), member)
      navigate(returnTo, { replace: true, state: { toast: '가입이 완료됐어요.' } })
    } catch {
      // 계정은 만들어졌으므로 닉네임과 동의만 다시 받는다.
      navigate('/signup/complete', { replace: true, state })
    }
  }

  if (mailSent) {
    return (
      <FormLayout
        title="메일을 확인해 주세요"
        description={`${email.trim()}로 보낸 메일의 링크를 누른 다음 로그인해 주세요.`}
        back={<BackLink to="/login" state={state} />}
      >
        {null}
      </FormLayout>
    )
  }

  return (
    <FormLayout title="회원가입" back={<BackLink to="/login" state={state} />}>
      <form noValidate onSubmit={handleSubmit} className="mt-[18px] flex flex-col gap-4">
        <TextField
          label="이메일"
          type="email"
          autoComplete="email"
          value={email}
          onChange={setEmail}
          error={shown.email}
        />
        <TextField
          label="비밀번호"
          hint="8자 이상"
          type="password"
          autoComplete="new-password"
          revealable
          value={password}
          onChange={setPassword}
          error={shown.password}
        />
        <PasswordAgainField
          label="비밀번호 확인"
          password={password}
          value={passwordAgain}
          onChange={setPasswordAgain}
          error={shown.passwordAgain}
        />
        <TextField
          label="닉네임"
          hint="2자 이상"
          autoComplete="nickname"
          maxLength={50}
          value={nickname}
          onChange={setNickname}
          error={shown.nickname}
        />
        <AgreementFields value={agreements} onChange={setAgreements} error={shown.agreements} />
        {formError && (
          <p role="alert" className="text-[15px] text-error">
            {formError}
          </p>
        )}
        <SubmitButton pending={pending}>회원가입</SubmitButton>
      </form>
    </FormLayout>
  )
}
