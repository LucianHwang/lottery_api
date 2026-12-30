import wasmUrl from 'zxing-wasm/reader/zxing_reader.wasm?url'

/** 사진 한 장에서 QR을 찾아 적힌 글을 돌려준다. 없으면 undefined다. */
export type QrReader = (image: ImageData) => Promise<string | undefined>

let loading: Promise<QrReader> | undefined

/**
 * QR 인식 코드를 내려받는다. iPhone의 Safari에는 QR 인식 기능이 없어 라이브러리를 쓴다.
 * 크기가 커서 QR 화면을 열 때만 받고, 한 번 받으면 다시 쓴다.
 */
export function loadQrReader(): Promise<QrReader> {
  loading ??= load().catch((error: unknown) => {
    // 다시 시도할 수 있게 실패는 남겨 두지 않는다.
    loading = undefined
    throw error
  })
  return loading
}

async function load(): Promise<QrReader> {
  const { prepareZXingModule, readBarcodes } = await import('zxing-wasm/reader')
  await prepareZXingModule({
    // 기본값은 외부 사이트에서 받는 것이라, 우리 사이트에 있는 파일로 바꾼다.
    overrides: { locateFile: (path: string, prefix: string) => (path.endsWith('.wasm') ? wasmUrl : prefix + path) },
    fireImmediately: true,
  })
  return async (image) => {
    const [found] = await readBarcodes(image, { formats: ['QRCode'], maxNumberOfSymbols: 1 })
    return found?.text || undefined
  }
}
