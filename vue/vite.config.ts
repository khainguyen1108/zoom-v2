import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    host: true,
    port: 3000,
    proxy: {
      '/api/v1/auth': {
        target: 'http://192.168.10.69:8081',
        changeOrigin: true,
        secure: false,
      },
      '/api/v1/meetings': {
        target: 'http://192.168.10.69:8082',
        changeOrigin: true,
        secure: false,
      },
    },
  },
})
