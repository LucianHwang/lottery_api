import { FilledButton } from './FilledButton.tsx'

type Props = {
  children: string
  pending: boolean
  form?: string
  /** 탈퇴처럼 되돌릴 수 없는 일이면 빨간색으로 보여준다. */
  danger?: boolean
}

/** 입력 화면의 저장 버튼. 처리하는 동안에는 두 번 눌리지 않게 막는다. 입력 칸 바깥에 둘 때는 `form`에 폼의 id를 준다. */
export function SubmitButton({ children, pending, form, danger = false }: Props) {
  return (
    <FilledButton type="submit" form={form} disabled={pending} danger={danger} className="w-full">
      {pending ? '잠시만 기다려 주세요' : children}
    </FilledButton>
  )
}
