import type { ComponentProps } from 'react'
import { outlineClass } from './buttonClass.ts'

type Props = ComponentProps<'button'> & {
  /** 색을 채운 버튼과 나란히 둘 때 */
  large?: boolean
}

/** 테두리만 있는 보조 버튼 */
export function OutlineButton({ large, className = '', ...props }: Props) {
  return <button type="button" className={`${outlineClass(large)} ${className}`} {...props} />
}
