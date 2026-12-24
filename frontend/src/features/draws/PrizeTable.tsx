import { formatNumber } from '../../shared/lib/format.ts'
import { afterTax } from './afterTax.ts'
import type { Draw } from './api.ts'

const RANKS = [1, 2, 3] as const

export function PrizeTable({ draw }: { draw: Draw }) {
  return (
    <table className="w-full tabular-nums">
      <thead>
        <tr className="border-b border-line text-sm text-sub *:pb-1.5 *:font-medium">
          <th scope="col" className="w-[16%] text-left">
            등수
          </th>
          <th scope="col" className="w-[30%] text-right">
            당첨자
          </th>
          <th scope="col" className="text-right">
            한 명당 당첨금
          </th>
        </tr>
      </thead>
      <tbody>
        {RANKS.map((rank) => {
          const prize = draw.prizes[`rank${rank}`]
          const net = afterTax(prize)
          const weight = rank === 1 ? 'font-bold' : 'font-medium'
          return (
            <tr key={rank} className="border-b border-line align-top last:border-b-0 *:py-[7px]">
              <th scope="row" className={`text-left ${weight}`}>
                {rank}등
              </th>
              <td className="text-right">{formatNumber(draw.winnerCounts[`rank${rank}`])}명</td>
              <td className={`text-right ${weight}`}>
                {formatNumber(prize)}원
                {net < prize && (
                  <span className="block text-sm font-normal text-sub">세금 떼면 약 {formatNumber(net)}원</span>
                )}
              </td>
            </tr>
          )
        })}
      </tbody>
    </table>
  )
}
