import { createContext } from 'react';
import type { ThemeContextValue } from '../tokens/types';

/**
 * Isolated in its own module to avoid circular imports between
 * `ThemeProvider` and `useTheme`.
 */
export const ThemeContext = createContext<ThemeContextValue | null>(null);