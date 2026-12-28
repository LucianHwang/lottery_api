import { Link, type LinkProps } from 'react-router'

/** 화면에서 가장 중요한 이동 버튼. 모양은 SubmitButton과 같다. */
export function PrimaryLink({ className = '', ...props }: LinkProps & { className?: string }) {
  return (
    <Link
      className={`flex h-[52px] items-center justify-center rounded-xl bg-brand px-7 text-[17px] font-semibold text-white ${className}`}
      {...props}
    />
  )
}
