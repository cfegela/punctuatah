import { defineConfig } from 'vite';
import preact from '@preact/preset-vite';

export default defineConfig({
  plugins: [preact()],
  build: { outDir: 'dist', emptyOutDir: true },
  // `npm run dev` serves the UI; run `npm run dev:worker` alongside it for the /api routes.
  server: { proxy: { '/api': 'http://localhost:8787' } },
});
