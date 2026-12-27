import { ballColor } from './ballColor.ts'

type Size = 'large' | 'small'

const SIZE_CLASS: Record<Size, { row: string; ball: string; plus: string }> = {
  large: { row: 'justify-between', ball: 'w-[12%] max-w-[46px] text-[19px]', plus: 'text-[21px]' },
  small: { row: 'gap-1.5', ball: 'w-8 text-[15px] max-[359px]:w-7', plus: 'text-[17px]' },
}

function Ball({ number, missed = false, className }: { number: number; missed?: boolean; className: string }) {
  return (
    <span
      className={`flex aspect-square shrink-0 items-center justify-center rounded-full leading-none ${
        missed ? 'border border-outline font-medium text-sub' : `font-bold ${ballColor(number)}`
      } ${className}`}
    >
      {number}
    </span>
  )
}

interface LottoBallsProps {
  numbers: number[]
  /** 당첨번호를 보여줄 때만 넘긴다 */
  bonusNumber?: number
  /** 결과를 보여줄 때만 넘긴다. 맞은 번호만 색을 칠한다. */
  matchedNumbers?: number[]
  size: Size
}

/** 번호 6개. 당첨번호면 보너스 번호도 함께 보여준다. */
export function LottoBalls({ numbers, bonusNumber, matchedNumbers, size }: LottoBallsProps) {
  const style = SIZE_CLASS[size]
  const label = bonusNumber
    ? `당첨번호 ${numbers.join(', ')}, 보너스 ${bonusNumber}`
    : `번호 ${numbers.join(', ')}${matchedNumbers ? matchedLabel(matchedNumbers) : ''}`
  return (
    <span
      role="img"
      aria-label={label}
      className={`flex items-center ${style.row}`}
    >
      {numbers.map((number) => (
        <Ball
          key={number}
          number={number}
          missed={matchedNumbers && !matchedNumbers.includes(number)}
          className={style.ball}
        />
      ))}
      {bonusNumber && (
        <>
          <span className={`font-bold text-sub ${style.plus}`}>+</span>
          <Ball number={bonusNumber} className={style.ball} />
        </>
      )}
    </span>
  )
}

/** 색을 볼 수 없는 사람도 맞은 번호를 알 수 있게 읽어 준다. */
function matchedLabel(matchedNumbers: number[]): string {
  return matchedNumbers.length > 0 ? `. 맞은 번호 ${matchedNumbers.join(', ')}` : '. 맞은 번호 없음'
}
