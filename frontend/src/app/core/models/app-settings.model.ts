export interface AppSettings {
  brandName: string;
  brandLogoUrl: string | null;
  faviconUrl: string | null;
}

export type AppSettingsRequest = AppSettings;
