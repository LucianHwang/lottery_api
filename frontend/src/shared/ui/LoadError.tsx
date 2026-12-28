import { ApiError } from '../api/client.ts'
import { Message } from './Message.tsx'
import { OutlineButton } from './OutlineButton.tsx'

type Props = {
  title: string
  error: Error | null
  onRetry: () => unknown
  heading?: 'h1' | 'h2'
}

/** 정보를 받지 못했을 때의 안내. 서버가 오류로 답했으면 사용자의 인터넷 문제가 아니므로 문구를 나눈다. */
export function LoadError({ title, error, onRetry, heading }: Props) {
  return (
    <Message
      heading={heading}
      title={title}
      description={
        error instanceof ApiError
          ? '서비스에 문제가 생겼어요. 잠시 후 다시 시도해 주세요.'
          : '인터넷 연결을 확인하고 다시 시도해 주세요.'
      }
    >
      <OutlineButton onClick={() => onRetry()}>다시 시도</OutlineButton>
    </Message>
  )
}
