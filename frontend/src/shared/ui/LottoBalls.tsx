import { ballColor } from './ballColor.ts'

type Size = 'large' | 'small'

const SIZE_CLASS: Record<Size, { row: string; ball: string; plus: string }> = {
  large: { row: 'justify-between', ball: 'w-[12%] max-w-[46px] text-[19px]', plus: 'text-[21px]' },
  small: { row: 'gap-1.5', ball: 'w-8 text-[15px] max-[359px]:w-7', plus: 'text-[17px]' },
}

function Ball({ number, className }: { number: number; className: string }) {
  return (
    <span
      className={`flex aspect-square shrink-0 items-center justify-center rounded-full leading-none font-bold ${ballColor(number)} ${className}`}
    >
      {number}
    </span>
  )
}

interface LottoBallsProps {
  numbers: number[]
  /** 당첨번호를 보여줄 때만 넘긴다 */
  bonusNumber?: number
  size: Size
}

/** 번호 6개. 당첨번호면 보너스 번호도 함께 보여준다. */
export function LottoBalls({ numbers, bonusNumber, size }: LottoBallsProps) {
  const style = SIZE_CLASS[size]
  return (
    <span
      role="img"
      aria-label={bonusNumber ? `당첨번호 ${numbers.join(', ')}, 보너스 ${bonusNumber}` : `번호 ${numbers.join(', ')}`}
      className={`flex items-center ${style.row}`}
    >
      {numbers.map((number) => (
        <Ball key={number} number={number} className={style.ball} />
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
