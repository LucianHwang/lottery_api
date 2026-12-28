import { useId, useRef, useState, type SubmitEvent } from 'react'
import { hasCode } from '../../shared/api/client.ts'
import { focusFirstError } from '../../shared/lib/focusFirstError.ts'
import { BackLink } from '../../shared/ui/BackLink.tsx'
import { ChevronIcon } from '../../shared/ui/ChevronIcon.tsx'
import { FormLayout } from '../../shared/ui/FormLayout.tsx'
import { SubmitButton } from '../../shared/ui/SubmitButton.tsx'
import { TextField } from '../../shared/ui/TextField.tsx'
import type { MyNumberInput, UpcomingDraw } from './api.ts'
import { drawLabel } from './drawLabel.ts'
import { LeaveDialog } from './LeaveDialog.tsx'
import { LimitDialog } from './LimitDialog.tsx'
import { NumberPicker, PICK_COUNT } from './NumberPicker.tsx'

type Props = {
  title: string
  backTo: string
  initial: MyNumberInput
  /** 고를 수 있는 회차. 비어 있지 않아야 한다. */
  draws: UpcomingDraw[]
  /** 저장하고 다음 화면으로 옮긴다. 실패하면 오류를 던진다. */
  onSave: (input: MyNumberInput) => Promise<void>
}

/** 번호 추가와 번호 수정이 함께 쓰는 입력 화면 */
export function NumberForm({ title, backTo, initial, draws, onSave }: Props) {
  const formId = useId()
  const memoId = useId()
  // 입력하는 동안 `initial`이 새로 만들어져도 처음 값과 비교하도록 따로 담아 둔다.
  const [start] = useState({ ...initial, targetDrawNo: initial.targetDrawNo ?? draws[0].drawNo })
  const saved = useRef(false)
  const [numbers, setNumbers] = useState(initial.numbers)
  const [weekly, setWeekly] = useState(initial.repeatWeekly)
  const [drawNo, setDrawNo] = useState(start.targetDrawNo)
  const [name, setName] = useState(initial.title)
  const [memo, setMemo] = useState(initial.memo ?? '')
  const [submitted, setSubmitted] = useState(false)
  const [pending, setPending] = useState(false)
  const [formError, setFormError] = useState<string>()
  const [limitOpen, setLimitOpen] = useState(false)

  const numbersMissing = numbers.length < PICK_COUNT
  const nameMissing = !name.trim()

  const changed =
    numbers.join() !== start.numbers.join() ||
    weekly !== start.repeatWeekly ||
    (!weekly && drawNo !== start.targetDrawNo) ||
    name !== start.title ||
    memo !== (start.memo ?? '')

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setSubmitted(true)
    setFormError(undefined)
    if (numbersMissing || nameMissing) return focusFirstError(event.currentTarget)

    setPending(true)
    // 저장하고 나갈 때는 묻지 않는다.
    saved.current = true
    try {
      await onSave({
        title: name.trim(),
        numbers,
        repeatWeekly: weekly,
        targetDrawNo: weekly ? undefined : drawNo,
        memo: memo.trim() || undefined,
      })
    } catch (error) {
      saved.current = false
      setPending(false)
      if (hasCode(error, 'LOTTO_NUMBER_LIMIT_EXCEEDED')) return setLimitOpen(true)
      setFormError(
        hasCode(error, 'LOTTO_NUMBER_DRAW_NOT_SELECTABLE')
          ? '이미 추첨한 회차예요. 다른 회차를 골라 주세요.'
          : '저장하지 못했어요. 잠시 후 다시 시도해 주세요.',
      )
    }
  }

  return (
    <FormLayout
      title={title}
      back={<BackLink to={backTo} />}
      footer={
        <>
          {formError && (
            <p role="alert" className="mb-2.5 text-[15px] text-error">
              {formError}
            </p>
          )}
          <SubmitButton form={formId} pending={pending}>
            저장
          </SubmitButton>
        </>
      }
    >
      <form id={formId} noValidate onSubmit={handleSubmit} className="mt-4">
        <NumberPicker value={numbers} onChange={setNumbers} invalid={submitted && numbersMissing} />

        <fieldset className="mt-6">
          <legend className="font-semibold">확인할 회차</legend>
          <WhenOption label="매주 확인" checked={weekly} onSelect={() => setWeekly(true)} />
          <WhenOption label="한 회차만 확인" checked={!weekly} onSelect={() => setWeekly(false)} />
          {!weekly && (
            <div className="relative mt-1">
              <select
                aria-label="확인할 회차 고르기"
                value={drawNo}
                onChange={(event) => setDrawNo(Number(event.target.value))}
                className="h-[52px] w-full appearance-none rounded-xl border border-field bg-white pr-11 pl-3.5"
              >
                {draws.map((draw) => (
                  <option key={draw.drawNo} value={draw.drawNo}>
                    {drawLabel(draw.drawNo, draw.drawDate)}
                  </option>
                ))}
              </select>
              <ChevronIcon className="pointer-events-none absolute top-4 right-3.5" />
            </div>
          )}
        </fieldset>

        <div className="mt-5 flex flex-col gap-4">
          <TextField
            label="이름"
            autoComplete="off"
            maxLength={100}
            value={name}
            onChange={setName}
            error={submitted && nameMissing ? '이름을 입력해 주세요.' : undefined}
          />
          <div>
            <label htmlFor={memoId} className="mb-1.5 block font-semibold">
              메모
              <span className="ml-2 text-sm font-normal text-sub">선택</span>
            </label>
            <textarea
              id={memoId}
              rows={2}
              maxLength={500}
              value={memo}
              onChange={(event) => setMemo(event.target.value)}
              className="block w-full resize-none rounded-xl border border-field bg-white px-3.5 py-3"
            />
          </div>
        </div>
      </form>
      <LeaveDialog shouldAsk={() => changed && !saved.current} />
      <LimitDialog open={limitOpen} onClose={() => setLimitOpen(false)} />
    </FormLayout>
  )
}

function WhenOption({ label, checked, onSelect }: { label: string; checked: boolean; onSelect: () => void }) {
  return (
    <label className="flex min-h-11 cursor-pointer items-center gap-2.5">
      <input type="radio" name="when" checked={checked} onChange={onSelect} className="size-[22px] shrink-0 accent-brand" />
      {label}
    </label>
  )
}
