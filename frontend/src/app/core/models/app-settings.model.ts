export type BrandLogoShape =
  | 'square'
  | 'rounded-sm'
  | 'rounded-md'
  | 'rounded-lg'
  | 'pill'
  | 'circle';

export const BRAND_LOGO_SHAPES: readonly BrandLogoShape[] = [
  'square', 'rounded-sm', 'rounded-md', 'rounded-lg', 'pill', 'circle',
];

export interface AppSettings {
  brandName: string;
  brandLogoUrl: string | null;
  faviconUrl: string | null;
  brandFont: string | null;
  brandFontSize: number | null;
  brandColor: string | null;
  brandLogoSize: number | null;
  brandLogoShape: BrandLogoShape | null;
}

export type AppSettingsRequest = AppSettings;
