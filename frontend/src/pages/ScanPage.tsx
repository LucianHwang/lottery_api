import { useEffect, useRef, useState, type ReactNode } from 'react'
import { useLocation } from 'react-router'
import { useScanTicket } from '../features/numbers/api.ts'
import { QrCamera, type CameraFailure } from '../features/scan/QrCamera.tsx'
import { ScanResult } from '../features/scan/ScanResult.tsx'
import { hasCode } from '../shared/api/client.ts'
import { FilledButton } from '../shared/ui/FilledButton.tsx'
import { LoadError } from '../shared/ui/LoadError.tsx'
import { Message } from '../shared/ui/Message.tsx'
import { OutlineLink } from '../shared/ui/OutlineLink.tsx'
import { ScreenSkeleton } from '../shared/ui/ScreenFrame.tsx'

/** 카메라 대신 안내를 보여주는 이유. notTicket은 로또 용지가 아닌 QR을 읽은 경우다. */
type Problem = CameraFailure | 'notTicket'

/** 결과를 보다가 하단의 QR 탭을 다시 누르면 처음부터 찍을 수 있게, 화면에 들어올 때마다 새로 시작한다. */
export function ScanPage() {
  const { key } = useLocation()
  return (
    <>
      <title>QR로 번호 등록 | LottoMate</title>
      <Scan key={key} />
    </>
  )
}

function Scan() {
  const [problem, setProblem] = useState<Problem | undefined>(() => (isTouchDevice() ? undefined : 'missing'))
  const scan = useScanTicket()
  const root = useRef<HTMLDivElement>(null)
  const stage = scan.isIdle ? (problem ?? 'camera') : scan.status
  const shownStage = useRef(stage)

  useEffect(() => {
    if (shownStage.current === stage) return
    shownStage.current = stage
    // 주소는 그대로여도 내용이 바뀐 것을 스크린리더가 알 수 있게 새 제목으로 초점을 옮긴다.
    const heading = root.current?.querySelector('h1')
    heading?.setAttribute('tabindex', '-1')
    heading?.focus()
  }, [stage])

  function handleRead(text: string) {
    // 로또와 상관없는 QR의 내용은 서버로 보내지 않는다.
    if (isDhlotteryUrl(text)) scan.mutate(text)
    else setProblem('notTicket')
  }

  function scanAgain() {
    setProblem(undefined)
    scan.reset()
  }

  return (
    <div ref={root} className="flex flex-1 flex-col">
      {scan.isSuccess ? (
        <ScanResult ticket={scan.data} onScanAgain={scanAgain} />
      ) : scan.isPending ? (
        <div className="pt-5">
          <ScreenSkeleton />
        </div>
      ) : scan.isError ? (
        <SaveFailed error={scan.error} onScanAgain={scanAgain} onRetry={() => scan.mutate(scan.variables)} />
      ) : problem ? (
        <CameraProblem problem={problem} onScanAgain={scanAgain} />
      ) : (
        <QrCamera onRead={handleRead} onFail={setProblem} />
      )}
    </div>
  )
}

function CameraProblem({ problem, onScanAgain }: { problem: Problem; onScanAgain: () => void }) {
  switch (problem) {
    case 'notTicket':
      return <NotTicket onScanAgain={onScanAgain} />
    case 'missing':
      return (
        <Message title="휴대폰에서 찍어 주세요" description="휴대폰 카메라로 로또 용지의 QR을 찍으면 번호가 등록돼요.">
          <TypeInstead />
        </Message>
      )
    case 'denied':
      return (
        <Message title="카메라를 사용할 수 없어요" description="브라우저 설정에서 이 사이트의 카메라를 허용해 주세요.">
          <Buttons>
            <TypeInstead />
            <ScanButton onClick={onScanAgain}>다시 시도</ScanButton>
          </Buttons>
        </Message>
      )
    case 'failed':
      return (
        <Message
          title="카메라를 켜지 못했어요"
          description="카메라를 쓰는 다른 앱을 닫거나 인터넷 연결을 확인하고 다시 시도해 주세요."
        >
          <Buttons>
            <TypeInstead />
            <ScanButton onClick={onScanAgain}>다시 시도</ScanButton>
          </Buttons>
        </Message>
      )
  }
}

type SaveFailedProps = { error: Error; onScanAgain: () => void; onRetry: () => void }

function SaveFailed({ error, onScanAgain, onRetry }: SaveFailedProps) {
  if (hasCode(error, 'LOTTO_QR_INVALID', 'COMMON_VALIDATION_ERROR')) return <NotTicket onScanAgain={onScanAgain} />
  if (hasCode(error, 'LOTTO_QR_ALREADY_SAVED')) {
    return (
      <Message title="이미 등록한 용지예요" description="등록한 번호는 내 번호에서 볼 수 있어요.">
        <Buttons>
          <MyNumbers />
          <ScanButton onClick={onScanAgain}>다른 용지 찍기</ScanButton>
        </Buttons>
      </Message>
    )
  }
  if (hasCode(error, 'LOTTO_NUMBER_DRAW_NOT_SELECTABLE')) {
    return (
      <Message title="등록할 수 없는 회차예요" description="추첨한 지 1년이 지난 용지는 등록할 수 없어요.">
        <ScanButton onClick={onScanAgain}>다른 용지 찍기</ScanButton>
      </Message>
    )
  }
  if (hasCode(error, 'LOTTO_NUMBER_LIMIT_EXCEEDED')) {
    return (
      <Message
        title="번호를 더 저장할 수 없어요"
        description="번호는 100개까지 저장할 수 있어요. 쓰지 않는 번호를 지우고 다시 찍어 주세요."
      >
        <Buttons>
          <MyNumbers />
          <ScanButton onClick={onScanAgain}>다시 찍기</ScanButton>
        </Buttons>
      </Message>
    )
  }
  // 읽은 값이 남아 있어 다시 찍지 않아도 된다.
  return <LoadError title="번호를 저장하지 못했어요" error={error} onRetry={onRetry} />
}

function NotTicket({ onScanAgain }: { onScanAgain: () => void }) {
  return (
    <Message title="로또 6/45 용지의 QR이 아니에요" description="로또 6/45 용지에 있는 QR을 찍어 주세요.">
      <ScanButton onClick={onScanAgain}>다시 찍기</ScanButton>
    </Message>
  )
}

function Buttons({ children }: { children: ReactNode }) {
  return <div className="grid auto-cols-fr grid-flow-col gap-2.5">{children}</div>
}

function ScanButton({ children, onClick }: { children: string; onClick: () => void }) {
  return (
    <FilledButton onClick={onClick} className="px-6">
      {children}
    </FilledButton>
  )
}

function TypeInstead() {
  return (
    <OutlineLink large to="/my/numbers/new" className="px-6">
      직접 입력
    </OutlineLink>
  )
}

function MyNumbers() {
  return (
    <OutlineLink large to="/my/numbers" className="px-6">
      내 번호 보기
    </OutlineLink>
  )
}

/** 하단의 QR 탭을 보여주는 조건(AppLayout의 pointer-coarse)과 같다. */
function isTouchDevice(): boolean {
  return matchMedia('(pointer: coarse)').matches
}

/** 용지가 맞는지는 서버가 확인하고, 여기서는 동행복권 주소인지만 본다. */
function isDhlotteryUrl(text: string): boolean {
  try {
    return /(^|\.)dhlottery\.co\.kr$/.test(new URL(text.trim()).hostname)
  } catch {
    return false
  }
}
