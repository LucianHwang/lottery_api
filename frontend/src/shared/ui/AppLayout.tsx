import type { ComponentType } from 'react'
import { Link, Outlet, useLocation } from 'react-router'
import { MapPinIcon } from './MapPinIcon.tsx'
import { DrawsTabIcon, MyNumbersTabIcon, QrTabIcon, SettingsTabIcon, type TabIconProps } from './TabIcons.tsx'
import { Toast } from './Toast.tsx'

interface Tab {
  to: string
  /** 이 주소들로 시작하는 화면에서 탭을 선택된 모양으로 보여준다. 여러 탭에 맞으면 앞의 탭을 고른다. */
  sections: string[]
  label: string
  Icon: ComponentType<TabIconProps>
  /** 카메라로 찍는 탭이라 휴대폰처럼 손가락으로 누르는 기기에서만 보여준다. */
  touchOnly?: boolean
}

const TABS: Tab[] = [
  { to: '/map', sections: ['/map', '/stores/'], label: '지도', Icon: MapPinIcon },
  { to: '/draws', sections: ['/draws'], label: '회차', Icon: DrawsTabIcon },
  { to: '/my/numbers/scan', sections: ['/my/numbers/scan'], label: 'QR', Icon: QrTabIcon, touchOnly: true },
  { to: '/my/numbers', sections: ['/my/'], label: '내 번호', Icon: MyNumbersTabIcon },
  { to: '/settings', sections: ['/settings'], label: '설정', Icon: SettingsTabIcon },
]

/** 모든 화면의 바깥 틀. 넓은 화면에서는 휴대폰 폭으로 가운데에 보여준다. */
export function AppLayout() {
  const { pathname } = useLocation()
  const current = TABS.find((tab) => tab.sections.some((section) => pathname.startsWith(section)))
  return (
    <div className="mx-auto flex min-h-dvh max-w-[480px] flex-col bg-white">
      <main className="flex flex-1 flex-col">
        <Outlet />
      </main>
      <Toast />
      <nav
        aria-label="하단 메뉴"
        className="sticky bottom-0 grid auto-cols-fr grid-flow-col border-t border-line bg-white pb-[env(safe-area-inset-bottom)]"
      >
        {TABS.map((tab) => {
          const selected = tab === current
          return (
            <Link
              key={tab.to}
              to={tab.to}
              aria-current={pathname === tab.to ? 'page' : selected ? 'true' : undefined}
              className={`relative h-[58px] flex-col items-center justify-center gap-0.5 text-[13px] ${
                tab.touchOnly ? 'hidden pointer-coarse:flex' : 'flex'
              } ${
                selected ? 'font-bold text-brand' : 'font-medium text-sub'
              }`}
            >
              {/* 메뉴 위쪽의 1px 선을 덮어 그린다. */}
              {selected && <span aria-hidden className="absolute inset-x-4 -top-px h-[3px] bg-brand" />}
              <tab.Icon filled={selected} />
              {tab.label}
            </Link>
          )
        })}
      </nav>
    </div>
  )
}
