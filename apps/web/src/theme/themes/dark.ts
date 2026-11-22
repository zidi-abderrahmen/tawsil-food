import { primitives } from '../tokens/primitives';
import type { AccentPalette, ResolvedSemanticTokens, ThemeSpace } from '../tokens/types';
import { getAccentPalette } from './light';

function rgba(hex: string, alpha: number): string {
  const h = hex.replace('#', '');
  const r = parseInt(h.slice(0, 2), 16);
  const g = parseInt(h.slice(2, 4), 16);
  const b = parseInt(h.slice(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

export function buildDarkTokens(accent: AccentPalette): ResolvedSemanticTokens {
  const c = primitives.color;
  const n = c.neutral;

  return {
    surface: {
      page: n[900],
      raised: n[800],
      sunken: n[950],
      overlay: n[800],
      inverse: n[50],
    },
    text: {
      primary: n[50],
      secondary: n[400],
      muted: n[500],
      inverse: n[900],
      link: accent[400],
      onAccent: n[950],
    },
    border: {
      subtle: n[800],
      default: n[700],
      strong: n[600],
      focus: accent[400],
    },
    interactive: {
      primaryBg: accent[500],
      primaryFg: n[950],
      primaryHover: accent[400],
      primaryActive: accent[600],
      primarySubtleBg: rgba(accent[500], 0.15),
      primarySubtleFg: accent[300],
      secondaryBg: n[800],
      secondaryFg: n[50],
      secondaryHover: n[700],
      secondaryBorder: n[700],
      ghostHoverBg: n[800],
      ghostFg: n[300],
      disabledBg: n[800],
      disabledFg: n[600],
    },
    feedback: {
      success: {
        bg: rgba(c.green[500], 0.15), fg: c.green[300],
        border: rgba(c.green[500], 0.30), icon: c.green[400],
      },
      warning: {
        bg: rgba(c.amber[500], 0.15), fg: c.amber[300],
        border: rgba(c.amber[500], 0.30), icon: c.amber[400],
      },
      error: {
        bg: rgba(c.red[500], 0.15), fg: c.red[300],
        border: rgba(c.red[500], 0.30), icon: c.red[400],
      },
      info: {
        bg: rgba(c.blue[500], 0.15), fg: c.blue[300],
        border: rgba(c.blue[500], 0.30), icon: c.blue[400],
      },
    },
    status: {
      created: {
        bg: rgba(c.blue[500], 0.15), fg: c.blue[300],
        border: rgba(c.blue[500], 0.30), icon: c.blue[400],
      },
      accepted: {
        bg: rgba(c.blue[500], 0.22), fg: c.blue[200],
        border: rgba(c.blue[400], 0.35), icon: c.blue[300],
      },
      available: {
        bg: rgba(c.amber[500], 0.15), fg: c.amber[300],
        border: rgba(c.amber[500], 0.30), icon: c.amber[400],
      },
      assigned: {
        bg: rgba(c.blue[500], 0.15), fg: c.blue[300],
        border: rgba(c.blue[500], 0.30), icon: c.blue[400],
      },
      pickedUp: {
        bg: rgba(c.blue[500], 0.22), fg: c.blue[200],
        border: rgba(c.blue[400], 0.35), icon: c.blue[300],
      },
      delivered: {
        bg: rgba(c.green[500], 0.15), fg: c.green[300],
        border: rgba(c.green[500], 0.30), icon: c.green[400],
      },
      rejected: {
        bg: rgba(c.red[500], 0.15), fg: c.red[300],
        border: rgba(c.red[500], 0.30), icon: c.red[400],
      },
      cancelled: {
        bg: n[800], fg: n[400], border: n[700], icon: n[500],
      },
    },
    shadow: {
      xs: primitives.shadow.dark.xs,
      sm: primitives.shadow.dark.sm,
      md: primitives.shadow.dark.md,
      lg: primitives.shadow.dark.lg,
      focus: `0 0 0 3px ${rgba(accent[400], 0.45)}`,
    },
  };
}

export function createDarkTheme(space: ThemeSpace): ResolvedSemanticTokens {
  return buildDarkTokens(getAccentPalette(space));
}