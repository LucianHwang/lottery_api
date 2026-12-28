import { useState, type SubmitEvent } from 'react'
import { useLocation } from 'react-router'
import { checkEmail } from '../features/member/validation.ts'
import { supabase } from '../shared/auth/supabase.ts'
import { focusFirstError } from '../shared/lib/focusFirstError.ts'
import { BackLink } from '../shared/ui/BackLink.tsx'
import { FormLayout } from '../shared/ui/FormLayout.tsx'
import { SubmitButton } from '../shared/ui/SubmitButton.tsx'
import { TextField } from '../shared/ui/TextField.tsx'

/** 비밀번호를 재설정하는 링크를 메일로 보낸다. */
export function ForgotPasswordPage() {
  const { state } = useLocation()
  const [email, setEmail] = useState('')
  const [submitted, setSubmitted] = useState(false)
  const [pending, setPending] = useState(false)
  const [formError, setFormError] = useState<string>()
  const [mailSent, setMailSent] = useState(false)
  const emailError = checkEmail(email.trim())
  const back = <BackLink to="/login" state={state} />

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitted(true)
    setFormError(undefined)
    if (emailError) return focusFirstError(event.currentTarget)

    setPending(true)
    const { error } = await supabase.auth.resetPasswordForEmail(email.trim(), {
      // Supabase의 Redirect URLs에 등록한 주소만 쓸 수 있다. 앱으로 출시할 때는 앱을 여는 주소로 바꿔야 한다.
      redirectTo: `${window.location.origin}/reset-password`,
    })
    setPending(false)
    if (!error) return setMailSent(true)
    setFormError(
      error.code === 'over_email_send_rate_limit'
        ? '메일을 너무 자주 요청했어요. 잠시 후 다시 시도해 주세요.'
        : '메일을 보내지 못했어요. 잠시 후 다시 시도해 주세요.',
    )
  }

  if (mailSent) {
    // 가입한 이메일인지 다른 사람이 알 수 없게, 가입 여부와 상관없이 같은 안내를 보여준다.
    return (
      <FormLayout
        title="메일을 확인해 주세요"
        description={`${email.trim()}로 가입했다면 비밀번호를 재설정하는 링크가 도착해요. 메일이 보이지 않으면 스팸함도 확인해 주세요.`}
        back={back}
      >
        {null}
      </FormLayout>
    )
  }

  return (
    <FormLayout
      title="비밀번호 재설정"
      description="가입한 이메일로 비밀번호를 재설정하는 링크를 보내 드려요."
      back={back}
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
        {formError && (
          <p role="alert" className="-mt-1.5 text-[15px] text-error">
            {formError}
          </p>
        )}
        <SubmitButton pending={pending}>메일 받기</SubmitButton>
      </form>
    </FormLayout>
  )
}
