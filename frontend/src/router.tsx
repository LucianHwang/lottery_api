import { createBrowserRouter, Navigate } from 'react-router'
import { RequireMember } from './features/member/RequireMember.tsx'
import { DrawsPage } from './pages/DrawsPage.tsx'
import { ForgotPasswordPage } from './pages/ForgotPasswordPage.tsx'
import { LoginPage } from './pages/LoginPage.tsx'
import { MyNumbersPage } from './pages/MyNumbersPage.tsx'
import { MyResultsPage } from './pages/MyResultsPage.tsx'
import { NumberDetailPage } from './pages/NumberDetailPage.tsx'
import { NumberEditPage } from './pages/NumberEditPage.tsx'
import { NumberNewPage } from './pages/NumberNewPage.tsx'
import { ProfilePage } from './pages/ProfilePage.tsx'
import { ResetPasswordPage } from './pages/ResetPasswordPage.tsx'
import { SettingsPage } from './pages/SettingsPage.tsx'
import { SignupCompletePage } from './pages/SignupCompletePage.tsx'
import { SignupPage } from './pages/SignupPage.tsx'
import { WithdrawalPage } from './pages/WithdrawalPage.tsx'
import { AppLayout } from './shared/ui/AppLayout.tsx'
import { RootLayout } from './shared/ui/RootLayout.tsx'

// 주소와 화면을 연결한다. 전체 화면 목록은 docs/screens.md에 있다.
export const router = createBrowserRouter([
  {
    element: <RootLayout />,
    children: [
      {
        element: <AppLayout />,
        children: [
          { path: '/', element: <Navigate to="/draws" replace /> },
          { path: '/draws', element: <DrawsPage /> },
          {
            element: <RequireMember />,
            children: [
              { path: '/my/numbers', element: <MyNumbersPage /> },
              { path: '/my/results', element: <MyResultsPage /> },
              { path: '/settings', element: <SettingsPage /> },
            ],
          },
          { path: '*', element: <Navigate to="/draws" replace /> },
        ],
      },
      // 로그인이 필요하지만 하단 메뉴가 없는 화면
      {
        element: <RequireMember />,
        children: [
          { path: '/my/numbers/new', element: <NumberNewPage /> },
          { path: '/my/numbers/:lottoNumberId', element: <NumberDetailPage /> },
          { path: '/my/numbers/:lottoNumberId/edit', element: <NumberEditPage /> },
          { path: '/settings/profile', element: <ProfilePage /> },
          { path: '/settings/withdrawal', element: <WithdrawalPage /> },
        ],
      },
      { path: '/login', element: <LoginPage /> },
      { path: '/forgot-password', element: <ForgotPasswordPage /> },
      { path: '/reset-password', element: <ResetPasswordPage /> },
      { path: '/signup', element: <SignupPage /> },
      { path: '/signup/complete', element: <SignupCompletePage /> },
    ],
  },
])
