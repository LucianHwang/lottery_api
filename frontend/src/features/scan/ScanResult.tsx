import { afterTax } from '../draws/afterTax.ts'
import type { ScannedTicket } from '../numbers/api.ts'
import { drawLabel } from '../numbers/drawLabel.ts'
import { resultLabel, summaryLabel } from '../results/resultLabel.ts'
import { formatNumber } from '../../shared/lib/format.ts'
import { LottoBalls } from '../../shared/ui/LottoBalls.tsx'
import { OutlineButton } from '../../shared/ui/OutlineButton.tsx'
import { PrimaryLink } from '../../shared/ui/PrimaryLink.tsx'

/** 용지에서 읽어 저장한 번호. 추첨이 끝난 회차면 결과도 보여준다. */
export function ScanResult({ ticket, onScanAgain }: { ticket: ScannedTicket; onScanAgain: () => void }) {
  const { drawNo, drawDate, numbers } = ticket
  return (
    <>
      <header className="px-5 pt-5 pb-3">
        <h1 className="text-[28px] leading-[1.3] font-bold">번호 {numbers.length}개를 등록했어요</h1>
        <p className="text-[15px] text-sub">{drawLabel(drawNo, drawDate)}</p>
      </header>
      {ticket.drawn && <Summary numbers={numbers} />}
      <ul className="border-t border-line">
        {numbers.map(({ id, title, numbers: picked, latestResult }) => (
          <li key={id} className="flex flex-col gap-2.5 border-b border-line px-5 py-4">
            <span className="text-[17px] font-semibold">{title}</span>
            <LottoBalls numbers={picked} size="small" />
            {latestResult && (
              <span className={`text-[15px] ${latestResult.rank ? 'font-bold text-brand' : 'text-sub'}`}>
                {resultLabel(latestResult)}
              </span>
            )}
          </li>
        ))}
      </ul>
      <div className="grid grid-cols-2 gap-2.5 px-5 pt-5 pb-6">
        <OutlineButton large onClick={onScanAgain}>
          다른 용지 찍기
        </OutlineButton>
        <PrimaryLink to="/my/numbers" className="px-0">
          내 번호 보기
        </PrimaryLink>
      </div>
    </>
  )
}

function Summary({ numbers }: Pick<ScannedTicket, 'numbers'>) {
  const results = numbers.flatMap(({ latestResult }) => latestResult ?? [])
  // 추첨은 했지만 서버가 당첨번호를 아직 받지 못했다.
  if (results.length === 0) return <p className="px-5 pb-4">결과가 나오면 내 번호에서 볼 수 있어요.</p>

  const wonCount = results.filter(({ rank }) => rank).length
  const total = results.reduce((sum, { prizeAmount }) => sum + prizeAmount, 0)
  const taxed = results.some(({ prizeAmount }) => afterTax(prizeAmount) < prizeAmount)
  return (
    <div className="px-5 pb-4">
      <p className="font-semibold">{summaryLabel({ checkedCount: results.length, wonCount })}</p>
      {wonCount > 0 && (
        <p className="mt-0.5 text-[28px] leading-[1.3] font-bold text-brand">당첨금 {formatNumber(total)}원</p>
      )}
      {taxed && <p className="mt-0.5 text-[15px] text-sub">세금을 떼기 전 금액이에요.</p>}
    </div>
  )
}
