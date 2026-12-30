import { TextField } from '../../shared/ui/TextField.tsx'

type Props = {
  label: string
  /** 먼저 입력한 비밀번호 */
  password: string
  value: string
  onChange: (value: string) => void
  error?: string
}

/** 비밀번호를 한 번 더 받는 칸. 입력하는 동안 앞의 비밀번호와 같은지 이름 옆에 바로 알려준다. */
export function PasswordAgainField({ password, value, error, ...props }: Props) {
  const ok = password === value

  return (
    <TextField
      type="password"
      autoComplete="new-password"
      value={value}
      // 한 글자라도 입력하면 이름 옆의 문구가 대신하므로, 칸 아래에는 비어 있을 때만 알린다.
      error={value ? undefined : error}
      check={value ? { ok, message: ok ? '비밀번호가 일치합니다.' : '비밀번호가 일치하지 않습니다.' } : null}
      {...props}
    />
  )
}
