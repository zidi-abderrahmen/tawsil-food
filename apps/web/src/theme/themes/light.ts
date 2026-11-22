import { primitives } from '../tokens/primitives';
import type {
  AccentPalette,
  ResolvedSemanticTokens,
  ThemeSpace,
} from '../tokens/types';

/** Role → accent palette mapping (single source of truth). */
export function getAccentPalette(space: ThemeSpace): AccentPalette {
  const c = primitives.color;
  return space === 'admin'
    ? {
        50: c.slate[50], 100: c.slate[100], 200: c.slate[200],
        300: c.slate[300], 400: c.slate[400], 500: c.slate[500],
        600: c.slate[600], 700: c.slate[700], 800: c.slate[800],
        900: c.slate[900],
      }
    : {
        50: c.orange[50], 100: c.orange[100], 200: c.orange[200],
        300: c.orange[300], 400: c.orange[400], 500: c.orange[500],
        600: c.orange[600], 700: c.orange[700], 800: c.orange[800],
        900: c.orange[900],
      };
}

export function buildLightTokens(accent: AccentPalette): ResolvedSemanticTokens {
  const c = primitives.color;
  const n = c.neutral;

  return {
    surface: {
      page: n[50],
      raised: n[0],
      sunken: n[100],
      overlay: n[0],
      inverse: n[900],
    },
    text: {
      primary: n[900],
      secondary: n[600],
      muted: n[500],
      inverse: n[0],
      link: accent[600],
      onAccent: n[0],
    },
    border: {
      subtle: n[200],
      default: n[300],
      strong: n[400],
      focus: accent[500],
    },
    interactive: {
      primaryBg: accent[600],
      primaryFg: n[0],
      primaryHover: accent[700],
      primaryActive: accent[800],
      primarySubtleBg: accent[50],
      primarySubtleFg: accent[700],
      secondaryBg: n[0],
      secondaryFg: n[900],
      secondaryHover: n[100],
      secondaryBorder: n[300],
      ghostHoverBg: n[100],
      ghostFg: n[700],
      disabledBg: n[100],
      disabledFg: n[400],
    },
    feedback: {
      success: { bg: c.green[50], fg: c.green[700], border: c.green[200], icon: c.green[600] },
      warning: { bg: c.amber[50], fg: c.amber[700], border: c.amber[200], icon: c.amber[600] },
      error:   { bg: c.red[50],   fg: c.red[700],   border: c.red[200],   icon: c.red[600]   },
      info:    { bg: c.blue[50],  fg: c.blue[700],  border: c.blue[200],  icon: c.blue[600]  },
    },
    status: {
      created:   { bg: c.blue[50],   fg: c.blue[700],  border: c.blue[200],  icon: c.blue[600]  },
      accepted:  { bg: c.blue[100],  fg: c.blue[700],  border: c.blue[200],  icon: c.blue[600]  },
      available: { bg: c.amber[50],  fg: c.amber[700], border: c.amber[200], icon: c.amber[600] },
      assigned:  { bg: c.blue[50],   fg: c.blue[700],  border: c.blue[200],  icon: c.blue[600]  },
      pickedUp:  { bg: c.blue[100],  fg: c.blue[700],  border: c.blue[200],  icon: c.blue[600]  },
      delivered: { bg: c.green[50],  fg: c.green[700], border: c.green[200], icon: c.green[600] },
      rejected:  { bg: c.red[50],    fg: c.red[700],   border: c.red[200],   icon: c.red[600]   },
      cancelled: { bg: n[100],       fg: n[600],       border: n[200],       icon: n[400]       },
    },
    shadow: {
      xs: primitives.shadow.light.xs,
      sm: primitives.shadow.light.sm,
      md: primitives.shadow.light.md,
      lg: primitives.shadow.light.lg,
      focus: `0 0 0 3px ${rgba(accent[500], 0.35)}`,
    },
  };
}

/** Local helper — converts `#RRGGBB` to `rgba(...)`. */
function rgba(hex: string, alpha: number): string {
  const h = hex.replace('#', '');
  const r = parseInt(h.slice(0, 2), 16);
  const g = parseInt(h.slice(2, 4), 16);
  const b = parseInt(h.slice(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

export function createLightTheme(space: ThemeSpace): ResolvedSemanticTokens {
  return buildLightTokens(getAccentPalette(space));
}