import { useEffect, useRef } from 'react'
import { Link } from 'react-router'
import { useKakaoMaps } from './api.ts'
import type { Point } from './kakaoMaps.ts'
import { markerImage } from './markerImage.ts'
import type { MarkerKind } from './storeLabels.ts'

/** 판매점 위치만 보여주는 작은 지도. 움직이지 않고, 누르면 지도 화면으로 간다. */
export function StoreMiniMap({ storeId, lat, lng, kind }: Point & { storeId: number; kind: MarkerKind }) {
  const { isSuccess } = useKakaoMaps()
  const containerRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    if (!isSuccess) return
    const container = containerRef.current!
    const position = new kakao.maps.LatLng(lat, lng)
    const map = new kakao.maps.Map(container, {
      center: position,
      level: 4,
      draggable: false,
      scrollwheel: false,
      disableDoubleClick: true,
      keyboardShortcuts: false,
    })
    new kakao.maps.Marker({ map, position, image: markerImage(kind, true) })
    // 화면 폭이 바뀌어도 판매점이 가운데에 있게 한다.
    const observer = new ResizeObserver(() => {
      map.relayout()
      map.setCenter(position)
    })
    observer.observe(container)
    return () => {
      observer.disconnect()
      container.replaceChildren()
    }
  }, [isSuccess, lat, lng, kind])

  return (
    <div className="relative isolate h-44 overflow-hidden bg-band">
      <div ref={containerRef} aria-hidden inert className="absolute inset-0" />
      <Link to={`/map?storeId=${storeId}`} className="absolute inset-0 z-10 flex items-end justify-end p-2.5 -outline-offset-3">
        <span className="flex h-11 items-center rounded-xl border border-outline bg-white px-4 font-semibold">지도에서 보기</span>
      </Link>
    </div>
  )
}
