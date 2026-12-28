import type { ReactNode } from 'react'
import { Link } from 'react-router'
import { formatNumber } from '../../shared/lib/format.ts'
import { ChevronIcon } from '../../shared/ui/ChevronIcon.tsx'
import { LottoBalls } from '../../shared/ui/LottoBalls.tsx'
import { afterTax } from '../draws/afterTax.ts'
import type { LottoResult } from './api.ts'
import { matchLabel } from './resultLabel.ts'

const ROW = 'flex flex-col gap-2.5 px-5 py-4'

type Props = {
  result: LottoResult
  /** 누르면 열 화면. 없으면 누를 수 없다. */
  to?: string
  /** 왼쪽 위의 번호 이름이나 회차 */
  children: ReactNode
}

/** 번호 하나의 한 회차 결과. 맞은 번호만 색을 칠한다. */
export function ResultItem({ result, to, children }: Props) {
  const { rank, prizeAmount } = result
  const net = afterTax(prizeAmount)
  const content = (
    <>
      <div className="flex justify-between gap-3">
        <div className="min-w-0">{children}</div>
        <span
          className={`flex shrink-0 items-center gap-1 self-start text-[17px] ${rank ? 'font-bold text-brand' : 'text-sub'}`}
        >
          {rank ? `${rank}등` : '낙첨'}
          {to && <ChevronIcon size={16} className="-rotate-90" />}
        </span>
      </div>
      <LottoBalls numbers={result.numbers} matchedNumbers={result.matchedNumbers} size="small" />
      <div className="flex items-baseline justify-between gap-3">
        <span className="text-[15px] text-sub">{matchLabel(result)}</span>
        {rank && (
          <span className="text-right">
            <span className="block font-semibold">{formatNumber(prizeAmount)}원</span>
            {net < prizeAmount && <span className="block text-sm text-sub">세금 떼면 약 {formatNumber(net)}원</span>}
          </span>
        )}
      </div>
    </>
  )
  return (
    <li className="border-b border-line">
      {to ? (
        <Link to={to} className={`${ROW} -outline-offset-3`}>
          {content}
        </Link>
      ) : (
        <div className={ROW}>{content}</div>
      )}
    </li>
  )
}
