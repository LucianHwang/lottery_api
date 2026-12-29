/** 지도를 나타내는 핀. 하단 지도 탭과 지도로 가는 버튼에 쓴다. */
export function MapPinIcon() {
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
      <path d="M12 21.5 C7.5 16.5 5 13 5 9.8 A7 7 0 0 1 19 9.8 C19 13 16.5 16.5 12 21.5 Z" />
      <circle cx="12" cy="9.8" r="2.5" />
    </svg>
  )
}
