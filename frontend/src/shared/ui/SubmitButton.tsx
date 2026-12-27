/** 입력 화면의 저장 버튼. 처리하는 동안에는 두 번 눌리지 않게 막는다. */
export function SubmitButton({ children, pending }: { children: string; pending: boolean }) {
  return (
    <button
      type="submit"
      disabled={pending}
      className="h-[52px] w-full rounded-xl bg-brand text-[17px] font-semibold text-white disabled:opacity-60"
    >
      {pending ? '잠시만 기다려 주세요' : children}
    </button>
  )
}
