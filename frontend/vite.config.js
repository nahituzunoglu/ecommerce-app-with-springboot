import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Spring CORS ayarında izin verdiğimiz port: 5173
export default defineConfig({
  plugins: [react()],
  server: { port: 5173 },
});
