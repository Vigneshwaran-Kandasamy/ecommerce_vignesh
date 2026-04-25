/**
 * Curated catalog of fonts selectable for the brand identity.
 * `system` fonts ship with the OS; `google` fonts are loaded on demand.
 */
export interface FontOption {
  readonly name: string;
  readonly source: 'system' | 'google';
  readonly stack: string;
}

const SYSTEM_FALLBACK = `system-ui, -apple-system, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif`;

export const FONT_CATALOG: readonly FontOption[] = [
  { name: 'System default',  source: 'system', stack: SYSTEM_FALLBACK },
  { name: 'Arial',           source: 'system', stack: `Arial, ${SYSTEM_FALLBACK}` },
  { name: 'Georgia',         source: 'system', stack: `Georgia, "Times New Roman", serif` },
  { name: 'Times New Roman', source: 'system', stack: `"Times New Roman", Times, serif` },
  { name: 'Courier New',     source: 'system', stack: `"Courier New", Courier, monospace` },
  { name: 'Verdana',         source: 'system', stack: `Verdana, Geneva, sans-serif` },
  { name: 'Tahoma',          source: 'system', stack: `Tahoma, Geneva, sans-serif` },
  { name: 'Trebuchet MS',    source: 'system', stack: `"Trebuchet MS", sans-serif` },

  { name: 'Roboto',          source: 'google', stack: `"Roboto", ${SYSTEM_FALLBACK}` },
  { name: 'Roboto Slab',     source: 'google', stack: `"Roboto Slab", Georgia, serif` },
  { name: 'Roboto Mono',     source: 'google', stack: `"Roboto Mono", "Courier New", monospace` },
  { name: 'Inter',           source: 'google', stack: `"Inter", ${SYSTEM_FALLBACK}` },
  { name: 'Open Sans',       source: 'google', stack: `"Open Sans", ${SYSTEM_FALLBACK}` },
  { name: 'Lato',            source: 'google', stack: `"Lato", ${SYSTEM_FALLBACK}` },
  { name: 'Montserrat',      source: 'google', stack: `"Montserrat", ${SYSTEM_FALLBACK}` },
  { name: 'Poppins',         source: 'google', stack: `"Poppins", ${SYSTEM_FALLBACK}` },
  { name: 'Raleway',         source: 'google', stack: `"Raleway", ${SYSTEM_FALLBACK}` },
  { name: 'Nunito',          source: 'google', stack: `"Nunito", ${SYSTEM_FALLBACK}` },
  { name: 'Nunito Sans',     source: 'google', stack: `"Nunito Sans", ${SYSTEM_FALLBACK}` },
  { name: 'Source Sans 3',   source: 'google', stack: `"Source Sans 3", ${SYSTEM_FALLBACK}` },
  { name: 'Source Serif 4',  source: 'google', stack: `"Source Serif 4", Georgia, serif` },
  { name: 'Merriweather',    source: 'google', stack: `"Merriweather", Georgia, serif` },
  { name: 'Playfair Display',source: 'google', stack: `"Playfair Display", Georgia, serif` },
  { name: 'Lora',            source: 'google', stack: `"Lora", Georgia, serif` },
  { name: 'PT Serif',        source: 'google', stack: `"PT Serif", Georgia, serif` },
  { name: 'PT Sans',         source: 'google', stack: `"PT Sans", ${SYSTEM_FALLBACK}` },
  { name: 'Oswald',          source: 'google', stack: `"Oswald", ${SYSTEM_FALLBACK}` },
  { name: 'Bebas Neue',      source: 'google', stack: `"Bebas Neue", Impact, sans-serif` },
  { name: 'Quicksand',       source: 'google', stack: `"Quicksand", ${SYSTEM_FALLBACK}` },
  { name: 'Work Sans',       source: 'google', stack: `"Work Sans", ${SYSTEM_FALLBACK}` },
  { name: 'Rubik',           source: 'google', stack: `"Rubik", ${SYSTEM_FALLBACK}` },
  { name: 'DM Sans',         source: 'google', stack: `"DM Sans", ${SYSTEM_FALLBACK}` },
  { name: 'DM Serif Display',source: 'google', stack: `"DM Serif Display", Georgia, serif` },
  { name: 'Fira Sans',       source: 'google', stack: `"Fira Sans", ${SYSTEM_FALLBACK}` },
  { name: 'Fira Code',       source: 'google', stack: `"Fira Code", "Courier New", monospace` },
  { name: 'JetBrains Mono',  source: 'google', stack: `"JetBrains Mono", "Courier New", monospace` },
  { name: 'Space Grotesk',   source: 'google', stack: `"Space Grotesk", ${SYSTEM_FALLBACK}` },
  { name: 'Manrope',         source: 'google', stack: `"Manrope", ${SYSTEM_FALLBACK}` },
  { name: 'Karla',           source: 'google', stack: `"Karla", ${SYSTEM_FALLBACK}` },
  { name: 'Comfortaa',       source: 'google', stack: `"Comfortaa", ${SYSTEM_FALLBACK}` },
  { name: 'Pacifico',        source: 'google', stack: `"Pacifico", cursive` },
  { name: 'Dancing Script',  source: 'google', stack: `"Dancing Script", cursive` },
  { name: 'Caveat',          source: 'google', stack: `"Caveat", cursive` },
  { name: 'Shadows Into Light', source: 'google', stack: `"Shadows Into Light", cursive` },
];

export function findFont(name: string | null | undefined): FontOption | undefined {
  if (!name) return undefined;
  const needle = name.trim().toLowerCase();
  return FONT_CATALOG.find((f) => f.name.toLowerCase() === needle);
}

export function fontStackFor(name: string | null | undefined): string {
  return findFont(name)?.stack ?? SYSTEM_FALLBACK;
}

/**
 * Inject a Google Fonts <link> tag for the given family if it isn't already
 * present. No-op for system fonts or unknown names.
 */
export function ensureGoogleFontLoaded(doc: Document, name: string | null | undefined): void {
  const font = findFont(name);
  if (!font || font.source !== 'google') return;
  const id = 'gf-' + font.name.replace(/\s+/g, '-').toLowerCase();
  if (doc.getElementById(id)) return;
  const link = doc.createElement('link');
  link.id = id;
  link.rel = 'stylesheet';
  const family = font.name.replace(/ /g, '+');
  link.href = `https://fonts.googleapis.com/css2?family=${family}:wght@400;600;700&display=swap`;
  doc.head.appendChild(link);
}
