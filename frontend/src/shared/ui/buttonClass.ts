// 누르면 동작하는 <button>과 화면을 옮기는 <Link>가 같은 모양을 쓰도록 여기에서만 정한다.
const SHAPE = 'flex items-center justify-center rounded-xl font-semibold'
const LARGE = 'h-[52px] text-[17px]'

/** 색을 채운 큰 버튼. 되돌릴 수 없는 일이면 빨간색이다. */
export function filledClass(danger = false): string {
  return `${SHAPE} ${LARGE} text-white disabled:opacity-60 ${danger ? 'bg-error' : 'bg-brand'}`
}

/** 테두리만 있는 보조 버튼. 색을 채운 버튼과 나란히 두면 높이를 맞추도록 `large`를 준다. */
export function outlineClass(large = false): string {
  return `${SHAPE} ${large ? LARGE : 'h-[50px] px-6'} border border-outline disabled:text-sub`
}
