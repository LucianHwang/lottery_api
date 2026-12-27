import { formatNumber } from '../../shared/lib/format.ts'
import type { LottoResult, ResultDraw } from './api.ts'

/** "5등, 5,000원" 또는 "낙첨" */
export function resultLabel({ rank, prizeAmount }: { rank?: number; prizeAmount: number }): string {
  return rank ? `${rank}등, ${formatNumber(prizeAmount)}원` : '낙첨'
}

export function summaryLabel({ checkedCount, wonCount }: Pick<ResultDraw, 'checkedCount' | 'wonCount'>): string {
  return wonCount > 0 ? `번호 ${checkedCount}개 중 ${wonCount}개가 당첨됐어요` : '당첨된 번호가 없어요'
}

/** 보너스 번호는 2등을 정할 때만 쓰이므로 2등일 때만 적는다. */
export function matchLabel({ rank, matchedCount }: LottoResult): string {
  if (matchedCount === 0) return '맞은 번호 없음'
  return rank === 2 ? `${matchedCount}개와 보너스 번호 맞음` : `${matchedCount}개 맞음`
}
