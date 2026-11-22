import type { Config } from 'tailwindcss';
import { themeExtension } from './src/theme/tailwind/theme.extend';

export default {
  content: ['./src/**/*.{ts,tsx,html}'],
  theme: { extend: { ...themeExtension } },
  darkMode: ['selector', '[data-theme="dark"]'],
} satisfies Config;