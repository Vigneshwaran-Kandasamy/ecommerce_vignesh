import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';

import { AppSettingsService } from './app-settings.service';
import { environment } from '../../../environments/environment';

describe('AppSettingsService', () => {
  let service: AppSettingsService;
  let http: HttpTestingController;
  const publicUrl = `${environment.apiBaseUrl}/settings`;
  const adminUrl = `${environment.apiBaseUrl}/admin/settings`;
  const uploadUrl = `${environment.apiBaseUrl}/admin/uploads/branding`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [AppSettingsService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AppSettingsService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('exposes default settings before load', () => {
    expect(service.brandName()).toBe('My Store');
    expect(service.brandLogoUrl()).toBeNull();
  });

  it('load() updates the signal on success', () => {
    service.load().subscribe();
    http.expectOne(publicUrl).flush({
      brandName: 'Acme', brandLogoUrl: '/u/logo.png', faviconUrl: null,
    });
    expect(service.brandName()).toBe('Acme');
    expect(service.brandLogoUrl()).toBe('/u/logo.png');
  });

  it('update() PUTs and refreshes the signal', () => {
    const req = { brandName: 'New', brandLogoUrl: null, faviconUrl: null };
    service.update(req).subscribe();
    const r = http.expectOne(adminUrl);
    expect(r.request.method).toBe('PUT');
    expect(r.request.body).toEqual(req);
    r.flush({ ...req });
    expect(service.brandName()).toBe('New');
  });

  it('uploadBranding() sends multipart with kind', () => {
    const file = new File([new Uint8Array([1])], 'x.png', { type: 'image/png' });
    service.uploadBranding(file, 'logo').subscribe();
    const r = http.expectOne(uploadUrl);
    expect(r.request.method).toBe('POST');
    expect(r.request.body instanceof FormData).toBeTrue();
    r.flush({ url: '/u/branding/x.png' });
  });
});
