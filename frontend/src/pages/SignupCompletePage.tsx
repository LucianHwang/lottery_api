import { useQueryClient } from '@tanstack/react-query'
import { useState, type SubmitEvent } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router'
import { AgreementFields } from '../features/member/AgreementFields.tsx'
import { meKey, registerMember, useMe } from '../features/member/api.ts'
import { useReturnTo } from '../features/member/useReturnTo.ts'
import { checkAgreements, checkNickname } from '../features/member/validation.ts'
import { hasCode } from '../shared/api/client.ts'
import { useSession } from '../shared/auth/session.ts'
import { supabase } from '../shared/auth/supabase.ts'
import { focusFirstError } from '../shared/lib/focusFirstError.ts'
import { FormLayout } from '../shared/ui/FormLayout.tsx'
import { SubmitButton } from '../shared/ui/SubmitButton.tsx'
import { TextField } from '../shared/ui/TextField.tsx'

/** 계정은 만들어졌지만 닉네임과 동의 저장이 끊긴 사람만 보는 화면 */
export function SignupCompletePage() {
  const { state } = useLocation()
  const returnTo = useReturnTo()
  const navigate = useNavigate()
  const session = useSession()
  const me = useMe()
  const queryClient = useQueryClient()
  const [nickname, setNickname] = useState('')
  const [agreements, setAgreements] = useState({ terms: false, privacy: false })
  const [submitted, setSubmitted] = useState(false)
  const [pending, setPending] = useState(false)
  const [formError, setFormError] = useState<string>()

  if (session === undefined || (session && me.isPending)) return null
  // 그 밖의 경우(로그인 안 함, 이미 회원, 탈퇴 등)는 로그인 화면이 알맞은 곳으로 보낸다.
  if (!pending && !(session && hasCode(me.error, 'MEMBER_NOT_REGISTERED'))) {
    return <Navigate to="/login" replace state={state} />
  }

  const errors = { nickname: checkNickname(nickname), agreements: checkAgreements(agreements) }
  const shown: Partial<typeof errors> = submitted ? errors : {}

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitted(true)
    setFormError(undefined)
    if (errors.nickname || errors.agreements) return focusFirstError(event.currentTarget)

    setPending(true)
    try {
      const member = await registerMember({
        nickname: nickname.trim(),
        termsAgreed: agreements.terms,
        privacyAgreed: agreements.privacy,
      })
      queryClient.setQueryData(meKey(member.id), member)
      navigate(returnTo, { replace: true, state: { toast: '가입이 완료됐어요.' } })
    } catch {
      setPending(false)
      setFormError('저장하지 못했어요. 잠시 후 다시 시도해 주세요.')
    }
  }

  return (
    <FormLayout
      title="가입 마무리"
      description="닉네임과 약관 동의만 하면 가입이 끝나요."
      action={
        <button
          type="button"
          onClick={() => supabase.auth.signOut({ scope: 'local' })}
          className="h-11 px-3 text-[15px] font-medium text-sub"
        >
          로그아웃
        </button>
      }
    >
      <form noValidate onSubmit={handleSubmit} className="mt-6 flex flex-col gap-4">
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
        <SubmitButton pending={pending}>가입 완료</SubmitButton>
      </form>
    </FormLayout>
  )
}
