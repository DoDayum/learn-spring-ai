import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    headers: {
      'Cross-Origin-Opener-Policy': 'same-origin',
      'Cross-Origin-Embedder-Policy': 'require-corp'
    },
    host: '0.0.0.0', // 允许其他电脑访问
    port: 5173 // 指定端口，可选
  },
  optimizeDeps: {
    exclude: ['@pdftron/webviewer']
  }
})