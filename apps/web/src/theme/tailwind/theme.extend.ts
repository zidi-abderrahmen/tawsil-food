import { primitives } from '../tokens/primitives';
import type { ThemeExtension } from '../tokens/types';

const v = (name: string) => `var(${name})`;

/**
 * Tailwind theme extension.
 *
 * Usage in `tailwind.config.ts`:
 *
 *   import type { Config } from 'tailwindcss';
 *   import { themeExtension } from './src/theme/tailwind/theme.extend';
 *
 *   export default {
 *     remove the '-' from the path
 *     content: ['./src/*-*-/*.{ts,tsx,html}'],
 *     theme: { extend: themeExtension },
 *   } satisfies Config;
 */
export const themeExtension: ThemeExtension = {
  colors: {
    /* Brand + role accents exposed as raw scales if truly needed. */
    accent: {
      50:  v('--accent-50'),
      100: v('--accent-100'),
      200: v('--accent-200'),
      300: v('--accent-300'),
      400: v('--accent-400'),
      500: v('--accent-500'),
      600: v('--accent-600'),
      700: v('--accent-700'),
      800: v('--accent-800'),
      900: v('--accent-900'),
    },

    /* Semantic colors — the ONLY palette components should use. */
    surface: {
      page:    v('--surface-page'),
      raised:  v('--surface-raised'),
      sunken:  v('--surface-sunken'),
      overlay: v('--surface-overlay'),
      inverse: v('--surface-inverse'),
    },
    text: {
      primary:    v('--text-primary'),
      secondary:  v('--text-secondary'),
      muted:      v('--text-muted'),
      inverse:    v('--text-inverse'),
      link:       v('--text-link'),
      'on-accent': v('--text-on-accent'),
    },
    interactive: {
      'primary-bg':        v('--interactive-primary-bg'),
      'primary-fg':        v('--interactive-primary-fg'),
      'primary-hover':     v('--interactive-primary-hover'),
      'primary-active':    v('--interactive-primary-active'),
      'primary-subtle-bg': v('--interactive-primary-subtle-bg'),
      'primary-subtle-fg': v('--interactive-primary-subtle-fg'),
      'secondary-bg':      v('--interactive-secondary-bg'),
      'secondary-fg':      v('--interactive-secondary-fg'),
      'secondary-hover':   v('--interactive-secondary-hover'),
      'secondary-border':  v('--interactive-secondary-border'),
      'ghost-hover-bg':    v('--interactive-ghost-hover-bg'),
      'ghost-fg':          v('--interactive-ghost-fg'),
      'disabled-bg':       v('--interactive-disabled-bg'),
      'disabled-fg':       v('--interactive-disabled-fg'),
    },
    feedback: {
      success: {
        bg: v('--feedback-success-bg'), fg: v('--feedback-success-fg'),
        border: v('--feedback-success-border'), icon: v('--feedback-success-icon'),
      },
      warning: {
        bg: v('--feedback-warning-bg'), fg: v('--feedback-warning-fg'),
        border: v('--feedback-warning-border'), icon: v('--feedback-warning-icon'),
      },
      error: {
        bg: v('--feedback-error-bg'), fg: v('--feedback-error-fg'),
        border: v('--feedback-error-border'), icon: v('--feedback-error-icon'),
      },
      info: {
        bg: v('--feedback-info-bg'), fg: v('--feedback-info-fg'),
        border: v('--feedback-info-border'), icon: v('--feedback-info-icon'),
      },
    },
    status: {
      created:   { bg: v('--status-created-bg'),   fg: v('--status-created-fg'),   border: v('--status-created-border'),   icon: v('--status-created-icon') },
      accepted:  { bg: v('--status-accepted-bg'),  fg: v('--status-accepted-fg'),  border: v('--status-accepted-border'),  icon: v('--status-accepted-icon') },
      available: { bg: v('--status-available-bg'), fg: v('--status-available-fg'), border: v('--status-available-border'), icon: v('--status-available-icon') },
      assigned:  { bg: v('--status-assigned-bg'),  fg: v('--status-assigned-fg'),  border: v('--status-assigned-border'),  icon: v('--status-assigned-icon') },
      'picked-up': { bg: v('--status-picked-up-bg'), fg: v('--status-picked-up-fg'), border: v('--status-picked-up-border'), icon: v('--status-picked-up-icon') },
      delivered: { bg: v('--status-delivered-bg'), fg: v('--status-delivered-fg'), border: v('--status-delivered-border'), icon: v('--status-delivered-icon') },
      rejected:  { bg: v('--status-rejected-bg'),  fg: v('--status-rejected-fg'),  border: v('--status-rejected-border'),  icon: v('--status-rejected-icon') },
      cancelled: { bg: v('--status-cancelled-bg'), fg: v('--status-cancelled-fg'), border: v('--status-cancelled-border'), icon: v('--status-cancelled-icon') },
    },
  },

  borderColor: {
    DEFAULT: v('--border-default'),
    subtle:  v('--border-subtle'),
    strong:  v('--border-strong'),
    focus:   v('--border-focus'),
  },

  borderRadius: primitives.radius,
  spacing: primitives.space,

  fontFamily: {
    sans: [...primitives.fontFamily.sans],
    mono: [...primitives.fontFamily.mono],
  },

  fontSize: primitives.fontSize,
  fontWeight: primitives.fontWeight,

  boxShadow: {
    xs:    v('--shadow-xs'),
    sm:    v('--shadow-sm'),
    md:    v('--shadow-md'),
    lg:    v('--shadow-lg'),
    focus: v('--shadow-focus'),
  },

  transitionDuration: primitives.transition,

  height: {
    'control-sm': primitives.controlHeight.sm,
    'control-md': primitives.controlHeight.md,
    'control-lg': primitives.controlHeight.lg,
  },
  minHeight: {
    'control-sm': primitives.controlHeight.sm,
    'control-md': primitives.controlHeight.md,
    'control-lg': primitives.controlHeight.lg,
  },
};