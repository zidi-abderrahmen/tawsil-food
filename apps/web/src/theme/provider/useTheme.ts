import { useContext } from 'react';
import type { ResolvedSemanticTokens, ThemeContextValue } from '../tokens/types';
import { ThemeContext } from './context';

/** Full theme controller + resolved tokens. */
export function useTheme(): ThemeContextValue {
  const ctx = useContext(ThemeContext);
  if (!ctx) {
    throw new Error(
      '[TawsilFood] `useTheme` must be used inside a <ThemeProvider>. ' +
        'Wrap your app root with <ThemeProvider defaultSpace="admin|restaurant">.',
    );
  }
  return ctx;
}

/** Just the resolved semantic tokens (for chart colors, inline styles…). */
export function useThemeTokens(): ResolvedSemanticTokens {
  return useTheme().tokens;
}

/** Convenience flag. */
export function useIsDark(): boolean {
  return useTheme().resolvedMode === 'dark';
}