import { useEffect, useRef, useState } from 'react'
import type { Store } from './api.ts'
import type { MapScreen, Point } from './kakaoMaps.ts'
import { markerImage } from './markerImage.ts'
import { markerKind, type MarkerKind } from './storeLabels.ts'

const SEOUL: Point = { lat: 37.5665, lng: 126.978 }

/** 지도가 보여줄 곳. 모두 들어와야 하는 점들이거나, 전에 보던 화면이다. */
export type MapArea = { points: Point[] } | { screen: MapScreen }

interface StoreMapProps {
  stores: Store[]
  latestDrawNo: number | undefined
  selected: (Point & { storeId: number; kind: MarkerKind }) | undefined
  myPosition: Point | undefined
  /** 바뀌면 지도를 옮긴다. */
  area: MapArea | undefined
  onSelect: (storeId: number) => void
  /** 지금 보이는 화면에서 찾기 */
  onSearchHere: (screen: MapScreen) => void
}

/**
 * 카카오맵. 지도는 React가 아니라 카카오 코드가 그리므로, 값이 바뀔 때마다 effect에서 지도에 알려준다.
 * 카카오맵 코드를 다 불러온 다음에 그려야 한다.
 */
export function StoreMap({ stores, latestDrawNo, selected, myPosition, area, onSelect, onSearchHere }: StoreMapProps) {
  const containerRef = useRef<HTMLDivElement>(null)
  const [map, setMap] = useState<kakao.maps.Map | null>(null)
  // 사용자가 지도를 끌었을 때의 area. 지금 area와 같으면, 끌어서 옮긴 뒤로 다시 찾지 않은 것이다.
  const [dragged, setDragged] = useState<{ area: MapArea | undefined } | null>(null)
  const moved = dragged !== null && dragged.area === area
  const markersById = useRef(new Map<number, kakao.maps.Marker>())
  const clustererRef = useRef<kakao.maps.MarkerClusterer | null>(null)

  // 지도에는 처음 한 번만 등록하고, 부를 때는 항상 최신 값을 쓴다.
  const latest = useRef({ onSelect, area })
  useEffect(() => {
    latest.current = { onSelect, area }
  })

  useEffect(() => {
    const container = containerRef.current!
    const created = new kakao.maps.Map(container, { center: toLatLng(SEOUL), level: 8 })
    kakao.maps.event.addListener(created, 'dragend', () => setDragged({ area: latest.current.area }))
    // 화면 크기가 바뀌면 지도에 알려야 빈 곳이 생기지 않는다.
    const observer = new ResizeObserver(() => {
      const center = created.getCenter()
      created.relayout()
      created.setCenter(center)
    })
    observer.observe(container)
    setMap(created)
    return () => {
      observer.disconnect()
      container.replaceChildren()
    }
  }, [])

  useEffect(() => {
    if (!map) return
    const images = new Map<MarkerKind, kakao.maps.MarkerImage>()
    const markers = stores.map((store) => {
      const kind = markerKind(store.lastWinDrawNo, latestDrawNo)
      const image = images.get(kind) ?? markerImage(kind)
      images.set(kind, image)
      const marker = new kakao.maps.Marker({
        position: toLatLng({ lat: store.latitude, lng: store.longitude }),
        image,
        title: store.storeName,
        zIndex: kind === 'current' ? 1 : 0,
      })
      kakao.maps.event.addListener(marker, 'click', () => latest.current.onSelect(store.storeId))
      return marker
    })
    markersById.current = new Map(stores.map((store, index) => [store.storeId, markers[index]]))
    const style = getComputedStyle(document.documentElement)
    // 넓게 볼 때는 가까운 판매점을 묶어 개수만 보여준다.
    const clusterer = new kakao.maps.MarkerClusterer({
      map,
      markers,
      averageCenter: true,
      minLevel: 7,
      styles: [
        {
          minWidth: '44px',
          height: '44px',
          padding: '0 8px',
          boxSizing: 'border-box',
          borderRadius: '12px',
          border: `2px solid ${style.getPropertyValue('--color-white')}`,
          background: style.getPropertyValue('--color-brand'),
          color: style.getPropertyValue('--color-white'),
          font: `700 16px/40px ${style.getPropertyValue('--font-sans')}`,
          textAlign: 'center',
        },
      ],
    })
    clustererRef.current = clusterer
    return () => {
      clustererRef.current = null
      clusterer.clear()
      clusterer.setMap(null)
    }
  }, [map, stores, latestDrawNo])

  useEffect(() => {
    if (!map || !area) return
    if ('screen' in area) {
      map.setLevel(area.screen.level)
      map.setCenter(toLatLng(area.screen))
      return
    }
    if (area.points.length === 0) return
    const bounds = new kakao.maps.LatLngBounds()
    for (const point of area.points) bounds.extend(toLatLng(point))
    map.setBounds(bounds, 16, 16, 16, 16)
    // 한 곳만 있으면 너무 가까이 보여준다.
    if (map.getLevel() < 3) map.setLevel(3)
  }, [map, area])

  const { storeId, lat, lng, kind } = selected ?? {}
  useEffect(() => {
    if (!map || lat === undefined || lng === undefined || !kind) return
    const position = toLatLng({ lat, lng })
    // 묶음 안에 있어도 보이도록 고른 판매점은 따로 크게 그린다.
    const marker = new kakao.maps.Marker({ map, position, image: markerImage(kind, true), zIndex: 10 })
    map.panTo(position)
    return () => marker.setMap(null)
  }, [map, lat, lng, kind])

  // 고른 판매점은 위에서 따로 그렸으므로 원래 표시와 묶음의 개수에서 뺀다. 표시를 새로 만들면 다시 빼야 해서 stores도 지켜본다.
  useEffect(() => {
    const clusterer = clustererRef.current
    const marker = storeId === undefined ? undefined : markersById.current.get(storeId)
    if (!clusterer || !marker) return
    clusterer.removeMarker(marker)
    return () => {
      // 표시를 새로 만드는 중이면 이 묶음은 이미 버린 것이다.
      if (clustererRef.current === clusterer) clusterer.addMarker(marker)
    }
  }, [map, stores, latestDrawNo, storeId])

  useEffect(() => {
    if (!map || !myPosition) return
    // 판매점 표시를 가리거나 누르는 것을 막지 않게 맨 아래에 둔다.
    const content = document.createElement('div')
    content.className = 'pointer-events-none size-[18px] rounded-full border-[3px] border-white bg-ink outline-2 outline-ink'
    const overlay = new kakao.maps.CustomOverlay({ map, position: toLatLng(myPosition), content, yAnchor: 0.5, zIndex: -1 })
    return () => overlay.setMap(null)
  }, [map, myPosition])

  function searchHere() {
    if (!map) return
    const center = map.getCenter()
    const southWest = map.getBounds().getSouthWest()
    const northEast = map.getBounds().getNorthEast()
    onSearchHere({
      lat: center.getLat(),
      lng: center.getLng(),
      level: map.getLevel(),
      south: southWest.getLat(),
      west: southWest.getLng(),
      north: northEast.getLat(),
      east: northEast.getLng(),
    })
  }

  return (
    <>
      <div ref={containerRef} role="region" aria-label="판매점 지도" className="absolute inset-0" />
      {moved && (
        <button
          type="button"
          onClick={searchHere}
          className="absolute top-2.5 left-1/2 z-10 h-11 -translate-x-1/2 rounded-xl border border-outline bg-white px-4 font-semibold"
        >
          이 지역에서 찾기
        </button>
      )}
    </>
  )
}

function toLatLng({ lat, lng }: Point) {
  return new kakao.maps.LatLng(lat, lng)
}
