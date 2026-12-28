import { useId, useRef, useState } from 'react'
import { ballColor } from '../../shared/ui/ballColor.ts'

const ALL_NUMBERS = Array.from({ length: 45 }, (_, index) => index + 1)
export const PICK_COUNT = 6

type Props = {
  value: number[]
  onChange: (value: number[]) => void
  /** 6개를 고르지 않고 저장을 눌렀는지 */
  invalid: boolean
}

/** 1~45에서 6개를 눌러 고른다. 고른 번호는 위에 작은 수부터 보여준다. */
export function NumberPicker({ value, onChange, invalid }: Props) {
  const helpId = useId()
  const gridRef = useRef<HTMLDivElement>(null)
  // 6개를 고른 뒤 다른 번호를 더 눌렀는지
  const [overflowed, setOverflowed] = useState(false)
  const left = PICK_COUNT - value.length

  function toggle(number: number) {
    const picked = value.includes(number)
    if (!picked && left === 0) return setOverflowed(true)
    setOverflowed(false)
    onChange(picked ? value.filter((other) => other !== number) : [...value, number].sort((a, b) => a - b))
  }

  /** 위에서 뺀 번호는 버튼이 사라지므로, 키보드 초점을 번호판의 같은 번호로 옮긴다. */
  function removeFromTop(number: number) {
    toggle(number)
    gridRef.current?.querySelectorAll('button')[number - 1].focus({ preventScroll: true })
  }

  let help = `${left}개 더 골라 주세요.`
  if (left === PICK_COUNT) help = '번호 6개를 골라 주세요.'
  if (left === 0) help = `${overflowed ? '이미 6개를' : '6개를 모두'} 골랐어요. 고른 번호를 누르면 빠져요.`

  return (
    <div
      role="group"
      aria-label="번호 고르기"
      aria-describedby={helpId}
      aria-invalid={invalid}
      tabIndex={-1}
      className="scroll-mt-20 outline-none"
    >
      <div role="group" aria-label="고른 번호" className="flex justify-between">
        {Array.from({ length: PICK_COUNT }, (_, index) => {
          const number = value[index]
          const shape = 'aspect-square w-[13%] max-w-[46px] rounded-full'
          if (!number) {
            return (
              <span
                key={index}
                className={`${shape} border-2 border-dashed ${invalid ? 'border-error' : 'border-field'}`}
              />
            )
          }
          return (
            <button
              key={index}
              type="button"
              aria-label={`${number} 빼기`}
              onClick={() => removeFromTop(number)}
              className={`${shape} text-[19px] leading-none font-bold ${ballColor(number)}`}
            >
              {number}
            </button>
          )
        })}
      </div>
      <p id={helpId} role="status" className={`mt-2.5 mb-3 text-[15px] ${invalid || overflowed ? 'text-error' : 'text-sub'}`}>
        {help}
      </p>
      {/* 양끝을 위의 공과 맞춘다. 아주 좁은 화면에서는 버튼이 작아지지 않게 한 줄에 6개만 둔다. */}
      <div
        ref={gridRef}
        className="grid grid-cols-[repeat(7,minmax(0,44px))] justify-between gap-y-1 max-[347px]:grid-cols-[repeat(6,minmax(0,44px))]"
      >
        {ALL_NUMBERS.map((number) => {
          const picked = value.includes(number)
          const look = picked
            ? `${ballColor(number)} font-bold`
            : `border border-outline bg-white font-medium ${left === 0 ? 'text-sub' : ''}`
          return (
            <button
              key={number}
              type="button"
              aria-pressed={picked}
              onClick={() => toggle(number)}
              className={`aspect-square w-full rounded-full text-[17px] leading-none ${look}`}
            >
              {number}
            </button>
          )
        })}
      </div>
    </div>
  )
}
