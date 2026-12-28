import { Link, type LinkProps } from 'react-router'
import { filledClass } from './buttonClass.ts'

/** 화면에서 가장 중요한 이동 버튼. 모양은 SubmitButton과 같다. */
export function PrimaryLink({ className = '', ...props }: LinkProps & { className?: string }) {
  return <Link className={`${filledClass()} px-7 ${className}`} {...props} />
}
