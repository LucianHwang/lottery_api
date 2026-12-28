import { hasCode } from '../../shared/api/client.ts'
import { BackLink } from '../../shared/ui/BackLink.tsx'
import { LoadError } from '../../shared/ui/LoadError.tsx'
import { Message } from '../../shared/ui/Message.tsx'
import { ScreenFrame, ScreenSkeleton } from '../../shared/ui/ScreenFrame.tsx'

type Query = { error: Error | null; refetch: () => unknown }

/** 번호 화면에 필요한 정보를 받는 동안, 또는 받지 못했을 때 보여준다. */
export function NumberLoading({ title, backTo, queries }: { title: string; backTo: string; queries: Query[] }) {
  const failed = queries.filter((query) => query.error)
  // 주소를 잘못 입력했거나, 이미 지웠거나, 다른 사람의 번호인 경우. 다시 불러와도 같다.
  const missing = failed.some((query) =>
    hasCode(query.error, 'LOTTO_NUMBER_NOT_FOUND', 'LOTTO_NUMBER_ACCESS_DENIED', 'COMMON_INVALID_REQUEST'),
  )

  return (
    <ScreenFrame back={<BackLink to={missing ? '/my/numbers' : backTo} />}>
      <title>{`${title} | LottoMate`}</title>
      {missing && <Message title="번호를 찾을 수 없어요" description="이미 삭제한 번호일 수 있어요." />}
      {!missing && failed.length > 0 && (
        <LoadError
          title="번호를 불러오지 못했어요"
          error={failed[0].error}
          onRetry={() => failed.forEach((query) => query.refetch())}
        />
      )}
      {failed.length === 0 && <ScreenSkeleton />}
    </ScreenFrame>
  )
}
