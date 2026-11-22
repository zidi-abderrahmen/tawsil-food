import * as React from 'react';
import {
  useCallback,
  useEffect,
  useMemo,
  useState,
} from 'react';
import type {
  ResolvedMode,
  ThemeContextValue,
  ThemeMode,
  ThemeSpace,
} from '../tokens/types';
import { createTheme } from '../themes/factory';
import { ThemeContext } from './context';

const DEFAULT_STORAGE_KEY = 'tawsilfood-theme-mode';

export interface ThemeProviderProps {
  children: React.ReactNode;
  /** Persisted mode on first visit. Default `'system'`. */
  defaultMode?: ThemeMode;
  /** Active application space. Default `'restaurant'`. */
  defaultSpace?: ThemeSpace;
  /** Override localStorage key. */
  storageKey?: string;
  /** Restrict the modes a user can cycle through. */
  enabledModes?: readonly ThemeMode[];
}

function readStoredMode(key: string): ThemeMode | null {
  if (typeof window === 'undefined') return null;
  try {
    const raw = window.localStorage.getItem(key);
    if (raw === 'light' || raw === 'dark' || raw === 'system') return raw;
  } catch {
    /* localStorage may throw (private mode, quota) — non-fatal. */
  }
  return null;
}

function getSystemMode(): ResolvedMode {
  if (typeof window === 'undefined' || !window.matchMedia) return 'light';
  return window.matchMedia('(prefers-color-scheme: dark)').matches
    ? 'dark'
    : 'light';
}

export function ThemeProvider({
  children,
  defaultMode = 'system',
  defaultSpace = 'restaurant',
  storageKey = DEFAULT_STORAGE_KEY,
  enabledModes = ['light', 'dark', 'system'],
}: ThemeProviderProps): React.ReactElement {
  const [mode, setModeState] = useState<ThemeMode>(
    () => readStoredMode(storageKey) ?? defaultMode,
  );
  const [space, setSpaceState] = useState<ThemeSpace>(defaultSpace);
  const [systemMode, setSystemMode] = useState<ResolvedMode>(getSystemMode);

  /* Follow OS preference while the user is in `system` mode. */
  useEffect(() => {
    if (typeof window === 'undefined' || !window.matchMedia) return;
    const mql = window.matchMedia('(prefers-color-scheme: dark)');
    const onChange = (e: MediaQueryListEvent) =>
      setSystemMode(e.matches ? 'dark' : 'light');
    mql.addEventListener('change', onChange);
    return () => mql.removeEventListener('change', onChange);
  }, []);

  const resolvedMode: ResolvedMode =
    mode === 'system' ? systemMode : mode;

  /* Apply state to the DOM — this is what drives the CSS cascade. */
  useEffect(() => {
    if (typeof document === 'undefined') return;
    const root = document.documentElement;
    root.setAttribute('data-theme', resolvedMode);
    root.setAttribute('data-space', space);
    /* Native form controls & scrollbars follow the resolved mode. */
    root.style.colorScheme = resolvedMode;
  }, [resolvedMode, space]);

  const setMode = useCallback(
    (next: ThemeMode) => {
      if (!enabledModes.includes(next)) return;
      setModeState(next);
      try {
        if (typeof window !== 'undefined') {
          window.localStorage.setItem(storageKey, next);
        }
      } catch {
        /* Storage unavailable — session-only mode change. */
      }
    },
    [enabledModes, storageKey],
  );

  const setSpace = useCallback((next: ThemeSpace) => {
    setSpaceState(next);
  }, []);

  const toggleMode = useCallback(() => {
    const order: ThemeMode[] = ['light', 'dark', 'system'];
    const enabled = order.filter((m) => enabledModes.includes(m));
    if (enabled.length === 0) return;
    const currentIdx = enabled.indexOf(mode);
    const next = enabled[(currentIdx + 1) % enabled.length] ?? enabled[0];
    setMode(next);
  }, [mode, enabledModes, setMode]);

  /* JS-side resolved tokens (for charts, canvas, mobile parity…). */
  const tokens = useMemo(
    () => createTheme(resolvedMode, space),
    [resolvedMode, space],
  );

  const value = useMemo<ThemeContextValue>(
    () => ({ mode, resolvedMode, space, tokens, setMode, setSpace, toggleMode }),
    [mode, resolvedMode, space, tokens, setMode, setSpace, toggleMode],
  );

  return (
    <ThemeContext.Provider value={value}>{children}</ThemeContext.Provider>
  );
}