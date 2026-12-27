export type Agreements = { terms: boolean; privacy: boolean }

const ITEMS = [
  { key: 'terms', label: '이용약관 동의' },
  { key: 'privacy', label: '개인정보 처리방침 동의' },
] as const

type Props = {
  value: Agreements
  onChange: (value: Agreements) => void
  error?: string
}

/** 약관 동의. 약관 글이 준비되면 항목마다 "보기" 버튼을 추가한다. */
export function AgreementFields({ value, onChange, error }: Props) {
  return (
    <div>
      {ITEMS.map(({ key, label }) => (
        <label key={key} className="flex min-h-11 cursor-pointer items-center gap-2.5">
          <input
            type="checkbox"
            checked={value[key]}
            onChange={(event) => onChange({ ...value, [key]: event.target.checked })}
            aria-invalid={error !== undefined && !value[key]}
            className="size-[22px] shrink-0 accent-brand"
          />
          <span>
            {label} <span className="text-sub">(필수)</span>
          </span>
        </label>
      ))}
      {error && (
        <p role="alert" className="mt-1 text-[15px] text-error">
          {error}
        </p>
      )}
    </div>
  )
}
