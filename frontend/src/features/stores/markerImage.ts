import type { MarkerKind } from './storeLabels.ts'

const PIN = 'M-7 -33 H7 A7 7 0 0 1 14 -26 V-14 A7 7 0 0 1 7 -7 H4.5 L0 0 L-4.5 -7 H-7 A7 7 0 0 1 -14 -14 V-26 A7 7 0 0 1 -7 -33 Z'
const SHOP = 'M-7 -21 L-5.5 -27 H5.5 L7 -21 Z M-5.5 -21 V-13 H5.5 V-21 M-1.5 -13 V-17.5 H2 V-13'
const STAR = 'M0 -5.6 L1.6 -2 L5.6 -1.6 L2.6 1.1 L3.5 5 L0 3 L-3.5 5 L-2.6 1.1 L-5.6 -1.6 L-1.6 -2 Z'

/** 그림에서 꼬리 끝의 위치. 여기가 판매점 자리다. */
const TIP = { x: 22, y: 42 }

/**
 * 판매점 표시 그림. 동그라미는 번호 공과 헷갈리므로 모서리가 둥근 사각형에 꼬리를 단다.
 * 이번 회차 당첨점은 보라색으로 칠하고, 색을 구분하기 어려워도 알 수 있게 모서리에 별을 붙인다.
 * 고른 판매점은 먹색으로 칠한다. 당첨점이면 별은 그대로 둔다.
 * 지도 그림에는 Tailwind를 쓸 수 없어 색상 값을 index.css에서 읽는다.
 */
export function markerSrc(kind: MarkerKind, selected = false): string {
  const style = getComputedStyle(document.documentElement)
  const white = style.getPropertyValue('--color-white').trim() || 'white'
  const brand = style.getPropertyValue('--color-brand').trim()
  const sub = style.getPropertyValue('--color-sub').trim()
  const ink = style.getPropertyValue('--color-ink').trim()

  const won = kind === 'current'
  const fill = selected ? ink : won ? brand : white
  const line = fill === white ? sub : white
  const badge =
    `<rect x="5" y="-41" width="16" height="16" rx="5" fill="${white}" stroke="${brand}" stroke-width="1.5"/>` +
    `<path transform="translate(13 -32.8)" d="${STAR}" fill="${brand}"/>`
  const svg =
    '<svg xmlns="http://www.w3.org/2000/svg" width="44" height="44" viewBox="0 0 44 44">' +
    `<g transform="translate(${TIP.x} ${TIP.y})" stroke-linecap="round" stroke-linejoin="round">` +
    `<path d="${PIN}" fill="${fill}" stroke="${line}" stroke-width="1.5"/>` +
    `<path d="${SHOP}" fill="none" stroke="${line}" stroke-width="1.6"/>` +
    `${won ? badge : ''}</g></svg>`
  return `data:image/svg+xml,${encodeURIComponent(svg)}`
}

/** 지도에 놓을 그림. 고른 판매점은 크게 그린다. */
export function markerImage(kind: MarkerKind, selected = false): kakao.maps.MarkerImage {
  const size = selected ? 64 : 44
  return new kakao.maps.MarkerImage(markerSrc(kind, selected), new kakao.maps.Size(size, size), {
    offset: new kakao.maps.Point((size * TIP.x) / 44, (size * TIP.y) / 44),
  })
}
