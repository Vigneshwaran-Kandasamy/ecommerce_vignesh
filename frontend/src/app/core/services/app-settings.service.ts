import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { environment } from '../../../environments/environment';
import { AppSettings, AppSettingsRequest } from '../models/app-settings.model';

const DEFAULTS: AppSettings = {
  brandName: 'My Store',
  brandLogoUrl: null,
  faviconUrl: null,
  brandFont: null,
  brandFontSize: null,
  brandColor: null,
  brandLogoSize: null,
  brandLogoShape: null,
};

@Injectable({ providedIn: 'root' })
export class AppSettingsService {
  private readonly http = inject(HttpClient);
  private readonly publicUrl = `${environment.apiBaseUrl}/settings`;
  private readonly adminUrl = `${environment.apiBaseUrl}/admin/settings`;
  private readonly uploadUrl = `${environment.apiBaseUrl}/admin/uploads/branding`;

  /** Live settings shared across the app. Header + favicon read from this. */
  readonly settings = signal<AppSettings>(DEFAULTS);
  readonly brandName = computed(() => this.settings().brandName);
  readonly brandLogoUrl = computed(() => this.settings().brandLogoUrl);
  readonly faviconUrl = computed(() => this.settings().faviconUrl);
  readonly brandFont = computed(() => this.settings().brandFont);
  readonly brandFontSize = computed(() => this.settings().brandFontSize);
  readonly brandColor = computed(() => this.settings().brandColor);
  readonly brandLogoSize = computed(() => this.settings().brandLogoSize);
  readonly brandLogoShape = computed(() => this.settings().brandLogoShape);

  load(): Observable<AppSettings> {
    return this.http
      .get<AppSettings>(this.publicUrl)
      .pipe(tap((s) => this.settings.set({ ...DEFAULTS, ...s })));
  }

  update(req: AppSettingsRequest): Observable<AppSettings> {
    return this.http
      .put<AppSettings>(this.adminUrl, req)
      .pipe(tap((s) => this.settings.set({ ...DEFAULTS, ...s })));
  }

  uploadBranding(file: File, kind: 'logo' | 'favicon'): Observable<{ url: string }> {
    const form = new FormData();
    form.append('file', file);
    form.append('kind', kind);
    return this.http.post<{ url: string }>(this.uploadUrl, form);
  }
}
