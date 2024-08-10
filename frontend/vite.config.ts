import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
 
export default defineConfig({
  plugins: [react()],
  // sockjs-client uses `global` which Webpack polyfills but Vite doesn't
  define: {
    global: 'globalThis',
  },
  server: {
    port: 3000,
  },
})