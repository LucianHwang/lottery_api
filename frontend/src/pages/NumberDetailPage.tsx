import { useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import { useDeleteMyNumber, useMyNumber, useUpcomingDraws } from '../features/numbers/api.ts'
import { drawLabel, shortDrawLabel } from '../features/numbers/drawLabel.ts'
import { NumberLoading } from '../features/numbers/NumberLoading.tsx'
import { NumberResults } from '../features/results/NumberResults.tsx'
import { hasCode } from '../shared/api/client.ts'
import { formatTimestampDate } from '../shared/lib/format.ts'
import { BackLink } from '../shared/ui/BackLink.tsx'
import { Dialog } from '../shared/ui/Dialog.tsx'
import { FormLayout } from '../shared/ui/FormLayout.tsx'
import { LottoBalls } from '../shared/ui/LottoBalls.tsx'
import { OutlineButton } from '../shared/ui/OutlineButton.tsx'
import { PrimaryLink } from '../shared/ui/PrimaryLink.tsx'
import { Toast } from '../shared/ui/Toast.tsx'

const LIST = '/my/numbers'

export function NumberDetailPage() {
  const id = Number(useParams().lottoNumberId)
  const navigate = useNavigate()
  const number = useMyNumber(id)
  const nextDraw = useUpcomingDraws().data?.[0]
  const remove = useDeleteMyNumber(id)
  const [asking, setAsking] = useState(false)

  if (!number.data) return <NumberLoading title="번호 상세" backTo={LIST} queries={[number]} />
  const { title, numbers, targetDrawNo, targetDrawDate, drawn, memo, createdAt } = number.data

  function openDialog() {
    // 앞서 실패했던 문구를 지우고 연다.
    remove.reset()
    setAsking(true)
  }

  async function handleDelete() {
    try {
      await remove.mutateAsync()
    } catch (error) {
      // 다른 기기에서 이미 지운 번호면 지운 것으로 본다.
      if (!hasCode(error, 'LOTTO_NUMBER_NOT_FOUND')) return
    }
    navigate(LIST, { replace: true, state: { toast: '번호를 삭제했어요.' } })
  }

  return (
    <FormLayout
      title={title}
      back={<BackLink to={LIST} from={['/my/results']} />}
      footer={
        <div className="grid grid-cols-2 gap-2.5">
          <OutlineButton className="h-[52px] text-[17px]" onClick={openDialog}>
            삭제
          </OutlineButton>
          <PrimaryLink to={`${LIST}/${id}/edit`} replace>
            수정
          </PrimaryLink>
        </div>
      }
    >
      <div className="mt-5">
        <LottoBalls numbers={numbers} size="large" />
      </div>
      <dl className="mt-7 flex flex-col gap-4">
        <Item label={drawn ? '확인한 회차' : '확인할 회차'}>
          {targetDrawNo && targetDrawDate ? drawLabel(targetDrawNo, targetDrawDate) : nextDraw ? `매주 확인, 다음은 ${shortDrawLabel(nextDraw)}` : '매주 확인'}
        </Item>
        {memo && <Item label="메모">{memo}</Item>}
        <Item label="저장한 날">{formatTimestampDate(createdAt)}</Item>
      </dl>
      <NumberResults lottoNumberId={id} numbers={numbers} />
      <Dialog
        open={asking}
        onClose={() => setAsking(false)}
        title={`‘${title}’ 번호를 삭제할까요?`}
        description="지난 당첨 결과도 함께 사라지고, 되돌릴 수 없어요."
        error={remove.isError ? '삭제하지 못했어요. 잠시 후 다시 시도해 주세요.' : undefined}
      >
        <OutlineButton className="h-[52px] text-[17px]" onClick={() => setAsking(false)}>
          취소
        </OutlineButton>
        <button
          type="button"
          disabled={remove.isPending}
          onClick={handleDelete}
          className="h-[52px] rounded-xl bg-error text-[17px] font-semibold text-white disabled:opacity-60"
        >
          삭제
        </button>
      </Dialog>
      <Toast />
    </FormLayout>
  )
}

function Item({ label, children }: { label: string; children: string }) {
  return (
    <div>
      <dt className="text-[15px] text-sub">{label}</dt>
      <dd className="mt-0.5 break-words whitespace-pre-line">{children}</dd>
    </div>
  )
}
