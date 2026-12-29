import { useId, type KeyboardEvent } from 'react'
import { useHistoryState } from '../../shared/lib/useHistoryState.ts'
import type { Draw } from './api.ts'
import { PrizeTable } from './PrizeTable.tsx'
import { WinningStores } from './WinningStores.tsx'

const TABS = [
  { key: 'prizes', label: '당첨 금액' },
  { key: 'stores', label: '당첨점' },
] as const

type TabKey = (typeof TABS)[number]['key']

/** 회차 상세. 저장된 당첨점이 있으면 두 탭으로 나누고, 없으면 당첨 금액만 보여준다. */
export function DrawDetails({ draw }: { draw: Draw }) {
  const [tab, setTab] = useHistoryState<TabKey>(`tab-${draw.drawNo}`, 'prizes')
  const id = useId()

  if (!draw.hasWinningStores) {
    return (
      <div className="px-5 pb-3.5">
        <PrizeTable draw={draw} />
      </div>
    )
  }

  /** 탭 묶음에는 Tab 키로 한 번만 들어오고, 그 안에서는 좌우 화살표로 옮긴다. 탭이 두 개라 어느 쪽이든 반대 탭이다. */
  function handleKeyDown(event: KeyboardEvent) {
    if (event.key !== 'ArrowLeft' && event.key !== 'ArrowRight') return
    event.preventDefault()
    const next: TabKey = tab === 'prizes' ? 'stores' : 'prizes'
    setTab(next)
    document.getElementById(`${id}-${next}-tab`)?.focus()
  }

  // 안 보이는 탭도 없애지 않고 숨기기만 해서, 고른 등수와 지역이 탭을 오가도 남아 있다.
  return (
    <>
      <div role="tablist" aria-label={`${draw.drawNo}회 정보`} className="grid grid-cols-2 border-b border-line px-5">
        {TABS.map(({ key, label }) => (
          <button
            key={key}
            type="button"
            role="tab"
            id={`${id}-${key}-tab`}
            aria-selected={tab === key}
            aria-controls={`${id}-${key}`}
            tabIndex={tab === key ? 0 : -1}
            onKeyDown={handleKeyDown}
            onClick={() => setTab(key)}
            className={`-mb-px h-12 border-b-3 text-[17px] -outline-offset-3 ${
              tab === key ? 'border-brand font-bold text-brand' : 'border-transparent font-medium text-sub'
            }`}
          >
            {label}
          </button>
        ))}
      </div>
      <div
        role="tabpanel"
        id={`${id}-prizes`}
        aria-labelledby={`${id}-prizes-tab`}
        hidden={tab !== 'prizes'}
        className="px-5 pt-3 pb-3.5"
      >
        <PrizeTable draw={draw} />
      </div>
      <div
        role="tabpanel"
        id={`${id}-stores`}
        aria-labelledby={`${id}-stores-tab`}
        hidden={tab !== 'stores'}
        className="px-5 pt-3.5 pb-5"
      >
        <WinningStores draw={draw} enabled={tab === 'stores'} />
      </div>
    </>
  )
}
