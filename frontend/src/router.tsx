import { createBrowserRouter } from 'react-router'
import { HomePage } from './pages/HomePage.tsx'

// 주소와 화면을 연결한다. 전체 화면 목록은 docs/screens.md에 있다.
export const router = createBrowserRouter([{ path: '/', element: <HomePage /> }])
