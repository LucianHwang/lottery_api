import { formatMonthDay } from '../../shared/lib/format.ts'
import type { UpcomingDraw } from './api.ts'

/** "1257회, 1월 2일 추첨" */
export function drawLabel(drawNo: number, drawDate: string): string {
  return `${drawNo}회, ${formatMonthDay(drawDate)} 추첨`
}

/** "1257회(1월 2일)" */
export function shortDrawLabel({ drawNo, drawDate }: UpcomingDraw): string {
  return `${drawNo}회(${formatMonthDay(drawDate)})`
}
