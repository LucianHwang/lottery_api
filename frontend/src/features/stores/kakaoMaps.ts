import { KAKAO_MAP_KEY } from '../../shared/config/env.ts'

export interface Point {
  lat: number
  lng: number
}

/** 지도에 보이는 화면. lat과 lng는 가운데이고, level은 확대 정도(작을수록 가까움)다. */
export interface MapScreen extends Point {
  level: number
  south: number
  west: number
  north: number
  east: number
}

export interface Place extends Point {
  name: string
  isStation: boolean
}

/** 카카오맵 코드를 내려받는다. 지도를 열 때만 필요하므로 첫 화면에는 넣지 않는다. */
export function loadKakaoMaps(): Promise<boolean> {
  return new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.src = `https://dapi.kakao.com/v2/maps/sdk.js?appkey=${KAKAO_MAP_KEY}&autoload=false&libraries=services,clusterer`
    script.onload = () => kakao.maps.load(() => resolve(true))
    script.onerror = () => {
      script.remove()
      reject(new Error('카카오맵을 불러오지 못했습니다.'))
    }
    document.head.append(script)
  })
}

/** 장소 이름으로 좌표를 찾는다. 이름이 같은 지하철역이 있으면 역을 먼저 고른다. 찾지 못하면 null이다. */
export function findPlace(keyword: string): Promise<Place | null> {
  return new Promise((resolve) => {
    new kakao.maps.services.Places().keywordSearch(keyword, (results, status) => {
      if (status !== kakao.maps.services.Status.OK) return resolve(null)
      // 역은 "판교역 신분당선"처럼 뒤에 노선이 붙는다. "경기 판교역"으로 찾아도 되도록 마지막 단어와 견준다.
      const name = keyword.split(/\s+/).at(-1)
      const station = results.find(
        (place) => place.category_group_code === 'SW8' && place.place_name.split(' ')[0] === name,
      )
      const place = station ?? results[0]
      if (!place) return resolve(null)
      resolve({ name: place.place_name, lat: Number(place.y), lng: Number(place.x), isStation: station !== undefined })
    })
  })
}
