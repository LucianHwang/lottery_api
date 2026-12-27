import { createBrowserRouter, Navigate } from 'react-router'
import { RequireMember } from './features/member/RequireMember.tsx'
import { ComingSoonPage } from './pages/ComingSoonPage.tsx'
import { DrawsPage } from './pages/DrawsPage.tsx'
import { LoginPage } from './pages/LoginPage.tsx'
import { SettingsPage } from './pages/SettingsPage.tsx'
import { SignupCompletePage } from './pages/SignupCompletePage.tsx'
import { SignupPage } from './pages/SignupPage.tsx'
import { AppLayout } from './shared/ui/AppLayout.tsx'

// 주소와 화면을 연결한다. 전체 화면 목록은 docs/screens.md에 있다.
export const router = createBrowserRouter([
  {
    element: <AppLayout />,
    children: [
      { path: '/', element: <Navigate to="/draws" replace /> },
      { path: '/draws', element: <DrawsPage /> },
      {
        element: <RequireMember />,
        children: [
          { path: '/my/numbers', element: <ComingSoonPage name="내 번호" /> },
          { path: '/my/results', element: <ComingSoonPage name="내 당첨 결과" /> },
          { path: '/settings', element: <SettingsPage /> },
        ],
      },
      { path: '*', element: <Navigate to="/draws" replace /> },
    ],
  },
  { path: '/login', element: <LoginPage /> },
  { path: '/signup', element: <SignupPage /> },
  { path: '/signup/complete', element: <SignupCompletePage /> },
])
