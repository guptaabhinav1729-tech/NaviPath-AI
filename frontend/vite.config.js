import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    host: 'localhost',
    port: 5174,
    strictPort: true,
    proxy: {
      '/api': {
        target: 'http://localhost:9091',
        changeOrigin: true,
      },
      '/actuator/health': {
        target: 'http://localhost:9091',
        changeOrigin: true,
      },
    },
  },
  preview: {
    host: 'localhost',
    port: 4174,
    strictPort: true,
  },
});
