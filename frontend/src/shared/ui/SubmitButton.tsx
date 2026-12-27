/** 입력 화면의 저장 버튼. 처리하는 동안에는 두 번 눌리지 않게 막는다. 입력 칸 바깥에 둘 때는 `form`에 폼의 id를 준다. */
export function SubmitButton({ children, pending, form }: { children: string; pending: boolean; form?: string }) {
  return (
    <button
      type="submit"
      form={form}
      disabled={pending}
      className="h-[52px] w-full rounded-xl bg-brand text-[17px] font-semibold text-white disabled:opacity-60"
    >
      {pending ? '잠시만 기다려 주세요' : children}
    </button>
  )
}
