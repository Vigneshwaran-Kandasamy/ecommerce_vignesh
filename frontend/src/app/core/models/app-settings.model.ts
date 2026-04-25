export interface AppSettings {
  brandName: string;
  brandLogoUrl: string | null;
  faviconUrl: string | null;
  brandFont: string | null;
  brandFontSize: number | null;
  brandColor: string | null;
  brandLogoSize: number | null;
}

export type AppSettingsRequest = AppSettings;
