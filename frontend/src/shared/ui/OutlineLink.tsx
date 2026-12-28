import { Link, type LinkProps } from 'react-router'
import { outlineClass } from './buttonClass.ts'

/** 화면을 옮기는 보조 버튼. 모양은 OutlineButton과 같다. */
export function OutlineLink({ large, className = '', ...props }: LinkProps & { large?: boolean; className?: string }) {
  return <Link className={`${outlineClass(large)} ${className}`} {...props} />
}
