import type { ResolvedMode, ResolvedSemanticTokens, ThemeSpace } from '../tokens/types';
import { createLightTheme } from './light';
import { createDarkTheme } from './dark';

/**
 * Returns the fully resolved semantic tokens for a given mode + space.
 * Useful for non-CSS contexts (chart palettes, canvas rendering,
 * mobile parity, tests).
 *
 * UI rendering does NOT depend on this — visual resolution happens in
 * `tokens.css` via `data-theme` / `data-space` attributes set by the
 * ThemeProvider.
 */
export function createTheme(mode: ResolvedMode, space: ThemeSpace): ResolvedSemanticTokens {
  return mode === 'dark' ? createDarkTheme(space) : createLightTheme(space);
}