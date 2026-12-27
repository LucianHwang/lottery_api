import { useNavigate, useParams } from 'react-router'
import { useMyNumber, useSaveMyNumber, useUpcomingDraws, type MyNumber, type UpcomingDraw } from '../features/numbers/api.ts'
import { NumberForm } from '../features/numbers/NumberForm.tsx'
import { NumberLoading } from '../features/numbers/NumberLoading.tsx'

export function NumberEditPage() {
  const id = Number(useParams().lottoNumberId)
  const detail = `/my/numbers/${id}`
  const navigate = useNavigate()
  const number = useMyNumber(id)
  const draws = useUpcomingDraws()
  const save = useSaveMyNumber(id)

  if (!number.data || !draws.data) {
    return <NumberLoading title="번호 수정" backTo={detail} queries={[number, draws]} />
  }

  return (
    <NumberForm
      title="번호 수정"
      backTo={detail}
      initial={number.data}
      draws={withCurrentDraw(draws.data, number.data)}
      onSave={async (input) => {
        await save.mutateAsync(input)
        navigate(detail, { replace: true, state: { toast: '번호를 수정했어요.' } })
      }}
    />
  )
}

/** 추첨이 끝난 번호를 고칠 때는 원래 회차를 그대로 둘 수 있게 목록에 넣는다. */
function withCurrentDraw(draws: UpcomingDraw[], { targetDrawNo, targetDrawDate }: MyNumber): UpcomingDraw[] {
  if (!targetDrawNo || !targetDrawDate || draws.some((draw) => draw.drawNo === targetDrawNo)) return draws
  return [{ drawNo: targetDrawNo, drawDate: targetDrawDate }, ...draws]
}
