import { hasCode } from '../../shared/api/client.ts'
import { BackLink } from '../../shared/ui/BackLink.tsx'
import { Message } from '../../shared/ui/Message.tsx'
import { OutlineButton } from '../../shared/ui/OutlineButton.tsx'

type Query = { error: Error | null; refetch: () => unknown }

/** 번호 화면에 필요한 정보를 받는 동안, 또는 받지 못했을 때 보여준다. */
export function NumberLoading({ title, backTo, queries }: { title: string; backTo: string; queries: Query[] }) {
  const failed = queries.filter((query) => query.error)
  // 주소를 잘못 입력했거나, 이미 지웠거나, 다른 사람의 번호인 경우. 다시 불러와도 같다.
  const missing = failed.some((query) =>
    hasCode(query.error, 'LOTTO_NUMBER_NOT_FOUND', 'LOTTO_NUMBER_ACCESS_DENIED', 'COMMON_INVALID_REQUEST'),
  )

  return (
    <div className="mx-auto flex min-h-dvh max-w-[480px] flex-col bg-white pt-[env(safe-area-inset-top)]">
      <title>{`${title} | LottoMate`}</title>
      <header className="flex h-14 items-center px-2">
        <BackLink to={missing ? '/my/numbers' : backTo} />
      </header>
      {missing && <Message title="번호를 찾을 수 없어요" description="이미 삭제한 번호일 수 있어요." />}
      {!missing && failed.length > 0 && (
        <Message title="번호를 불러오지 못했어요" description="인터넷 연결을 확인하고 다시 시도해 주세요.">
          <OutlineButton onClick={() => failed.forEach((query) => query.refetch())}>다시 시도</OutlineButton>
        </Message>
      )}
      {failed.length === 0 && (
        <div role="status" aria-label="불러오는 중" className="flex flex-col gap-4 px-5 pt-1 motion-safe:animate-pulse">
          <div className="h-9 w-40 rounded-lg bg-band" />
          <div className="h-64 rounded-lg bg-band" />
        </div>
      )}
    </div>
  )
}
