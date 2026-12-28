import { useNavigate } from 'react-router'
import { useMyNumbers, useSaveMyNumber, useUpcomingDraws, type MyNumber } from '../features/numbers/api.ts'
import { shortDrawLabel } from '../features/numbers/drawLabel.ts'
import { NumberForm } from '../features/numbers/NumberForm.tsx'
import { NumberLoading } from '../features/numbers/NumberLoading.tsx'

const LIST = '/my/numbers'

export function NumberNewPage() {
  const navigate = useNavigate()
  const numbers = useMyNumbers()
  const draws = useUpcomingDraws()
  const save = useSaveMyNumber()

  // 이름은 저장한 번호를 보고 정하므로 목록까지 받은 다음 입력 칸을 연다.
  if (!numbers.data || !draws.data) {
    return <NumberLoading title="번호 추가" backTo={LIST} queries={[numbers, draws]} />
  }

  const upcoming = draws.data
  return (
    <NumberForm
      title="번호 추가"
      backTo={LIST}
      initial={{ title: suggestName(numbers.data), numbers: [], repeatWeekly: true }}
      draws={upcoming}
      onSave={async (input) => {
        await save.mutateAsync(input)
        const target = upcoming.find((draw) => draw.drawNo === input.targetDrawNo)
        const when = target ? `${shortDrawLabel(target)}에` : `${shortDrawLabel(upcoming[0])}부터`
        navigate(LIST, { replace: true, state: { toast: `번호를 저장했어요. ${when} 확인해요.` } })
      }}
    />
  )
}

/** "내 번호 4"처럼 아직 쓰지 않은 이름을 채워 둔다. */
function suggestName(numbers: MyNumber[]): string {
  const used = new Set(numbers.map((number) => number.title))
  let order = numbers.length + 1
  while (used.has(`내 번호 ${order}`)) order++
  return `내 번호 ${order}`
}
