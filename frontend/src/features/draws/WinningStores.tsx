import { useRef } from 'react'
import { Link } from 'react-router'
import { useHistoryState } from '../../shared/lib/useHistoryState.ts'
import { winLabels } from '../../shared/lib/winLabels.ts'
import { MapPinIcon } from '../../shared/ui/MapPinIcon.tsx'
import { OutlineButton } from '../../shared/ui/OutlineButton.tsx'
import { SmallSelect } from '../../shared/ui/SmallSelect.tsx'
import { useWinningStores, type Draw, type WinningStore } from './api.ts'

const RANKS = [1, 2] as const
const PREVIEW_COUNT = 5
const ONLINE = '인터넷'

interface StoresView {
  rank: (typeof RANKS)[number]
  region: string
  showAll: boolean
}

const FIRST_VIEW: StoresView = { rank: 1, region: '', showAll: false }

interface WinningStoresProps {
  draw: Draw
  /** 당첨점 탭을 열었을 때만 목록을 가져온다. */
  enabled: boolean
}

export function WinningStores({ draw, enabled }: WinningStoresProps) {
  const { data: stores, isError, refetch } = useWinningStores(draw.drawNo, enabled)
  // 지도에 갔다가 뒤로 와도 보던 목록이 그대로 나온다.
  const [view, setView] = useHistoryState(`stores-${draw.drawNo}`, FIRST_VIEW)
  const { rank, region, showAll } = view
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
    setView({ ...view, showAll: !showAll })
  }

  return (
    <>
      <div ref={topRef} className="flex scroll-mt-3 items-center gap-2">
        {RANKS.map((value) => (
          <button
            key={value}
            type="button"
            aria-pressed={rank === value}
            onClick={() => setView({ rank: value, region, showAll: false })}
            className={`h-11 shrink-0 rounded-[10px] border px-3.5 max-[359px]:px-2 ${
              rank === value ? 'border-brand bg-brand-tint font-bold text-brand' : 'border-outline font-medium'
            }`}
          >
            {value}등 {region ? countWins(stores, value, region) : draw.winnerCounts[`rank${value}`]}건
          </button>
        ))}
        <SmallSelect
          aria-label="지역"
          className="ml-auto"
          value={region}
          onChange={(event) => setView({ rank, region: event.target.value, showAll: false })}
        >
          <option value="">전체 지역</option>
          {regionsOf(stores).map((name) => (
            <option key={name} value={name}>
              {name}
            </option>
          ))}
        </SmallSelect>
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
    <li className="flex items-center gap-2 border-b border-line py-[11px]">
      <div className="min-w-0 flex-1 wrap-anywhere">
        <p className="font-semibold">{store.online ? '동행복권 인터넷 판매' : store.storeName}</p>
        <p className="text-sm text-sub">{store.online ? '온라인 구매' : store.address}</p>
      </div>
      <div className="shrink-0 text-right text-[15px]">
        {winLabels(store.wins).map((label) => (
          <p key={label}>{label}</p>
        ))}
      </div>
      {/* 인터넷 판매는 실제 점포가 아니라서 지도에 없다. 구매 방식의 줄이 맞도록 자리만 비워 둔다. */}
      {store.online ? (
        <div className="-mr-2.5 w-11 shrink-0" />
      ) : (
        <Link
          to={`/map?storeId=${store.storeId}`}
          aria-label={`${store.storeName} 지도에서 보기`}
          className="-mr-2.5 flex size-11 shrink-0 items-center justify-center text-brand"
        >
          <MapPinIcon />
        </Link>
      )}
    </li>
  )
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
