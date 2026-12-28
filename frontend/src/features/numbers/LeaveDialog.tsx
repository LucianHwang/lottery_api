import { useBeforeUnload, useBlocker } from 'react-router'
import { Dialog } from '../../shared/ui/Dialog.tsx'
import { OutlineButton } from '../../shared/ui/OutlineButton.tsx'

/** 저장하지 않은 내용이 있을 때 화면을 떠나려 하면 먼저 물어본다. 브라우저의 뒤로 가기와 새로고침도 막는다. */
export function LeaveDialog({ shouldAsk }: { shouldAsk: () => boolean }) {
  const blocker = useBlocker(
    ({ currentLocation, nextLocation }) => currentLocation.pathname !== nextLocation.pathname && shouldAsk(),
  )
  // 새로고침이나 탭 닫기에는 우리 창을 띄울 수 없어 브라우저의 확인 창을 쓴다.
  useBeforeUnload((event) => {
    if (shouldAsk()) event.preventDefault()
  })

  return (
    <Dialog
      open={blocker.state === 'blocked'}
      onClose={() => blocker.state === 'blocked' && blocker.reset()}
      title="저장하지 않고 나갈까요?"
      description="고른 번호와 입력한 내용이 사라져요."
    >
      <OutlineButton
        className="h-[52px] text-[17px]"
        onClick={() => blocker.state === 'blocked' && blocker.reset()}
      >
        계속 입력
      </OutlineButton>
      <button
        type="button"
        onClick={() => blocker.state === 'blocked' && blocker.proceed()}
        className="h-[52px] rounded-xl bg-error text-[17px] font-semibold text-white"
      >
        나가기
      </button>
    </Dialog>
  )
}
