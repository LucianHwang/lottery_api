import { useRef, useState } from 'react'
import { ChevronIcon } from '../../shared/ui/ChevronIcon.tsx'
import { OutlineButton } from '../../shared/ui/OutlineButton.tsx'
import { useWinningStores, type Draw, type WinningStore } from './api.ts'

const RANKS = [1, 2] as const
const PREVIEW_COUNT = 5
const ONLINE = '인터넷'
const SELECTION_LABEL = { AUTO: '자동', MANUAL: '수동', SEMI_AUTO: '반자동', UNKNOWN: '' }

interface WinningStoresProps {
  draw: Draw
  /** 당첨점 탭을 열었을 때만 목록을 가져온다. */
  enabled: boolean
}

export function WinningStores({ draw, enabled }: WinningStoresProps) {
  const { data: stores, isError, refetch } = useWinningStores(draw.drawNo, enabled)
  const [rank, setRank] = useState<(typeof RANKS)[number]>(1)
  const [region, setRegion] = useState('')
  const [showAll, setShowAll] = useState(false)
  const topRef = useRef<HTMLDivElement>(null)

  if (isError && !stores) {
    return (
      <div className="flex flex-col items-center gap-3 py-4">
        <p role="alert" className="text-sub">
          당첨점을 불러오지 못했어요.
        </p>
        <OutlineButton onClick={() => refetch()}>다시 시도</OutlineButton>
      </div>
    )
  }
  if (!stores) return <StoresSkeleton />

  const filtered = stores.filter((store) => store.rank === rank && (!region || regionOf(store) === region))
  const visible = showAll ? filtered : filtered.slice(0, PREVIEW_COUNT)

  function toggleShowAll() {
    // 긴 목록을 접으면 보던 위치가 사라지므로 목록 처음으로 먼저 옮긴다.
    if (showAll) topRef.current?.scrollIntoView()
    setShowAll(!showAll)
  }

  return (
    <>
      <div ref={topRef} className="flex scroll-mt-3 items-center gap-2">
        {RANKS.map((value) => (
          <button
            key={value}
            type="button"
            aria-pressed={rank === value}
            onClick={() => {
              setRank(value)
              setShowAll(false)
            }}
            className={`h-11 shrink-0 rounded-[10px] border px-3.5 max-[359px]:px-2 ${
              rank === value ? 'border-brand bg-brand-tint font-bold text-brand' : 'border-outline font-medium'
            }`}
          >
            {value}등 {region ? countWins(stores, value, region) : draw.winnerCounts[`rank${value}`]}건
          </button>
        ))}
        <span className="relative ml-auto min-w-0">
          <select
            aria-label="지역"
            value={region}
            onChange={(event) => {
              setRegion(event.target.value)
              setShowAll(false)
            }}
            className="h-11 w-full cursor-pointer appearance-none rounded-[10px] border border-outline bg-white pr-8 pl-3 max-[359px]:pr-6 max-[359px]:pl-2"
          >
            <option value="">전체 지역</option>
            {regionsOf(stores).map((name) => (
              <option key={name} value={name}>
                {name}
              </option>
            ))}
          </select>
          <ChevronIcon size={16} className="pointer-events-none absolute top-3.5 right-2.5 max-[359px]:right-1.5" />
        </span>
      </div>

      {visible.length > 0 ? (
        <ul className="mt-1">
          {visible.map((store) => (
            <StoreItem key={store.storeId} store={store} />
          ))}
        </ul>
      ) : (
        <p className="pt-6 pb-2 text-center text-sub">
          {region ? `${region}에는 ${rank}등 당첨점이 없어요.` : `${rank}등 당첨점이 없어요.`}
        </p>
      )}

      {filtered.length > PREVIEW_COUNT && (
        <OutlineButton aria-expanded={showAll} onClick={toggleShowAll} className="mt-3.5 w-full">
          {showAll ? '접기' : `${region ? `${region} ` : ''}${rank}등 당첨점 ${filtered.length}곳 모두 보기`}
        </OutlineButton>
      )}
    </>
  )
}

function StoreItem({ store }: { store: WinningStore }) {
  return (
    <li className="flex items-start justify-between gap-3.5 border-b border-line py-[11px]">
      <div className="min-w-0 wrap-anywhere">
        <p className="font-semibold">{store.online ? '동행복권 인터넷 판매' : store.storeName}</p>
        <p className="text-sm text-sub">{store.online ? '온라인 구매' : store.address}</p>
      </div>
      <div className="shrink-0 text-right text-[15px]">
        {winLabels(store).map((label) => (
          <p key={label}>{label}</p>
        ))}
      </div>
    </li>
  )
}

/** "자동", 여러 건이면 "수동 5건". 구매 방식을 모르는 한 건은 적을 것이 없다. */
function winLabels({ wins }: WinningStore): string[] {
  const total = wins.reduce((sum, win) => sum + win.count, 0)
  return wins
    .map((win) => `${SELECTION_LABEL[win.selectionType]} ${total > 1 ? `${win.count}건` : ''}`.trim())
    .filter(Boolean)
}

/** 고른 지역의 당첨 건수. 한 판매점에서 여러 건이 나올 수 있어 점포 수와 다르다. */
function countWins(stores: WinningStore[], rank: number, region: string): number {
  return stores
    .filter((store) => store.rank === rank && regionOf(store) === region)
    .flatMap((store) => store.wins)
    .reduce((sum, win) => sum + win.count, 0)
}

function regionOf(store: WinningStore): string {
  return store.online ? ONLINE : store.region
}

/** 목록에 있는 지역만 고를 수 있게 한다. 2등이 더 많은 지역에 있어 2등의 순서를 따르고, 인터넷은 맨 뒤에 둔다. */
function regionsOf(stores: WinningStore[]): string[] {
  const names = new Set([...stores].sort((a, b) => b.rank - a.rank).map(regionOf))
  const hasOnline = names.delete(ONLINE)
  return hasOnline ? [...names, ONLINE] : [...names]
}

function StoresSkeleton() {
  return (
    <div role="status" aria-label="당첨점을 불러오는 중" className="flex flex-col gap-3 motion-safe:animate-pulse">
      <div className="h-11 rounded-[10px] bg-band" />
      {Array.from({ length: PREVIEW_COUNT }, (_, index) => (
        <div key={index} className="h-[54px] rounded-lg bg-band" />
      ))}
    </div>
  )
}
