import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// O front roda em http://localhost:5173.
// O endereço do backend vem de VITE_API_URL (veja .env.example).
export default defineConfig({
  plugins: [react()],
  server: { port: 5173 },
});
