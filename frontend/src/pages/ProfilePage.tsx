import { useId, useState, type SubmitEvent } from 'react'
import { useNavigate } from 'react-router'
import { useMe, useUpdateMe, type Member } from '../features/member/api.ts'
import { checkNickname } from '../features/member/validation.ts'
import { focusFirstError } from '../shared/lib/focusFirstError.ts'
import { BackLink } from '../shared/ui/BackLink.tsx'
import { FormLayout } from '../shared/ui/FormLayout.tsx'
import { SubmitButton } from '../shared/ui/SubmitButton.tsx'
import { TextField } from '../shared/ui/TextField.tsx'

const SETTINGS = '/settings'

export function ProfilePage() {
  // RequireMember가 회원 정보를 받은 다음 이 화면을 보여준다.
  const { data: me } = useMe()
  return me ? <ProfileForm me={me} /> : null
}

function ProfileForm({ me }: { me: Member }) {
  const formId = useId()
  const navigate = useNavigate()
  const update = useUpdateMe()
  const [nickname, setNickname] = useState(me.nickname)
  const [submitted, setSubmitted] = useState(false)
  const nicknameError = checkNickname(nickname)

  function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitted(true)
    if (nicknameError) return focusFirstError(event.currentTarget)

    update.mutate(
      { nickname: nickname.trim() },
      { onSuccess: () => navigate(SETTINGS, { replace: true, state: { toast: '내 정보를 수정했어요.' } }) },
    )
  }

  return (
    <FormLayout
      title="내 정보"
      back={<BackLink to={SETTINGS} />}
      footer={
        <>
          {update.isError && (
            <p role="alert" className="mb-2.5 text-[15px] text-error">
              저장하지 못했어요. 잠시 후 다시 시도해 주세요.
            </p>
          )}
          <SubmitButton form={formId} pending={update.isPending}>
            저장
          </SubmitButton>
        </>
      }
    >
      <dl className="mt-6">
        <dt className="font-semibold">이메일</dt>
        <dd className="mt-0.5 break-all text-sub">{me.email}</dd>
      </dl>
      <form id={formId} noValidate onSubmit={handleSubmit} className="mt-5">
        <TextField
          label="닉네임"
          hint="2자 이상"
          autoComplete="nickname"
          maxLength={50}
          value={nickname}
          onChange={setNickname}
          error={submitted ? nicknameError : undefined}
        />
      </form>
    </FormLayout>
  )
}
