import type { ComponentProps } from 'react'
import { filledClass } from './buttonClass.ts'

type Props = ComponentProps<'button'> & {
  /** 삭제처럼 되돌릴 수 없는 일이면 빨간색으로 보여준다. */
  danger?: boolean
}

/** 색을 채운 큰 버튼. 폼을 보낼 때는 SubmitButton, 화면을 옮길 때는 PrimaryLink를 쓴다. */
export function FilledButton({ danger, className = '', ...props }: Props) {
  return <button type="button" className={`${filledClass(danger)} ${className}`} {...props} />
}
