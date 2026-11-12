import { defineConfig } from 'vite'
import react, { reactCompilerPreset } from '@vitejs/plugin-react'
import babel from '@rolldown/plugin-babel'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), babel({ presets: [reactCompilerPreset()] })],
  server: {
    port: Number(process.env.PORT) || 5173,
    strictPort: true,
    proxy: Object.fromEntries(
      ['/auth', '/users', '/zones', '/meters', '/usage', '/alerts', '/api', '/admin'].map(
        (path) => [path, process.env.API_PROXY_TARGET || 'http://localhost:8080'],
      ),
    ),
  },
})
