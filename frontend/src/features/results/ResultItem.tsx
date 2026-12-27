import type { ReactNode } from 'react'
import { formatNumber } from '../../shared/lib/format.ts'
import { LottoBalls } from '../../shared/ui/LottoBalls.tsx'
import { afterTax } from '../draws/afterTax.ts'
import type { LottoResult } from './api.ts'
import { matchLabel } from './resultLabel.ts'

/** 번호 하나의 한 회차 결과. 맞은 번호만 색을 칠한다. `children`은 왼쪽 위의 번호 이름이나 회차다. */
export function ResultItem({ result, children }: { result: LottoResult; children: ReactNode }) {
  const { rank, prizeAmount } = result
  const net = afterTax(prizeAmount)
  return (
    <li className="flex flex-col gap-2.5 border-b border-line px-5 py-4">
      <div className="flex justify-between gap-3">
        <div className="min-w-0">{children}</div>
        <span className={`shrink-0 text-[17px] ${rank ? 'font-bold text-brand' : 'text-sub'}`}>
          {rank ? `${rank}등` : '낙첨'}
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
    </li>
  )
}
