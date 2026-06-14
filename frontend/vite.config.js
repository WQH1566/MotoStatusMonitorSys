import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        configure: (proxy) => {
          proxy.on('proxyReq', (proxyReq, req) => {
            if (!req.headers['content-length']) {
              const bodyData = req.body
              if (bodyData) {
                const data = typeof bodyData === 'string' ? bodyData : JSON.stringify(bodyData)
                proxyReq.setHeader('Content-Length', Buffer.byteLength(data))
              }
            }
          })
        }
      }
    }
  },
  optimizeDeps: {
    exclude: []
  }
})
