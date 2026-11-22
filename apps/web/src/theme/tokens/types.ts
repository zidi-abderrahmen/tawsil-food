import type { Primitives } from './primitives';

/* ---------- Enumerations ---------- */

export type ThemeMode = 'light' | 'dark' | 'system';
export type ResolvedMode = 'light' | 'dark';
export type ThemeSpace = 'admin' | 'restaurant';

/* ---------- Accent palette (shared shape) ---------- */

export interface AccentPalette {
  50: string; 100: string; 200: string; 300: string; 400: string;
  500: string; 600: string; 700: string; 800: string; 900: string;
}

/* ---------- Resolved semantic tokens ---------- */

export interface FeedbackResolved {
  bg: string;
  fg: string;
  border: string;
  icon: string;
}

export type StatusResolved = FeedbackResolved;

export interface ResolvedShadowTokens {
  xs: string;
  sm: string;
  md: string;
  lg: string;
  /** Focus ring shadow — already includes the accent color. */
  focus: string;
}

export interface ResolvedSemanticTokens {
  surface: {
    page: string;
    raised: string;
    sunken: string;
    overlay: string;
    inverse: string;
  };
  text: {
    primary: string;
    secondary: string;
    muted: string;
    inverse: string;
    link: string;
    onAccent: string;
  };
  border: {
    subtle: string;
    default: string;
    strong: string;
    focus: string;
  };
  interactive: {
    primaryBg: string;
    primaryFg: string;
    primaryHover: string;
    primaryActive: string;
    primarySubtleBg: string;
    primarySubtleFg: string;
    secondaryBg: string;
    secondaryFg: string;
    secondaryHover: string;
    secondaryBorder: string;
    ghostHoverBg: string;
    ghostFg: string;
    disabledBg: string;
    disabledFg: string;
  };
  feedback: {
    success: FeedbackResolved;
    warning: FeedbackResolved;
    error: FeedbackResolved;
    info: FeedbackResolved;
  };
  status: {
    created: StatusResolved;
    accepted: StatusResolved;
    available: StatusResolved;
    assigned: StatusResolved;
    pickedUp: StatusResolved;
    delivered: StatusResolved;
    rejected: StatusResolved;
    cancelled: StatusResolved;
  };
  shadow: ResolvedShadowTokens;
}

/* ---------- Public context contract ---------- */

export interface ThemeContextValue {
  /** Current requested mode (persisted). */
  mode: ThemeMode;
  /** Effective mode after `system` resolution. */
  resolvedMode: ResolvedMode;
  /** Active application space (drives accent). */
  space: ThemeSpace;
  /** Fully resolved semantic tokens for JS-side use (charts, canvas…). */
  tokens: ResolvedSemanticTokens;
  setMode: (mode: ThemeMode) => void;
  setSpace: (space: ThemeSpace) => void;
  /** Cycles light → dark → system (skipping disabled modes). */
  toggleMode: () => void;
}

/* ---------- Tailwind config typing ---------- */

export interface ThemeExtension {
  colors: Record<string, unknown>;
  borderColor: Record<string, unknown>;
  borderRadius: Primitives['radius'];
  spacing: Primitives['space'];
  fontFamily: Primitives['fontFamily'];
  fontSize: Primitives['fontSize'];
  fontWeight: Primitives['fontWeight'];
  boxShadow: Record<string, string>;
  transitionDuration: Primitives['transition'];
  height: Record<string, string>;
  minHeight: Record<string, string>;
}