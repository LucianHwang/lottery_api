import { formatMonthDay } from '../../shared/lib/format.ts'

/** "1257회, 1월 2일 추첨" */
export function drawLabel(drawNo: number, drawDate: string): string {
  return `${drawNo}회, ${formatMonthDay(drawDate)} 추첨`
}
