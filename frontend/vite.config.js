import { defineConfig } from "vite"
import react from "@vitejs/plugin-react"
import tailwindcss from "@tailwindcss/vite"

// The frontend calls "/api/..." and Vite forwards it to the Java backend,
// so there are no CORS or "localhost vs 127.0.0.1" problems.
// Different backend port? Change it here (and set SMAYA_PORT for the backend).
const BACKEND = "http://127.0.0.1:8080"

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    open: true,
    proxy: {
      "/api": { target: BACKEND, changeOrigin: true },
    },
  },
})
