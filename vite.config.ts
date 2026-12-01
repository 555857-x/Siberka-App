import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// base './' supaya build bisa dibuka dari GitHub Pages / folder mana pun
export default defineConfig({
  plugins: [react()],
  base: './',
})
