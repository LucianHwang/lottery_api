import { useId, useState, type ComponentProps } from 'react'

type Props = Omit<ComponentProps<'input'>, 'id' | 'onChange' | 'value'> & {
  label: string
  value: string
  onChange: (value: string) => void
  /** 이름 옆에 작게 보여주는 입력 규칙 */
  hint?: string
  error?: string
}

/** 이름과 오류 문구가 붙은 입력 칸. 비밀번호 칸에 `revealable`을 주면 입력한 값을 볼 수 있는 버튼이 생긴다. */
export function TextField({
  label,
  value,
  onChange,
  hint,
  error,
  type = 'text',
  revealable = false,
  ...props
}: Props & { revealable?: boolean }) {
  const id = useId()
  const [revealed, setRevealed] = useState(false)

  return (
    <div>
      <label htmlFor={id} className="mb-1.5 block font-semibold">
        {label}
        {hint && <span className="ml-2 text-sm font-normal text-sub">{hint}</span>}
      </label>
      <div className="relative">
        <input
          id={id}
          type={revealed ? 'text' : type}
          value={value}
          onChange={(event) => onChange(event.target.value)}
          aria-invalid={error !== undefined}
          aria-describedby={error ? `${id}-error` : undefined}
          className={`h-[52px] w-full rounded-xl border bg-white pl-3.5 ${revealable ? 'pr-[72px]' : 'pr-3.5'} ${
            error ? 'border-error' : 'border-field'
          }`}
          {...props}
        />
        {revealable && (
          <button
            type="button"
            aria-label={revealed ? '비밀번호 숨기기' : '비밀번호 보기'}
            onClick={() => setRevealed(!revealed)}
            className="absolute top-1 right-1 h-11 w-[60px] text-[15px] font-medium text-sub"
          >
            {revealed ? '숨기기' : '보기'}
          </button>
        )}
      </div>
      {error && (
        <p id={`${id}-error`} role="alert" className="mt-1.5 text-[15px] text-error">
          {error}
        </p>
      )}
    </div>
  )
}
