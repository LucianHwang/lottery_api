import { useEffect, useEffectEvent, useRef, useState } from 'react'
import { loadQrReader } from './qrReader.ts'

/** denied: 카메라를 허용하지 않음, missing: 쓸 수 있는 카메라가 없음, failed: 그 밖의 문제 */
export type CameraFailure = 'denied' | 'missing' | 'failed'

/** 한 번 읽고 다음에 읽을 때까지 쉬는 시간(ms). 쉬지 않으면 휴대폰이 뜨거워진다. */
const READ_INTERVAL = 120
/** 읽을 사진의 최대 크기(px). 크면 느려지고 작으면 QR의 점이 뭉개진다. */
const MAX_IMAGE_SIZE = 800

type Props = {
  /** QR을 읽으면 카메라를 끄고 한 번만 부른다. */
  onRead: (text: string) => void
  onFail: (failure: CameraFailure) => void
}

/** 후면 카메라를 보여주고 가운데 네모 안의 QR을 읽는다. 화면을 떠나거나 끄면 카메라도 끈다. */
export function QrCamera({ onRead, onFail }: Props) {
  const videoRef = useRef<HTMLVideoElement>(null)
  const guideRef = useRef<HTMLDivElement>(null)
  const [ready, setReady] = useState(false)
  const handleRead = useEffectEvent(onRead)
  const handleFail = useEffectEvent(onFail)

  useEffect(() => {
    const video = videoRef.current!
    const guide = guideRef.current!
    const canvas = document.createElement('canvas')
    let stream: MediaStream | undefined
    // 카메라를 끄거나 다시 켤 때마다 바뀐다. 기다리는 동안 값이 바뀌었으면 그 작업은 그만둔다.
    let run = 0

    function stop() {
      run++
      stream?.getTracks().forEach((track) => track.stop())
      stream = undefined
      video.srcObject = null
    }

    async function start() {
      stop()
      const current = run
      try {
        const loading = loadQrReader()
        // 카메라를 먼저 기다리므로, 그 사이의 실패는 아래의 await에서 처리한다.
        loading.catch(() => {})
        const opened = await openCamera()
        if (run !== current) return opened.getTracks().forEach((track) => track.stop())
        stream = opened
        video.srcObject = opened
        await video.play()
        if (run !== current) return
        setReady(true)

        const read = await loading
        while (run === current) {
          const image = capture(video, guide, canvas)
          const text = image && (await read(image))
          if (run !== current) return
          if (text) {
            stop()
            return handleRead(text)
          }
          await new Promise((resolve) => setTimeout(resolve, READ_INTERVAL))
        }
      } catch (error) {
        if (run !== current) return
        stop()
        handleFail(failureOf(error))
      }
    }

    function handleVisibility() {
      setReady(false)
      if (document.hidden) stop()
      else void start()
    }

    void start()
    document.addEventListener('visibilitychange', handleVisibility)
    return () => {
      document.removeEventListener('visibilitychange', handleVisibility)
      stop()
    }
  }, [])

  return (
    // 카메라가 한 화면에 들어오게 하단 메뉴(58px과 선 1px)를 뺀 높이로 맞춘다.
    <div className="relative flex h-[calc(100dvh-59px-env(safe-area-inset-bottom))] min-h-[420px] flex-col items-center justify-center overflow-hidden bg-ink text-white">
      {/* iPhone은 playsInline이 없으면 동영상을 전체 화면으로 연다. */}
      <video ref={videoRef} muted playsInline aria-hidden className="absolute inset-0 size-full object-cover" />
      <h1 className="absolute inset-x-0 top-[env(safe-area-inset-top)] z-10 px-5 pt-5 text-xl font-bold">QR로 번호 등록</h1>
      {/* 네모 바깥을 어둡게 칠한다. */}
      <div
        ref={guideRef}
        className="relative aspect-square w-[min(68%,280px)] rounded-2xl border-[3px] border-white outline-[100vmax] outline-ink/70"
      />
      <p role="status" className="relative mt-6 px-5 text-center font-semibold">
        {ready ? '로또 용지의 QR을 네모 안에 맞춰 주세요' : '카메라를 켜는 중이에요'}
      </p>
    </div>
  )
}

function openCamera(): Promise<MediaStream> {
  // HTTPS가 아니면 브라우저가 이 기능을 아예 주지 않는다.
  if (!navigator.mediaDevices) return Promise.reject(new DOMException('카메라를 쓸 수 없습니다.', 'NotFoundError'))
  return navigator.mediaDevices.getUserMedia({
    audio: false,
    // 후면 카메라가 없으면 있는 카메라를 쓴다.
    video: { facingMode: { ideal: 'environment' }, width: { ideal: 1280 }, height: { ideal: 720 } },
  })
}

function failureOf(error: unknown): CameraFailure {
  const name = error instanceof Error ? error.name : ''
  if (name === 'NotAllowedError') return 'denied'
  return name === 'NotFoundError' ? 'missing' : 'failed'
}

/** 화면의 네모 안에 보이는 부분만 잘라 낸다. 아직 영상이 나오지 않으면 undefined다. */
function capture(video: HTMLVideoElement, guide: HTMLElement, canvas: HTMLCanvasElement): ImageData | undefined {
  const { videoWidth, videoHeight } = video
  const shown = video.getBoundingClientRect()
  if (!videoWidth || !shown.width) return undefined
  // object-cover는 화면을 꽉 채우도록 영상을 키우고 넘치는 부분을 자른다.
  const scale = Math.max(shown.width / videoWidth, shown.height / videoHeight)
  const box = guide.getBoundingClientRect()
  const side = Math.min(box.width / scale, videoWidth, videoHeight)
  const centerX = videoWidth / 2 + (box.left + box.width / 2 - (shown.left + shown.width / 2)) / scale
  const centerY = videoHeight / 2 + (box.top + box.height / 2 - (shown.top + shown.height / 2)) / scale
  const size = Math.round(Math.min(side, MAX_IMAGE_SIZE))

  canvas.width = size
  canvas.height = size
  const context = canvas.getContext('2d', { willReadFrequently: true })!
  context.drawImage(video, centerX - side / 2, centerY - side / 2, side, side, 0, 0, size, size)
  return context.getImageData(0, 0, size, size)
}
