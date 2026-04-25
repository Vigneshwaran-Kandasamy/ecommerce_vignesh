import {
  AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef, Component, ElementRef,
  EventEmitter, Input, OnDestroy, Output, ViewChild, signal,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Observable } from 'rxjs';
import Cropper from 'cropperjs';

export type ImageUploader = (file: File) => Observable<{ url: string }>;

@Component({
  selector: 'app-image-upload-crop',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, MatTooltipModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './image-upload-crop.component.html',
  styleUrl: './image-upload-crop.component.scss',
})
export class ImageUploadCropComponent implements AfterViewInit, OnDestroy {
  /** null = free-form crop. */
  @Input() aspectRatio: number | null = null;
  @Input() acceptedMimeTypes: string[] = ['image/jpeg', 'image/png'];
  @Input() acceptedExtensions: string[] = ['jpg', 'jpeg', 'png'];
  @Input() maxBytes = 10 * 1024 * 1024;
  @Input() initialUrl: string | null = null;
  /** When true, files matching these MIMEs bypass the crop step (e.g. SVG/ICO). */
  @Input() bypassCropMimeTypes: string[] = [];
  /** Hint text under the dropzone, e.g. "JPG or PNG — up to 10 MB". */
  @Input() hint = '';
  /** Pixel height of the dropzone before an image is chosen. */
  @Input() dropzoneHeight = 180;
  @Input() uploader!: ImageUploader;

  /** Emits the public URL whenever an upload (or cropped upload) completes. */
  @Output() uploaded = new EventEmitter<string>();
  /** Emits null when the user removes the existing image. */
  @Output() cleared = new EventEmitter<void>();

  @ViewChild('cropImg') cropImg?: ElementRef<HTMLImageElement>;

  readonly imagePreview = signal<string | null>(null);
  readonly uploading = signal(false);
  readonly uploadError = signal<string | null>(null);
  readonly pendingFile = signal<File | null>(null);
  readonly cropperReady = signal(false);

  private cropper?: Cropper;
  private pendingDataUrl: string | null = null;

  constructor(private cdr: ChangeDetectorRef) {}

  ngOnChanges(): void {
    // Re-sync when initialUrl changes (e.g., parent loaded settings).
    if (this.imagePreview() == null) this.imagePreview.set(this.initialUrl);
  }

  ngAfterViewInit(): void {
    if (this.imagePreview() == null) this.imagePreview.set(this.initialUrl);
  }

  ngOnDestroy(): void {
    this.destroyCropper();
    if (this.pendingDataUrl) URL.revokeObjectURL(this.pendingDataUrl);
  }

  onFileSelected(ev: Event): void {
    const input = ev.target as HTMLInputElement;
    const file = input.files?.[0];
    if (file) this.startCrop(file);
    input.value = '';
  }

  onFileDropped(ev: DragEvent): void {
    ev.preventDefault();
    const file = ev.dataTransfer?.files?.[0];
    if (file) this.startCrop(file);
  }

  onDragOver(ev: DragEvent): void { ev.preventDefault(); }

  removeImage(): void {
    this.imagePreview.set(null);
    this.cleared.emit();
  }

  private startCrop(file: File): void {
    if (!this.isAcceptedFile(file)) {
      this.uploadError.set(this.hint
        ? `Only ${this.hint.split('\u2014')[0].trim()}`
        : 'File type not accepted.');
      return;
    }
    if (file.size > this.maxBytes) {
      const mb = (this.maxBytes / 1024 / 1024).toFixed(0);
      this.uploadError.set(`File too large \u2014 max ${mb} MB.`);
      return;
    }
    this.uploadError.set(null);

    if (this.bypassCropMimeTypes.includes((file.type || '').toLowerCase())) {
      // Vector / icon formats can't be cropped meaningfully; upload as-is.
      this.upload(file);
      return;
    }

    this.cropperReady.set(false);
    this.destroyCropper();
    if (this.pendingDataUrl) URL.revokeObjectURL(this.pendingDataUrl);
    this.pendingDataUrl = URL.createObjectURL(file);
    this.pendingFile.set(file);
    queueMicrotask(() => this.attachCropper());
  }

  private isAcceptedFile(file: File): boolean {
    const type = (file.type || '').toLowerCase();
    if (type && this.acceptedMimeTypes.includes(type)) return true;
    const dot = file.name.lastIndexOf('.');
    if (dot < 0) return false;
    const ext = file.name.substring(dot + 1).toLowerCase();
    return this.acceptedExtensions.includes(ext);
  }

  private attachCropper(): void {
    const img = this.cropImg?.nativeElement;
    if (!img) {
      setTimeout(() => this.attachCropper(), 30);
      return;
    }
    img.src = this.pendingDataUrl ?? '';
    const opts: Cropper.Options = {
      viewMode: 1,
      dragMode: 'move',
      cropBoxMovable: false,
      cropBoxResizable: false,
      toggleDragModeOnDblclick: false,
      autoCropArea: 0.9,
      background: false,
      guides: true,
      center: true,
      responsive: true,
      restore: false,
      zoomOnWheel: true,
      zoomOnTouch: true,
      wheelZoomRatio: 0.1,
      ready: () => { this.cropperReady.set(true); this.cdr.markForCheck(); },
    };
    if (this.aspectRatio != null) opts.aspectRatio = this.aspectRatio;
    this.cropper = new Cropper(img, opts);
  }

  private destroyCropper(): void {
    this.cropper?.destroy();
    this.cropper = undefined;
  }

  zoomIn(): void { this.cropper?.zoom(0.1); }
  zoomOut(): void { this.cropper?.zoom(-0.1); }
  resetTransform(): void { this.cropper?.reset(); }

  cancelCrop(): void {
    this.destroyCropper();
    if (this.pendingDataUrl) {
      URL.revokeObjectURL(this.pendingDataUrl);
      this.pendingDataUrl = null;
    }
    this.pendingFile.set(null);
    this.cropperReady.set(false);
  }

  applyCrop(): void {
    if (!this.cropper) return;
    const canvas = this.cropper.getCroppedCanvas({
      width: 960,
      imageSmoothingQuality: 'high',
      fillColor: '#ffffff',
    });
    if (!canvas) return;
    const original = this.pendingFile()!;
    const baseName = (original.name.replace(/\.[^.]+$/, '') || 'image') + '_cropped';
    canvas.toBlob(
      (blob) => {
        if (!blob) {
          this.uploadError.set('Could not produce cropped image');
          return;
        }
        const file = new File([blob], `${baseName}.jpg`, { type: 'image/jpeg' });
        this.destroyCropper();
        if (this.pendingDataUrl) {
          URL.revokeObjectURL(this.pendingDataUrl);
          this.pendingDataUrl = null;
        }
        this.pendingFile.set(null);
        this.upload(file);
      },
      'image/jpeg',
      0.92,
    );
  }

  private upload(file: File): void {
    if (!this.uploader) {
      this.uploadError.set('No uploader configured');
      return;
    }
    this.uploadError.set(null);
    this.uploading.set(true);
    this.uploader(file).subscribe({
      next: (res) => {
        this.imagePreview.set(res.url);
        this.uploading.set(false);
        this.uploaded.emit(res.url);
      },
      error: (err) => {
        this.uploading.set(false);
        this.uploadError.set(err?.error?.message ?? err?.message ?? 'Upload failed');
      },
    });
  }
}
