import { ChangeDetectionStrategy, Component, OnInit, ViewChildren, QueryList, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { toSignal } from '@angular/core/rxjs-interop';
import { startWith } from 'rxjs';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressBarModule } from '@angular/material/progress-bar';

import { AppSettingsService } from '../../../core/services/app-settings.service';
import { ImageUploadCropComponent, ImageUploader } from '../../../shared/image-upload-crop/image-upload-crop.component';
import { FONT_CATALOG, FontOption, ensureGoogleFontLoaded, fontStackFor } from '../../../core/branding/font-catalog';
import { BrandLogoShape } from '../../../core/models/app-settings.model';
import { DOCUMENT } from '@angular/common';

@Component({
  selector: 'app-branding',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule,
    MatAutocompleteModule, MatSelectModule, MatSnackBarModule, MatProgressBarModule,
    ImageUploadCropComponent,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './branding.component.html',
  styleUrl: './branding.component.scss',
})
export class BrandingComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly settingsSvc = inject(AppSettingsService);
  private readonly snack = inject(MatSnackBar);
  private readonly document = inject(DOCUMENT);

  @ViewChildren(ImageUploadCropComponent) widgets?: QueryList<ImageUploadCropComponent>;

  readonly loading = signal(true);
  readonly saving = signal(false);

  readonly minFontSize = 10;
  readonly maxFontSize = 48;
  readonly minLogoSize = 24;
  readonly maxLogoSize = 40;
  readonly defaultBrandColor = '#111827';
  readonly defaultLogoShape: BrandLogoShape = 'square';
  readonly fonts: readonly FontOption[] = FONT_CATALOG;
  readonly logoShapes: ReadonlyArray<{ value: BrandLogoShape; label: string }> = [
    { value: 'square',     label: 'Square' },
    { value: 'rounded-sm', label: 'Rounded \u2014 small' },
    { value: 'rounded-md', label: 'Rounded \u2014 medium' },
    { value: 'rounded-lg', label: 'Rounded \u2014 large' },
    { value: 'pill',       label: 'Pill' },
    { value: 'circle',     label: 'Circle' },
  ];

  readonly form = this.fb.nonNullable.group({
    brandName: ['', [Validators.required, Validators.maxLength(120)]],
    brandLogoUrl: [''],
    faviconUrl: [''],
    brandFont: [''],
    brandFontSize: [16, [Validators.min(this.minFontSize), Validators.max(this.maxFontSize)]],
    brandColor: ['', [Validators.pattern(/^#[0-9a-fA-F]{6}$/)]],
    brandLogoSize: [32, [Validators.min(this.minLogoSize), Validators.max(this.maxLogoSize)]],
    brandLogoShape: this.fb.nonNullable.control<BrandLogoShape>(this.defaultLogoShape),
  });

  // Live filter for the autocomplete font list, reacting to user typing.
  private readonly fontQuery = toSignal(
    this.form.controls.brandFont.valueChanges.pipe(startWith('')),
    { initialValue: '' },
  );
  private readonly fontSizeValue = toSignal(
    this.form.controls.brandFontSize.valueChanges.pipe(startWith(16)),
    { initialValue: 16 },
  );
  readonly filteredFonts = computed<readonly FontOption[]>(() => {
    const q = this.fontQuery().trim().toLowerCase();
    if (!q) return this.fonts;
    return this.fonts.filter((f) => f.name.toLowerCase().includes(q));
  });

  private readonly colorValue = toSignal(
    this.form.controls.brandColor.valueChanges.pipe(startWith('')),
    { initialValue: '' },
  );

  readonly previewStack = computed(() => fontStackFor(this.fontQuery()));
  readonly previewSize = computed(() => this.fontSizeValue() || 16);
  readonly previewColor = computed(() => {
    const c = (this.colorValue() ?? '').trim();
    return /^#[0-9a-fA-F]{6}$/.test(c) ? c : this.defaultBrandColor;
  });

  private readonly logoShapeValue = toSignal(
    this.form.controls.brandLogoShape.valueChanges.pipe(startWith(this.defaultLogoShape)),
    { initialValue: this.defaultLogoShape },
  );
  private readonly logoUrlValue = toSignal(
    this.form.controls.brandLogoUrl.valueChanges.pipe(startWith('')),
    { initialValue: '' },
  );
  readonly previewShapeClass = computed(() => `logo-shape--${this.logoShapeValue()}`);
  readonly previewLogoUrl = computed(() => (this.logoUrlValue() ?? '').trim() || null);

  // Logo: free-form crop. SVG bypasses cropping (vector); GIF accepted but
  // server rasterises (animated frames are flattened to first frame).
  readonly logoUploader: ImageUploader = (file) => this.settingsSvc.uploadBranding(file, 'logo');
  readonly logoMimes = ['image/png', 'image/jpeg', 'image/svg+xml', 'image/gif'];
  readonly logoExts = ['png', 'jpg', 'jpeg', 'svg', 'gif'];
  readonly logoBypassCrop = ['image/svg+xml'];

  // Favicon: locked square 1:1, ICO bypasses cropping.
  readonly faviconUploader: ImageUploader = (file) => this.settingsSvc.uploadBranding(file, 'favicon');
  readonly faviconMimes = ['image/png', 'image/jpeg', 'image/x-icon', 'image/vnd.microsoft.icon'];
  readonly faviconExts = ['png', 'jpg', 'jpeg', 'ico'];
  readonly faviconBypassCrop = ['image/x-icon', 'image/vnd.microsoft.icon'];

  ngOnInit(): void {
    this.settingsSvc.load().subscribe({
      next: (s) => {
        this.form.patchValue({
          brandName: s.brandName,
          brandLogoUrl: s.brandLogoUrl ?? '',
          faviconUrl: s.faviconUrl ?? '',
          brandFont: s.brandFont ?? '',
          brandFontSize: s.brandFontSize ?? 16,
          brandColor: s.brandColor ?? '',
          brandLogoSize: s.brandLogoSize ?? 32,
          brandLogoShape: s.brandLogoShape ?? this.defaultLogoShape,
        });
        ensureGoogleFontLoaded(this.document, s.brandFont);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  onLogoUploaded(url: string): void { this.form.patchValue({ brandLogoUrl: url }); }
  onLogoCleared(): void { this.form.patchValue({ brandLogoUrl: '' }); }
  onFaviconUploaded(url: string): void { this.form.patchValue({ faviconUrl: url }); }
  onFaviconCleared(): void { this.form.patchValue({ faviconUrl: '' }); }

  /** Lazy-load the chosen Google Font so the live preview renders immediately. */
  onFontSelected(name: string): void {
    ensureGoogleFontLoaded(this.document, name);
  }

  /** Native color picker emits a 7-char hex; mirror it into the text field. */
  onColorPicked(value: string): void {
    this.form.controls.brandColor.setValue((value || '').toLowerCase());
    this.form.controls.brandColor.markAsDirty();
  }

  clearBrandColor(): void {
    this.form.controls.brandColor.setValue('');
    this.form.controls.brandColor.markAsDirty();
  }

  uploading(): boolean {
    return (this.widgets?.toArray() ?? []).some((w) => w.uploading() || !!w.pendingFile());
  }

  save(): void {
    if (this.form.invalid || this.uploading()) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.saving.set(true);
    this.settingsSvc.update({
      brandName: v.brandName.trim(),
      brandLogoUrl: v.brandLogoUrl?.trim() || null,
      faviconUrl: v.faviconUrl?.trim() || null,
      brandFont: v.brandFont?.trim() || null,
      brandFontSize: v.brandFontSize ?? null,
      brandColor: v.brandColor?.trim() || null,
      brandLogoSize: v.brandLogoSize ?? null,
      brandLogoShape: v.brandLogoShape ?? null,
    }).subscribe({
      next: () => {
        this.saving.set(false);
        this.snack.open('Branding saved', 'OK', { duration: 2500 });
      },
      error: (err) => {
        this.saving.set(false);
        this.snack.open('Save failed: ' + (err?.error?.message ?? err?.message ?? 'unknown'),
          'Dismiss', { duration: 5000 });
      },
    });
  }
}
