import { Link } from 'react-router'
import { useSession } from '../shared/auth/session.ts'
import { LottoBalls } from '../shared/ui/LottoBalls.tsx'

// 저장한 번호가 어떻게 확인되는지 보여주는 예시. 당첨번호는 실제 1254회 결과다.
const EXAMPLE = { numbers: [24, 33, 36, 39, 41, 43], bonusNumber: 23, mine: [7, 18, 24, 33, 41, 45], matched: [24, 33, 41] }

/** 로그인하지 않은 사람이 처음 보는 소개 화면 */
export function LandingPage() {
  const session = useSession()

  return (
    <div className="mx-auto flex min-h-dvh max-w-[480px] flex-col bg-white pt-[env(safe-area-inset-top)]">
      <title>LottoMate</title>
      <header className="px-5 pt-6 text-xl font-bold text-brand">LottoMate</header>
      <main className="flex flex-1 flex-col pt-7">
        <div className="px-5">
          <h1 className="text-[28px] leading-[1.3] font-bold">
            번호를 저장해 두면 <br />
            매주 당첨을 확인해 드려요
          </h1>
          <p className="mt-2 text-sub">
            토요일 추첨이 끝나면 내 번호가 몇 등인지, 당첨금은 얼마인지 바로 볼 수 있어요.
          </p>
        </div>
        <section aria-label="당첨 확인 예시" className="mt-6 flex flex-col gap-5 bg-band px-5 py-5">
          <div>
            <p className="mb-2.5 text-[15px] text-sub">1254회 당첨번호</p>
            <LottoBalls numbers={EXAMPLE.numbers} bonusNumber={EXAMPLE.bonusNumber} size="large" />
          </div>
          <div>
            <p className="mb-2.5 flex items-baseline justify-between gap-3">
              <span className="text-[15px] text-sub">저장한 번호 예시</span>
              <span className="text-[17px] font-bold text-brand">5등 5,000원</span>
            </p>
            <LottoBalls numbers={EXAMPLE.mine} matchedNumbers={EXAMPLE.matched} size="large" />
          </div>
        </section>
        <div className="mt-auto flex flex-col gap-2.5 px-5 pt-5 pb-[calc(12px+env(safe-area-inset-bottom))]">
          {/* 로그인하지 않았으면 로그인 화면을 거쳐 번호 추가로 돌아온다. */}
          <Link
            to="/my/numbers/new"
            className="flex h-[52px] items-center justify-center rounded-xl bg-brand text-[17px] font-semibold text-white"
          >
            내 번호 저장하기
          </Link>
          <Link
            to="/draws"
            className="flex h-[52px] items-center justify-center rounded-xl border border-outline text-[17px] font-semibold"
          >
            당첨번호 보기
          </Link>
          {!session && (
            <nav aria-label="계정" className="flex justify-center gap-2 text-[15px] font-medium text-sub">
              <Link to="/login" className="flex h-11 items-center px-4">
                로그인
              </Link>
              <Link to="/signup" className="flex h-11 items-center px-4">
                회원가입
              </Link>
            </nav>
          )}
        </div>
      </main>
    </div>
  )
}
