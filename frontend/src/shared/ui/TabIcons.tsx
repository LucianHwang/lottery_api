import type { ReactNode } from 'react'

export interface TabIconProps {
  /** 선택된 탭이면 속을 채운 그림을 보여준다. */
  filled: boolean
}

function TabIcon({ children }: { children: ReactNode }) {
  return (
    <svg
      aria-hidden
      width="24"
      height="24"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      {children}
    </svg>
  )
}

export function DrawsTabIcon({ filled }: TabIconProps) {
  return (
    <TabIcon>
      {filled ? (
        // 선까지 칠하면 공끼리 붙어 보여서, 선 없이 조금 크게 그린다.
        <g fill="currentColor" stroke="none">
          <circle cx="7.6" cy="7.6" r="5" />
          <circle cx="17" cy="13.2" r="5" />
          <circle cx="7.5" cy="18.5" r="3.8" />
        </g>
      ) : (
        <>
          <circle cx="8" cy="8" r="4.5" />
          <circle cx="16.5" cy="13" r="4.5" />
          <circle cx="7.5" cy="18.5" r="3" />
        </>
      )}
    </TabIcon>
  )
}

export function QrTabIcon({ filled }: TabIconProps) {
  return (
    <TabIcon>
      <g fill={filled ? 'currentColor' : 'none'}>
        <rect x="4" y="4" width="6" height="6" rx="1" />
        <rect x="14" y="4" width="6" height="6" rx="1" />
        <rect x="4" y="14" width="6" height="6" rx="1" />
      </g>
      <path d="M14 14 V16 M14 20 H16 M18 14 H20 V16 M20 20 V20.01" />
    </TabIcon>
  )
}

export function MyNumbersTabIcon({ filled }: TabIconProps) {
  return (
    <TabIcon>
      <path d="M6 3 H18 V21 L15 19 L12 21 L9 19 L6 21 Z" fill={filled ? 'currentColor' : 'none'} />
      <path d="M9.5 8 H14.5 M9.5 12 H14.5" className={filled ? 'stroke-white' : undefined} />
    </TabIcon>
  )
}

export function SettingsTabIcon({ filled }: TabIconProps) {
  return (
    <TabIcon>
      <g fill={filled ? 'currentColor' : 'none'}>
        <circle cx="12" cy="8" r="4" />
        <path d={`M4.5 20.5 C5.5 16.5 8.5 15 12 15 C15.5 15 18.5 16.5 19.5 20.5${filled ? ' Z' : ''}`} />
      </g>
    </TabIcon>
  )
}
