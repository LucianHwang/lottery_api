/** 번호 공의 배경과 글자 색 */
export function ballColor(number: number): string {
  if (number <= 10) return 'bg-ball-1 text-ink'
  if (number <= 20) return 'bg-ball-11 text-white'
  if (number <= 30) return 'bg-ball-21 text-white'
  if (number <= 40) return 'bg-ball-31 text-white'
  return 'bg-ball-41 text-white'
}
