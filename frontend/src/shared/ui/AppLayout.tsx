import type { ReactNode } from 'react'
import { Link, Outlet, useLocation } from 'react-router'
import { Toast } from './Toast.tsx'

const iconProps = {
  'aria-hidden': true,
  width: 24,
  height: 24,
  viewBox: '0 0 24 24',
  fill: 'none',
  stroke: 'currentColor',
  strokeWidth: 2,
  strokeLinecap: 'round',
  strokeLinejoin: 'round',
} as const

// sections는 이 주소들로 시작하는 화면에서 탭을 선택된 모양으로 보여준다는 뜻이다.
const TABS: { to: string; sections: string[]; label: string; icon: ReactNode }[] = [
  {
    to: '/map',
    sections: ['/map', '/stores/'],
    label: '지도',
    icon: (
      <svg {...iconProps}>
        <path d="M12 21.5 C7.5 16.5 5 13 5 9.8 A7 7 0 0 1 19 9.8 C19 13 16.5 16.5 12 21.5 Z" />
        <circle cx="12" cy="9.8" r="2.5" />
      </svg>
    ),
  },
  {
    to: '/draws',
    sections: ['/draws'],
    label: '회차',
    icon: (
      <svg {...iconProps}>
        <circle cx="8" cy="8" r="4.5" />
        <circle cx="16.5" cy="13" r="4.5" />
        <circle cx="7.5" cy="18.5" r="3" />
      </svg>
    ),
  },
  {
    to: '/my/numbers',
    sections: ['/my/'],
    label: '내 번호',
    icon: (
      <svg {...iconProps}>
        <path d="M6 3 H18 V21 L15 19 L12 21 L9 19 L6 21 Z" />
        <path d="M9.5 8 H14.5 M9.5 12 H14.5" />
      </svg>
    ),
  },
  {
    to: '/settings',
    sections: ['/settings'],
    label: '설정',
    icon: (
      <svg {...iconProps}>
        <circle cx="12" cy="8" r="4" />
        <path d="M4.5 20.5 C5.5 16.5 8.5 15 12 15 C15.5 15 18.5 16.5 19.5 20.5" />
      </svg>
    ),
  },
]

/** 모든 화면의 바깥 틀. 넓은 화면에서는 휴대폰 폭으로 가운데에 보여준다. */
export function AppLayout() {
  const { pathname } = useLocation()
  return (
    <div className="mx-auto flex min-h-dvh max-w-[480px] flex-col bg-white">
      <main className="flex flex-1 flex-col">
        <Outlet />
      </main>
      <Toast />
      <nav
        aria-label="하단 메뉴"
        className="sticky bottom-0 grid grid-cols-4 border-t border-line bg-white pb-[env(safe-area-inset-bottom)]"
      >
        {TABS.map((tab) => {
          const selected = tab.sections.some((section) => pathname.startsWith(section))
          return (
            <Link
              key={tab.to}
              to={tab.to}
              aria-current={pathname === tab.to ? 'page' : selected ? 'true' : undefined}
              className={`flex h-[58px] flex-col items-center justify-center gap-0.5 text-[13px] ${
                selected ? 'font-bold text-brand' : 'font-medium text-sub'
              }`}
            >
              {tab.icon}
              {tab.label}
            </Link>
          )
        })}
      </nav>
    </div>
  )
}
