import type { ComponentProps } from 'react'

/** 테두리만 있는 보조 버튼 */
export function OutlineButton({ className = '', ...props }: ComponentProps<'button'>) {
  return (
    <button
      type="button"
      className={`h-[50px] rounded-xl border border-outline px-6 font-semibold disabled:text-sub ${className}`}
      {...props}
    />
  )
}
