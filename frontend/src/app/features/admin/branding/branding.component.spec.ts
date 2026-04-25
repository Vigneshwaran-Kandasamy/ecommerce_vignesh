import { TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { Subject, of } from 'rxjs';

import { BrandingComponent } from './branding.component';
import { AppSettingsService } from '../../../core/services/app-settings.service';
import { AppSettings, AppSettingsRequest } from '../../../core/models/app-settings.model';

class StubAppSettingsService {
  load$ = new Subject<AppSettings>();
  lastUpdate?: AppSettingsRequest;

  load() { return this.load$.asObservable(); }
  update(req: AppSettingsRequest) { this.lastUpdate = req; return of({ ...req } as AppSettings); }
  uploadBranding() { return of({ url: '' }); }
}

const fullSettings = (over: Partial<AppSettings> = {}): AppSettings => ({
  brandName: 'Acme', brandLogoUrl: '/u/logo.png', faviconUrl: null,
  brandFont: 'Roboto', brandFontSize: 18,
  brandColor: '#1a73e8', brandLogoSize: 32,
  brandLogoShape: 'circle',
  ...over,
});

describe('BrandingComponent', () => {
  let stub: StubAppSettingsService;

  beforeEach(() => {
    stub = new StubAppSettingsService();

    // Replace the heavy template (image cropper) with a minimal one so the
    // component can compile without its child widget dependencies.
    TestBed.overrideComponent(BrandingComponent, {
      set: { template: '', imports: [ReactiveFormsModule] },
    });

    TestBed.configureTestingModule({
      providers: [
        provideNoopAnimations(),
        { provide: AppSettingsService, useValue: stub },
      ],
    });
  });

  function create() {
    const fixture = TestBed.createComponent(BrandingComponent);
    fixture.detectChanges();
    return { fixture, cmp: fixture.componentInstance };
  }

  it('patches the form from loaded settings', () => {
    const { cmp } = create();
    stub.load$.next(fullSettings());
    expect(cmp.form.controls.brandName.value).toBe('Acme');
    expect(cmp.form.controls.brandColor.value).toBe('#1a73e8');
    expect(cmp.form.controls.brandLogoSize.value).toBe(32);
  });

  it('falls back to defaults when settings fields are null', () => {
    const { cmp } = create();
    stub.load$.next(fullSettings({ brandColor: null, brandLogoSize: null, brandFontSize: null }));
    expect(cmp.form.controls.brandColor.value).toBe('');
    expect(cmp.form.controls.brandLogoSize.value).toBe(32);
    expect(cmp.form.controls.brandFontSize.value).toBe(16);
  });

  it('rejects out-of-range logo sizes', () => {
    const { cmp } = create();
    cmp.form.controls.brandLogoSize.setValue(20);
    expect(cmp.form.controls.brandLogoSize.hasError('min')).toBeTrue();
    cmp.form.controls.brandLogoSize.setValue(45);
    expect(cmp.form.controls.brandLogoSize.hasError('max')).toBeTrue();
    cmp.form.controls.brandLogoSize.setValue(30);
    expect(cmp.form.controls.brandLogoSize.valid).toBeTrue();
  });

  it('rejects malformed brand colours', () => {
    const { cmp } = create();
    cmp.form.controls.brandColor.setValue('red');
    expect(cmp.form.controls.brandColor.hasError('pattern')).toBeTrue();
    cmp.form.controls.brandColor.setValue('#abc');
    expect(cmp.form.controls.brandColor.hasError('pattern')).toBeTrue();
    cmp.form.controls.brandColor.setValue('#aabbcc');
    expect(cmp.form.controls.brandColor.valid).toBeTrue();
  });

  it('onColorPicked lowercases and stores the hex on the form', () => {
    const { cmp } = create();
    cmp.onColorPicked('#FF8800');
    expect(cmp.form.controls.brandColor.value).toBe('#ff8800');
    expect(cmp.form.controls.brandColor.dirty).toBeTrue();
  });

  it('clearBrandColor empties the form value', () => {
    const { cmp } = create();
    cmp.form.controls.brandColor.setValue('#112233');
    cmp.clearBrandColor();
    expect(cmp.form.controls.brandColor.value).toBe('');
  });

  it('previewColor returns the picked colour when valid, default otherwise', () => {
    const { cmp } = create();
    expect(cmp.previewColor()).toBe(cmp.defaultBrandColor);
    cmp.form.controls.brandColor.setValue('#0a0b0c');
    expect(cmp.previewColor()).toBe('#0a0b0c');
    cmp.form.controls.brandColor.setValue('not-a-color');
    expect(cmp.previewColor()).toBe(cmp.defaultBrandColor);
  });

  it('save() sends the new fields and trims the brand name', () => {
    const { cmp } = create();
    stub.load$.next(fullSettings());
    cmp.form.patchValue({
      brandName: '  New  ',
      brandColor: '#abcdef',
      brandLogoSize: 36,
      brandLogoShape: 'pill',
    });
    cmp.save();
    expect(stub.lastUpdate).toEqual(jasmine.objectContaining({
      brandName: 'New',
      brandColor: '#abcdef',
      brandLogoSize: 36,
      brandLogoShape: 'pill',
    }));
  });

  it('save() sends null for an empty brand colour', () => {
    const { cmp } = create();
    stub.load$.next(fullSettings());
    cmp.form.patchValue({ brandColor: '' });
    cmp.save();
    expect(stub.lastUpdate?.brandColor).toBeNull();
  });

  it('patches brandLogoShape from loaded settings, defaulting to square when null', () => {
    const { cmp } = create();
    stub.load$.next(fullSettings({ brandLogoShape: 'rounded-md' }));
    expect(cmp.form.controls.brandLogoShape.value).toBe('rounded-md');

    const f2 = TestBed.createComponent(BrandingComponent);
    f2.detectChanges();
    stub.load$.next(fullSettings({ brandLogoShape: null }));
    expect(f2.componentInstance.form.controls.brandLogoShape.value).toBe('square');
  });
});
