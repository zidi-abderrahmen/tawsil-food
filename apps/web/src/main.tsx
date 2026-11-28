import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import '@/theme/css/tokens.css'
import '@/theme/css/utilities.css'
import App from './App.tsx'
import { ThemeProvider } from '@/theme'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <ThemeProvider defaultSpace="restaurant">
      <App />
    </ThemeProvider>
  </StrictMode>,
)
