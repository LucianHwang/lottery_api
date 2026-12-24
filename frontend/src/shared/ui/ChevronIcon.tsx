/** 펼치기를 나타내는 아래쪽 화살표 */
export function ChevronIcon({ size = 20, className = '' }: { size?: number; className?: string }) {
  return (
    <svg
      aria-hidden="true"
      width={size}
      height={size}
      viewBox="0 0 20 20"
      fill="none"
      stroke="currentColor"
      strokeWidth="2.2"
      strokeLinecap="round"
      strokeLinejoin="round"
      className={`shrink-0 text-sub ${className}`}
    >
      <path d="M4 7.5 L10 13.5 L16 7.5" />
    </svg>
  )
}
