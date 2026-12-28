import { Link, useLocation, useParams } from 'react-router'
import { isDrawn, useDraw, type Draw } from '../features/draws/api.ts'
import { DrawDetails } from '../features/draws/DrawDetails.tsx'
import { ApiError } from '../shared/api/client.ts'
import { formatDate } from '../shared/lib/format.ts'
import { BackLink } from '../shared/ui/BackLink.tsx'
import { LottoBalls } from '../shared/ui/LottoBalls.tsx'
import { Message } from '../shared/ui/Message.tsx'
import { OutlineButton } from '../shared/ui/OutlineButton.tsx'

/** 회차 하나. 내 당첨 결과에서 넘어오거나 주소로 바로 연다. */
export function DrawDetailPage() {
  const { drawNo = '' } = useParams()
  const { state } = useLocation()
  // 숫자가 아닌 주소는 서버에 묻지 않는다.
  const valid = /^\d+$/.test(drawNo)

  return (
    <>
      <title>{`${valid ? `${drawNo}회 당첨번호` : '회차 정보'} | LottoMate`}</title>
      <header className="flex h-14 items-center px-2">
        <BackLink to={state?.backTo ?? '/draws'} />
      </header>
      {valid ? <DrawContent drawNo={Number(drawNo)} /> : <NotFound />}
    </>
  )
}

function DrawContent({ drawNo }: { drawNo: number }) {
  const { data: draw, error, refetch } = useDraw(drawNo)

  if (draw) {
    if (isDrawn(draw)) return <DrawnDraw draw={draw} />
    return (
      <Message
        title={`${draw.drawNo}회는 아직 추첨 전이에요`}
        description={`${formatDate(draw.drawDate)} 토요일에 추첨해요.`}
      />
    )
  }
  if (error instanceof ApiError && error.status < 500) return <NotFound />
  if (error) {
    return (
      <Message title="회차 정보를 불러오지 못했어요" description="인터넷 연결을 확인하고 다시 시도해 주세요.">
        <OutlineButton onClick={() => refetch()}>다시 시도</OutlineButton>
      </Message>
    )
  }
  return (
    <div role="status" aria-label="회차 정보를 불러오는 중" className="flex flex-col gap-4 px-5 pt-1 motion-safe:animate-pulse">
      <div className="h-[60px] w-52 rounded-lg bg-band" />
      <div className="h-[46px] rounded-full bg-band" />
      <div className="h-64 rounded-lg bg-band" />
    </div>
  )
}

function DrawnDraw({ draw }: { draw: Draw }) {
  return (
    <>
      <div className={`flex flex-col gap-4 px-5 pt-1 ${draw.hasWinningStores ? 'pb-2.5' : 'pb-5'}`}>
        <div>
          <h1 className="text-[28px] leading-[1.3] font-bold">{draw.drawNo}회 당첨번호</h1>
          <p className="text-sub">{formatDate(draw.drawDate)} 추첨</p>
        </div>
        <LottoBalls numbers={draw.numbers} bonusNumber={draw.bonusNumber} size="large" />
        <Link
          to={`/my/results?drawNo=${draw.drawNo}`}
          className="flex h-[52px] items-center justify-center rounded-xl bg-brand text-[17px] font-semibold text-white"
        >
          내 번호와 비교하기
        </Link>
      </div>
      <DrawDetails draw={draw} />
    </>
  )
}

function NotFound() {
  return (
    <Message
      title="회차 정보가 없어요"
      description="1000회부터 볼 수 있어요. 방금 추첨한 회차라면 잠시 후 다시 확인해 주세요."
    >
      <Link to="/draws" className="flex h-[50px] items-center rounded-xl border border-outline px-6 font-semibold">
        최신 회차 보기
      </Link>
    </Message>
  )
}
