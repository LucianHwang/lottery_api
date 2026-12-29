import type { components } from '../api/schema'

const SELECTION_LABEL = { AUTO: '자동', MANUAL: '수동', SEMI_AUTO: '반자동', UNKNOWN: '' }

/** "자동", 여러 건이면 "수동 5건". 구매 방식을 모르는 한 건은 적을 것이 없다. */
export function winLabels(wins: components['schemas']['WinningStoreWin'][]): string[] {
  const total = wins.reduce((sum, win) => sum + win.count, 0)
  return wins
    .map((win) => `${SELECTION_LABEL[win.selectionType]} ${total > 1 ? `${win.count}건` : ''}`.trim())
    .filter(Boolean)
}
