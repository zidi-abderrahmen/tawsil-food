export const primitives = {
  color: {
    /** Brand orange — shared identity color for both spaces. */
    orange: {
      50: '#FFF7ED', 100: '#FFEDD5', 200: '#FED7AA', 300: '#FDBA74',
      400: '#FB923C', 500: '#F97316', 600: '#EA580C', 700: '#C2410C',
      800: '#9A3412', 900: '#7C2D12', 950: '#431407',
    },
    /** Warm neutral — used across both modes. */
    neutral: {
      0: '#FFFFFF', 50: '#FAF9F7', 100: '#F4F1EC', 200: '#E8E3DB',
      300: '#D6D1C9', 400: '#A8A29E', 500: '#78716C', 600: '#57534E',
      700: '#44403C', 800: '#292524', 900: '#1C1917', 950: '#0C0A09',
    },
    /** Slate — Admin space accent (authoritative, cool). */
    slate: {
      50: '#F8FAFC', 100: '#F1F5F9', 200: '#E2E8F0', 300: '#CBD5E1',
      400: '#94A3B8', 500: '#64748B', 600: '#475569', 700: '#334155',
      800: '#1E293B', 900: '#0F172A', 950: '#020617',
    },
    green: {
      50: '#F0FDF4', 100: '#DCFCE7', 200: '#BBF7D0', 300: '#86EFAC',
      400: '#4ADE80', 500: '#22C55E', 600: '#16A34A', 700: '#15803D',
      800: '#166534', 900: '#14532D',
    },
    amber: {
      50: '#FFFBEB', 100: '#FEF3C7', 200: '#FDE68A', 300: '#FCD34D',
      400: '#FBBF24', 500: '#F59E0B', 600: '#D97706', 700: '#B45309',
      800: '#92400E', 900: '#78350F',
    },
    red: {
      50: '#FEF2F2', 100: '#FEE2E2', 200: '#FECACA', 300: '#FCA5A5',
      400: '#F87171', 500: '#EF4444', 600: '#DC2626', 700: '#B91C1C',
      800: '#991B1B', 900: '#7F1D1D',
    },
    blue: {
      50: '#EFF6FF', 100: '#DBEAFE', 200: '#BFDBFE', 300: '#93C5FD',
      400: '#60A5FA', 500: '#3B82F6', 600: '#2563EB', 700: '#1D4ED8',
      800: '#1E40AF', 900: '#1E3A8A',
    },
  },

  fontFamily: {
    sans: [
      'Inter',
      'system-ui',
      '-apple-system',
      'BlinkMacSystemFont',
      'Segoe UI',
      'Roboto',
      'sans-serif',
    ],
    mono: [
      'JetBrains Mono',
      'ui-monospace',
      'SFMono-Regular',
      'Menlo',
      'Monaco',
      'Consolas',
      'monospace',
    ],
  },

  fontSize: {
    xs:    ['0.75rem',   { lineHeight: '1.4',  letterSpacing: '0' }],
    sm:    ['0.875rem',  { lineHeight: '1.45', letterSpacing: '0' }],
    base:  ['1rem',      { lineHeight: '1.5',  letterSpacing: '0' }],
    lg:    ['1.125rem',  { lineHeight: '1.5',  letterSpacing: '0' }],
    xl:    ['1.375rem',  { lineHeight: '1.35', letterSpacing: '-0.005em' }],
    '2xl': ['1.75rem',   { lineHeight: '1.3',  letterSpacing: '-0.01em' }],
    '3xl': ['2.25rem',   { lineHeight: '1.2',  letterSpacing: '-0.015em' }],
  },

  fontWeight: {
    normal:   '400',
    medium:   '500',
    semibold: '600',
    bold:     '700',
  },

  space: {
    0: '0',    1: '4px',  2: '8px',  3: '12px', 4: '16px',
    5: '20px', 6: '24px', 8: '32px', 10: '40px', 12: '48px', 16: '64px',
  },

  radius: {
    none: '0', sm: '4px', md: '8px', lg: '12px', xl: '16px', full: '9999px',
  },

  /** Elevation is mode-aware: darker, softer shadows in dark mode. */
  shadow: {
    light: {
      xs: '0 1px 2px 0 rgb(28 25 23 / 0.05)',
      sm: '0 1px 3px rgb(28 25 23 / 0.08), 0 1px 2px rgb(28 25 23 / 0.04)',
      md: '0 4px 8px rgb(28 25 23 / 0.08), 0 2px 4px rgb(28 25 23 / 0.04)',
      lg: '0 12px 24px rgb(28 25 23 / 0.10), 0 4px 8px rgb(28 25 23 / 0.06)',
    },
    dark: {
      xs: '0 1px 2px 0 rgb(0 0 0 / 0.30)',
      sm: '0 1px 3px rgb(0 0 0 / 0.40), 0 1px 2px rgb(0 0 0 / 0.20)',
      md: '0 4px 8px rgb(0 0 0 / 0.40), 0 2px 4px rgb(0 0 0 / 0.20)',
      lg: '0 12px 24px rgb(0 0 0 / 0.50), 0 4px 8px rgb(0 0 0 / 0.30)',
    },
  },

  controlHeight: {
    sm: '32px',
    md: '36px',
    lg: '40px',
  },

  transition: {
    fast: '120ms',
    mid:  '200ms',
    slow: '320ms',
  },
} as const;

export type Primitives = typeof primitives;