import { Dialog } from '../../shared/ui/Dialog.tsx'

/** 앞으로 확인할 번호가 100개 찼을 때의 안내 */
export function LimitDialog({ open, onClose }: { open: boolean; onClose: () => void }) {
  return (
    <Dialog
      open={open}
      onClose={onClose}
      title="번호는 100개까지 저장할 수 있어요"
      description="쓰지 않는 번호를 지우면 새로 저장할 수 있어요. 추첨이 끝난 번호는 개수에 들어가지 않아요."
    >
      <button
        type="button"
        onClick={onClose}
        className="h-[52px] rounded-xl bg-brand text-[17px] font-semibold text-white"
      >
        확인
      </button>
    </Dialog>
  )
}
