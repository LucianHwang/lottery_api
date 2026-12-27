/** 오류가 표시된 첫 입력 칸으로 옮긴다. 오류 문구가 화면에 그려진 다음에 찾아야 해서 한 박자 기다린다. */
export function focusFirstError(form: HTMLFormElement) {
  requestAnimationFrame(() => form.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus())
}
