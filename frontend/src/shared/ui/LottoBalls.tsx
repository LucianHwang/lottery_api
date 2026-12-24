type Size = 'large' | 'small'

const SIZE_CLASS: Record<Size, { row: string; ball: string; plus: string }> = {
  large: { row: 'justify-between', ball: 'w-[12%] max-w-[46px] text-[19px]', plus: 'text-[21px]' },
  small: { row: 'gap-1.5', ball: 'w-8 text-[15px] max-[359px]:w-7', plus: 'text-[17px]' },
}

function ballColor(number: number): string {
  if (number <= 10) return 'bg-ball-1 text-ink'
  if (number <= 20) return 'bg-ball-11 text-white'
  if (number <= 30) return 'bg-ball-21 text-white'
  if (number <= 40) return 'bg-ball-31 text-white'
  return 'bg-ball-41 text-white'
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
  bonusNumber: number
  size: Size
}

/** 당첨번호 6개와 보너스 번호 */
export function LottoBalls({ numbers, bonusNumber, size }: LottoBallsProps) {
  const style = SIZE_CLASS[size]
  return (
    <span
      role="img"
      aria-label={`당첨번호 ${numbers.join(', ')}, 보너스 ${bonusNumber}`}
      className={`flex items-center ${style.row}`}
    >
      {numbers.map((number) => (
        <Ball key={number} number={number} className={style.ball} />
      ))}
      <span className={`font-bold text-sub ${style.plus}`}>+</span>
      <Ball number={bonusNumber} className={style.ball} />
    </span>
  )
}
