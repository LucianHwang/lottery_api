import { useEffect, useId, useRef, type ReactNode } from 'react'

type Props = {
  open: boolean
  onClose: () => void
  title: string
  description: string
  error?: string
  /** 아래쪽 버튼 */
  children: ReactNode
}

/**
 * 화면을 덮는 확인 창. 브라우저의 `<dialog>`를 쓰면 뒤 화면이 눌리지 않고,
 * Esc나 Android 뒤로 가기로 닫히는 동작을 직접 만들지 않아도 된다.
 */
export function Dialog({ open, onClose, title, description, error, children }: Props) {
  const ref = useRef<HTMLDialogElement>(null)
  const titleId = useId()
  const descriptionId = useId()

  useEffect(() => {
    if (open) ref.current?.showModal()
    else ref.current?.close()
  }, [open])

  return (
    <dialog
      ref={ref}
      role="alertdialog"
      aria-labelledby={titleId}
      aria-describedby={descriptionId}
      onClose={onClose}
      className="m-auto w-[calc(100%-40px)] max-w-[440px] rounded-2xl bg-white px-5 pt-6 pb-5 text-ink backdrop:bg-ink/55"
    >
      <h2 id={titleId} className="text-xl leading-[1.4] font-bold wrap-anywhere">
        {title}
      </h2>
      <p id={descriptionId} className="mt-1.5 text-sub">
        {description}
      </p>
      {error && (
        <p role="alert" className="mt-2 text-[15px] text-error">
          {error}
        </p>
      )}
      <div className="mt-5 grid auto-cols-fr grid-flow-col gap-2.5">{children}</div>
    </dialog>
  )
}
