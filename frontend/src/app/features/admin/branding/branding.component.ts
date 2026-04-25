import { ChangeDetectionStrategy, Component, OnInit, ViewChildren, QueryList, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Observable } from 'rxjs';

import { AppSettingsService } from '../../../core/services/app-settings.service';
import { ImageUploadCropComponent, ImageUploader } from '../../../shared/image-upload-crop/image-upload-crop.component';

@Component({
  selector: 'app-branding',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule,
    MatSnackBarModule, MatProgressBarModule,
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

  @ViewChildren(ImageUploadCropComponent) widgets?: QueryList<ImageUploadCropComponent>;

  readonly loading = signal(true);
  readonly saving = signal(false);

  readonly form = this.fb.nonNullable.group({
    brandName: ['', [Validators.required, Validators.maxLength(120)]],
    brandLogoUrl: [''],
    faviconUrl: [''],
  });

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
        });
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  onLogoUploaded(url: string): void { this.form.patchValue({ brandLogoUrl: url }); }
  onLogoCleared(): void { this.form.patchValue({ brandLogoUrl: '' }); }
  onFaviconUploaded(url: string): void { this.form.patchValue({ faviconUrl: url }); }
  onFaviconCleared(): void { this.form.patchValue({ faviconUrl: '' }); }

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
