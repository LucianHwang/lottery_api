import type { Store } from './api.ts'

export const RADII = [1000, 3000, 5000, 10_000] as const

export const WIN_FILTERS = {
  all: { label: '모든 판매점', test: () => true },
  won: { label: '1·2등 나온 곳', test: (store: Store) => store.firstWinCount + store.secondWinCount > 0 },
  first: { label: '1등 나온 곳', test: (store: Store) => store.firstWinCount > 0 },
  first2: { label: '1등 2건 이상', test: (store: Store) => store.firstWinCount >= 2 },
} as const

export type WinFilter = keyof typeof WIN_FILTERS

/** 지도 표시의 종류. 이번 회차에 1등이나 2등이 나온 곳만 다르게 보여준다. */
export type MarkerKind = 'current' | 'default'

export function markerKind(lastWinDrawNo: number | undefined, latestDrawNo: number | undefined): MarkerKind {
  return latestDrawNo !== undefined && lastWinDrawNo === latestDrawNo ? 'current' : 'default'
}

/** 120 → "120m", 1240 → "1.2km" */
export function formatDistance(meters: number): string {
  return meters < 1000 ? `${meters}m` : `${(meters / 1000).toFixed(1)}km`
}
