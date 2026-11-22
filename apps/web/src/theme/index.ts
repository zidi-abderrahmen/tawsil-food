/**
 * TawsilFood — Global theme architecture.
 *
 * Components consume **semantic** tokens only (`bg-surface-page`,
 * `text-status-delivered-fg`, …). Primitives are intentionally NOT
 * exported to enforce this contract.
 *
 * Usage:
 *   // app entry
 *   import '@/theme/css/tokens.css';
 *   import '@/theme/css/utilities.css';
 *   import { ThemeProvider } from '@/theme';
 *
 *   <ThemeProvider defaultSpace="admin">{children}</ThemeProvider>
 *
 *   // any component
 *   import { useTheme } from '@/theme';
 *   const { resolvedMode, toggleMode } = useTheme();
 */

/* Types */
export type {
  ThemeMode,
  ResolvedMode,
  ThemeSpace,
  ThemeContextValue,
  ResolvedSemanticTokens,
  FeedbackResolved,
  StatusResolved,
  ResolvedShadowTokens,
  AccentPalette,
  ThemeExtension,
} from './tokens/types';

/* Theme factories */
export { createTheme } from './themes/factory';
export { createLightTheme } from './themes/light';
export { createDarkTheme } from './themes/dark';

/* React provider + hooks */
export {
  ThemeProvider,
  ThemeContext,
  useTheme,
  useThemeTokens,
  useIsDark,
} from './provider';
export type { ThemeProviderProps } from './provider';

/* Tailwind integration */
export { themeExtension } from './tailwind';