import { filledClass } from '../../shared/ui/buttonClass.ts'
import type { StoreDetail } from './api.ts'

interface DirectionsLinkProps {
  store: StoreDetail
  children: string
  className?: string
}

/** 카카오맵 길찾기를 새 창으로 연다. 좌표를 모르는 판매점이면 보여주지 않는다. */
export function DirectionsLink({ store, children, className = '' }: DirectionsLinkProps) {
  if (store.latitude == null || store.longitude == null) return null
  return (
    <a
      href={`https://map.kakao.com/link/to/${encodeURIComponent(store.storeName)},${store.latitude},${store.longitude}`}
      target="_blank"
      rel="noreferrer"
      className={`${filledClass()} ${className}`}
    >
      {children}
    </a>
  )
}
