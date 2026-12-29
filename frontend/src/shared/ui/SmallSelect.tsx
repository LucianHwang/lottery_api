import type { ComponentProps } from 'react'
import { ChevronIcon } from './ChevronIcon.tsx'

/** 목록을 거르는 작은 선택 칸 */
export function SmallSelect({ className = '', ...props }: ComponentProps<'select'>) {
  return (
    <span className={`relative min-w-0 ${className}`}>
      <select
        className="h-11 w-full cursor-pointer appearance-none rounded-[10px] border border-field bg-white pr-8 pl-3 max-[359px]:pr-6 max-[359px]:pl-2"
        {...props}
      />
      <ChevronIcon size={16} className="pointer-events-none absolute top-3.5 right-2.5 max-[359px]:right-1.5" />
    </span>
  )
}
