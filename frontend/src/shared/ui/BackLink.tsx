import { Link, type LinkProps } from 'react-router'

export function BackLink(props: LinkProps) {
  return (
    <Link aria-label="뒤로" replace className="flex size-11 items-center justify-center" {...props}>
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
        <path d="M15 5 L8 12 L15 19" />
      </svg>
    </Link>
  )
}
