import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Dev: Vite serves 5173 and proxies /api to the Spring Boot server on 8080.
// Build: emit static assets straight into the server jar so one process serves both.
export default defineConfig({
  base: './',
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: '../server/src/main/resources/static',
    emptyOutDir: true
  }
})
