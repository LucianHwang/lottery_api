import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // 백엔드 CORS가 이 주소만 허용하므로 다른 포트로 바뀌지 않게 고정한다.
    port: 5173,
    strictPort: true,
  },
})
