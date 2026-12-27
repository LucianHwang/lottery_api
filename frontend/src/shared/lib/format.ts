/** 1465062394 → "1,465,062,394" */
export function formatNumber(value: number): string {
  return value.toLocaleString('ko-KR')
}

/** "2026-12-12" → "2026년 12월 12일". Date로 바꾸면 시간대 때문에 날짜가 밀릴 수 있어 문자열로 처리한다. */
export function formatDate(isoDate: string): string {
  const [year, month, day] = isoDate.split('-').map(Number)
  return `${year}년 ${month}월 ${day}일`
}

/** "2027-01-02" → "1월 2일" */
export function formatMonthDay(isoDate: string): string {
  const [, month, day] = isoDate.split('-').map(Number)
  return `${month}월 ${day}일`
}

/** 저장 시각을 한국 날짜로 바꾼다. "2026-12-27T15:12:46Z" → "2026년 12월 28일" */
export function formatTimestampDate(timestamp: string): string {
  return new Date(timestamp).toLocaleDateString('ko-KR', { dateStyle: 'long', timeZone: 'Asia/Seoul' })
}
