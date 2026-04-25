import { ChangeDetectionStrategy, Component, ViewChild, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { toSignal } from '@angular/core/rxjs-interop';
import { debounceTime, distinctUntilChanged, startWith, switchMap } from 'rxjs/operators';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatAutocompleteModule } from '@angular/material/autocomplete';

import { Product, ProductRequest } from '../../../core/models/product.model';
import { ProductService } from '../../../core/services/product.service';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { ImageUploadCropComponent, ImageUploader } from '../../../shared/image-upload-crop/image-upload-crop.component';

export interface ProductFormDialogData {
  product: Product | null;
}

interface CurrencyOption { code: string; label: string; symbol: string; }

@Component({
  selector: 'app-product-form-dialog',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
    MatIconModule,
    MatTooltipModule,
    MatAutocompleteModule,
    MoneyPipe,
    ImageUploadCropComponent,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './product-form-dialog.component.html',
  styleUrl: './product-form-dialog.component.scss',
})
export class ProductFormDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly products = inject(ProductService);
  readonly ref = inject(MatDialogRef<ProductFormDialogComponent, ProductRequest>);
  readonly data = inject<ProductFormDialogData>(MAT_DIALOG_DATA);

  @ViewChild(ImageUploadCropComponent) imageWidget?: ImageUploadCropComponent;

  readonly isEdit = !!this.data.product;
  readonly currencies: CurrencyOption[] = [
    { code: 'INR', label: 'Indian Rupee (₹)', symbol: '₹' },
    { code: 'USD', label: 'US Dollar ($)', symbol: '$' },
    { code: 'EUR', label: 'Euro (€)', symbol: '€' },
    { code: 'GBP', label: 'British Pound (£)', symbol: '£' },
  ];

  // Bound to the shared <app-image-upload-crop> via [uploader] / (uploaded).
  // Locked to 4:3 to match the storefront card .media aspect-ratio.
  readonly cropAspectRatio = 4 / 3;
  readonly productImageUploader: ImageUploader = (file) => this.products.uploadImage(file);

  // Common measurement units offered as autocomplete suggestions. Users can
  // still type a custom value; the dropdown is just guidance.
  readonly commonUnits: string[] = [
    'g', 'kg', 'mg',
    'ml', 'L',
    'oz', 'lb',
    'pcs', 'pack', 'packet', 'bottle', 'dozen',
    'mm', 'cm', 'm', 'in', 'ft',
    '%',
  ];

  readonly form = this.fb.nonNullable.group({
    sku: [{ value: this.data.product?.sku ?? '', disabled: true }],
    name: [this.data.product?.name ?? '', [Validators.required, Validators.maxLength(255)]],
    description: [this.data.product?.description ?? '', [Validators.maxLength(5000)]],
    mrp: [this.toRupees(this.data.product?.mrpCents), [Validators.required, Validators.min(0)]],
    sellPrice: [this.toRupees(this.data.product?.sellPriceCents), [Validators.required, Validators.min(0)]],
    currency: [this.data.product?.currency ?? 'INR', [Validators.required]],
    cgstRate: [this.data.product?.cgstRate ?? 0, [Validators.required, Validators.min(0), Validators.max(100)]],
    sgstRate: [this.data.product?.sgstRate ?? 0, [Validators.required, Validators.min(0), Validators.max(100)]],
    stockQty: [this.data.product?.stockQty ?? 0, [Validators.required, Validators.min(0)]],
    measurementQty: [this.parsedMeasurement().qty, [Validators.min(0)]],
    measurementUnit: [this.parsedMeasurement().unit, [Validators.maxLength(16)]],
    productType: [this.data.product?.productType ?? '', [Validators.maxLength(120)]],
    productSubType: [this.data.product?.productSubType ?? '', [Validators.maxLength(120)]],
    imageUrl: [this.data.product?.imageUrl ?? ''],
    active: [this.data.product?.active ?? true],
  });

  // Bridge form value changes into signals so computeds (and the template)
  // re-evaluate on every keystroke instead of only when the form is rebuilt.
  private readonly cgstSignal = toSignal(
    this.form.controls.cgstRate.valueChanges.pipe(startWith(this.form.controls.cgstRate.value)),
    { initialValue: this.form.controls.cgstRate.value },
  );
  private readonly sgstSignal = toSignal(
    this.form.controls.sgstRate.valueChanges.pipe(startWith(this.form.controls.sgstRate.value)),
    { initialValue: this.form.controls.sgstRate.value },
  );

  readonly totalGst = computed(() => {
    const c = Number(this.cgstSignal()) || 0;
    const s = Number(this.sgstSignal()) || 0;
    return Math.round((c + s) * 100) / 100;
  });

  // Filter the unit dropdown by what the user has typed so far.
  private readonly unitInput = toSignal(
    this.form.controls.measurementUnit.valueChanges.pipe(
      startWith(this.form.controls.measurementUnit.value),
    ),
    { initialValue: this.form.controls.measurementUnit.value },
  );

  readonly filteredUnits = computed(() => {
    const q = (this.unitInput() ?? '').toString().trim().toLowerCase();
    if (!q) return this.commonUnits;
    return this.commonUnits.filter((u) => u.toLowerCase().includes(q));
  });

  // Type / Sub-Type autocomplete sources. Types are loaded once; sub-types
  // re-fetch whenever the Type field settles on a new value (and fall back
  // to the unfiltered list when Type is blank).
  private readonly knownTypes = toSignal(this.products.listProductTypes(), { initialValue: [] as string[] });
  private readonly typeInput = toSignal(
    this.form.controls.productType.valueChanges.pipe(startWith(this.form.controls.productType.value)),
    { initialValue: this.form.controls.productType.value },
  );
  private readonly subTypeInput = toSignal(
    this.form.controls.productSubType.valueChanges.pipe(startWith(this.form.controls.productSubType.value)),
    { initialValue: this.form.controls.productSubType.value },
  );
  private readonly knownSubTypes = toSignal(
    this.form.controls.productType.valueChanges.pipe(
      startWith(this.form.controls.productType.value),
      debounceTime(150),
      distinctUntilChanged(),
      switchMap((t) => this.products.listProductSubTypes(t).pipe(
        // Swallow errors so the autocomplete keeps working even if the
        // lookup endpoint is briefly unavailable.
        startWith([] as string[]),
      )),
    ),
    { initialValue: [] as string[] },
  );

  readonly filteredTypes = computed(() => {
    const q = (this.typeInput() ?? '').toString().trim().toLowerCase();
    const all = this.knownTypes();
    if (!q) return all;
    return all.filter((t) => t.toLowerCase().includes(q));
  });

  readonly filteredSubTypes = computed(() => {
    const q = (this.subTypeInput() ?? '').toString().trim().toLowerCase();
    const all = this.knownSubTypes();
    if (!q) return all;
    return all.filter((s) => s.toLowerCase().includes(q));
  });

  selectedCurrency(): string {
    return this.form.controls.currency.value || 'INR';
  }

  /** Parse stored single-string "500g" into { qty: 500, unit: 'g' }. */
  parsedMeasurement(): { qty: number | null; unit: string } {
    const raw = (this.data.product?.measurement ?? '').trim();
    if (!raw) return { qty: null, unit: '' };
    const m = raw.match(/^([0-9]+(?:\.[0-9]+)?)\s*(.*)$/);
    if (!m) return { qty: null, unit: raw };
    const qty = parseFloat(m[1]);
    return { qty: isFinite(qty) ? qty : null, unit: (m[2] || '').trim() };
  }

  /** Combine "500" + "g" into "500g". Either side may be empty. */
  private composeMeasurement(qty: number | null | undefined, unit: string | null | undefined): string | null {
    const q = qty == null || isNaN(Number(qty)) ? '' : String(Number(qty));
    const u = (unit ?? '').trim();
    const combined = `${q}${q && u ? ' ' : ''}${u}`.trim();
    return combined || null;
  }

  onImageUploaded(url: string): void {
    this.form.patchValue({ imageUrl: url });
  }

  onImageCleared(): void {
    this.form.patchValue({ imageUrl: '' });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const payload: ProductRequest = {
      sku: this.isEdit ? v.sku : null,
      name: v.name,
      description: v.description?.trim() || null,
      mrpCents: this.toCents(v.mrp),
      sellPriceCents: this.toCents(v.sellPrice),
      currency: v.currency.toUpperCase(),
      cgstRate: Number(v.cgstRate) || 0,
      sgstRate: Number(v.sgstRate) || 0,
      stockQty: Math.round(Number(v.stockQty)),
      measurement: this.composeMeasurement(v.measurementQty, v.measurementUnit),
      productType: v.productType?.trim() || null,
      productSubType: v.productSubType?.trim() || null,
      imageUrl: v.imageUrl?.trim() || null,
      active: v.active,
    };
    this.ref.close(payload);
  }

  private toRupees(cents: number | undefined): number {
    if (cents === undefined || cents === null) return 0;
    return Math.round(cents) / 100;
  }

  private toCents(rupees: number | string): number {
    const n = typeof rupees === 'string' ? parseFloat(rupees) : rupees;
    if (!isFinite(n) || isNaN(n)) return 0;
    return Math.round(n * 100);
  }
}
