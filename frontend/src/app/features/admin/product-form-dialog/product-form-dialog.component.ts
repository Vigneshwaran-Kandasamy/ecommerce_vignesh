import { ChangeDetectionStrategy, Component, ViewChild, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { toSignal } from '@angular/core/rxjs-interop';
import { firstValueFrom } from 'rxjs';
import { debounceTime, distinctUntilChanged, startWith, switchMap } from 'rxjs/operators';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatDividerModule } from '@angular/material/divider';

import { Product, ProductRequest, ProductVariant, ProductVariantRequest, SaleMode } from '../../../core/models/product.model';
import { ProductService } from '../../../core/services/product.service';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { ImageUploadCropComponent, ImageUploader } from '../../../shared/image-upload-crop/image-upload-crop.component';
import { ConfirmDialogComponent } from '../../../shared/confirm-dialog/confirm-dialog.component';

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
    MatButtonToggleModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
    MatIconModule,
    MatTooltipModule,
    MatAutocompleteModule,
    MatDividerModule,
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
  private readonly dialog = inject(MatDialog);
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

  // Initial mode driven by the loaded product (defaults to EACH for new ones).
  private readonly initialMode: SaleMode = this.data.product?.saleMode ?? 'EACH';

  readonly form = this.fb.nonNullable.group({
    sku: [{ value: this.data.product?.sku ?? '', disabled: true }],
    name: [this.data.product?.name ?? '', [Validators.required, Validators.maxLength(255)]],
    description: [this.data.product?.description ?? '', [Validators.maxLength(5000)]],
    saleMode: [this.initialMode],
    // EACH-only pricing/inventory fields. Validators are toggled on/off in
    // applyModeValidators() based on the current saleMode.
    mrp: [this.toRupees(this.data.product?.mrpCents), [Validators.required, Validators.min(0)]],
    sellPrice: [this.toRupees(this.data.product?.sellPriceCents), [Validators.required, Validators.min(0)]],
    stockQty: [this.data.product?.stockQty ?? 0, [Validators.required, Validators.min(0)]],
    currency: [this.data.product?.currency ?? 'INR', [Validators.required]],
    cgstRate: [this.data.product?.cgstRate ?? 0, [Validators.required, Validators.min(0), Validators.max(100)]],
    sgstRate: [this.data.product?.sgstRate ?? 0, [Validators.required, Validators.min(0), Validators.max(100)]],
    measurementQty: [this.parsedMeasurement().qty, [Validators.min(0)]],
    measurementUnit: [this.parsedMeasurement().unit, [Validators.maxLength(16)]],
    productType: [this.data.product?.productType ?? '', [Validators.maxLength(120)]],
    productSubType: [this.data.product?.productSubType ?? '', [Validators.maxLength(120)]],
    imageUrl: [this.data.product?.imageUrl ?? ''],
    active: [this.data.product?.active ?? true],
    // LOOSE-only group. Prices are entered in rupees per base unit; we
    // convert to cents in submit().
    loose: this.fb.nonNullable.group({
      baseUnit: [this.data.product?.baseUnit ?? 'g'],
      pricePerBaseUnit: [this.toRupees(this.data.product?.pricePerBaseUnitCents ?? undefined)],
      stepBaseQty: [this.data.product?.stepBaseQty ?? 100],
      stockBaseQty: [this.data.product?.stockBaseQty ?? 0],
      maxStepCount: [this.data.product?.maxStepCount ?? 6],
    }),
    // VARIANT-only array. Initially populated from data.product.variants;
    // rows can be added/removed in the UI.
    variants: this.fb.array(
      (this.data.product?.variants ?? []).map((v) => this.buildVariantGroup(v)),
    ),
  });

  // Reactive mirror of saleMode so the template can switch sections.
  readonly mode = toSignal(
    this.form.controls.saleMode.valueChanges.pipe(startWith(this.initialMode)),
    { initialValue: this.initialMode },
  );

  // Last applied mode so onModeChange can revert if the user cancels the confirm.
  private appliedMode: SaleMode = this.initialMode;

  constructor() {
    // Seed validators for the initial mode and react to mode changes.
    this.applyModeValidators(this.initialMode);
    this.form.controls.saleMode.valueChanges.subscribe((next) => this.onModeChange(next));
  }

  get variantsArray(): FormArray<FormGroup> {
    return this.form.controls.variants as FormArray<FormGroup>;
  }

  /** New empty variant row (or pre-filled from an existing one). */
  private buildVariantGroup(v?: ProductVariant): FormGroup {
    return this.fb.group({
      id: this.fb.control<number | null>(v?.id ?? null),
      label: [v?.label ?? '', [Validators.required, Validators.maxLength(120)]],
      sku: [v?.sku ?? '', [Validators.maxLength(64)]],
      mrp: [this.toRupees(v?.mrpCents), [Validators.required, Validators.min(0)]],
      sellPrice: [this.toRupees(v?.sellPriceCents), [Validators.required, Validators.min(0)]],
      stockQty: [v?.stockQty ?? 0, [Validators.required, Validators.min(0)]],
      measurement: [v?.measurement ?? '', [Validators.maxLength(64)]],
      imageUrl: [v?.imageUrl ?? ''],
      sortOrder: [v?.sortOrder ?? this.variantsArray?.length ?? 0],
      active: [v?.active ?? true],
    });
  }

  addVariant(): void {
    this.variantsArray.push(this.buildVariantGroup());
    this.variantsArray.markAsDirty();
  }

  removeVariant(index: number): void {
    this.variantsArray.removeAt(index);
    this.variantsArray.markAsDirty();
  }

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

  /**
   * Toggle Validators.required on/off so the form's validity matches the
   * fields actually being submitted for the chosen mode. Without this, a
   * VARIANT product would still demand a top-level mrp/sellPrice/stockQty.
   */
  private applyModeValidators(mode: SaleMode): void {
    const c = this.form.controls;
    const required = (ctrl: typeof c.mrp, on: boolean) => {
      ctrl.setValidators(on
        ? [Validators.required, Validators.min(0)]
        : [Validators.min(0)]);
      ctrl.updateValueAndValidity({ emitEvent: false });
    };
    required(c.mrp, mode === 'EACH');
    required(c.sellPrice, mode === 'EACH');
    c.stockQty.setValidators(mode === 'EACH'
      ? [Validators.required, Validators.min(0)]
      : [Validators.min(0)]);
    c.stockQty.updateValueAndValidity({ emitEvent: false });

    const loose = c.loose.controls;
    if (mode === 'LOOSE') {
      loose.baseUnit.setValidators([Validators.required, Validators.maxLength(8)]);
      loose.pricePerBaseUnit.setValidators([Validators.required, Validators.min(0.0001)]);
      loose.stepBaseQty.setValidators([Validators.required, Validators.min(1)]);
      loose.stockBaseQty.setValidators([Validators.min(0)]);
      loose.maxStepCount.setValidators([Validators.min(1)]);
    } else {
      Object.values(loose).forEach((ctrl) => ctrl.clearValidators());
    }
    Object.values(loose).forEach((ctrl) => ctrl.updateValueAndValidity({ emitEvent: false }));
  }

  /**
   * Confirm before destructive mode switches (only relevant when editing
   * an existing product that already has variants or LOOSE data). On
   * cancel, revert the toggle without re-triggering this handler.
   */
  private async onModeChange(next: SaleMode): Promise<void> {
    if (next === this.appliedMode) return;
    const losingVariants = this.appliedMode === 'VARIANT' && this.variantsArray.length > 0;
    const losingLoose = this.appliedMode === 'LOOSE' && this.isEdit;
    if (this.isEdit && (losingVariants || losingLoose)) {
      const what = losingVariants
        ? `${this.variantsArray.length} variant${this.variantsArray.length === 1 ? '' : 's'}`
        : 'the loose pricing settings';
      const confirmed = await firstValueFrom(
        this.dialog.open(ConfirmDialogComponent, {
          data: {
            title: `Switch sale mode?`,
            message: `Switching this product to ${next} mode will discard ${what}. Past orders are unaffected. Continue?`,
            confirmLabel: 'Switch mode',
            danger: true,
          },
        }).afterClosed(),
      );
      if (!confirmed) {
        // Revert without firing onModeChange again.
        this.form.controls.saleMode.setValue(this.appliedMode, { emitEvent: false });
        return;
      }
    }
    this.appliedMode = next;
    if (next !== 'VARIANT') this.variantsArray.clear();
    this.applyModeValidators(next);
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const mode: SaleMode = v.saleMode;
    const payload: ProductRequest = {
      sku: this.isEdit ? v.sku : null,
      name: v.name,
      description: v.description?.trim() || null,
      // EACH-only: the backend ignores these for LOOSE/VARIANT, but we
      // still send concrete numbers because the field type is non-null.
      mrpCents: mode === 'EACH' ? this.toCents(v.mrp) : 0,
      sellPriceCents: mode === 'EACH' ? this.toCents(v.sellPrice) : 0,
      stockQty: mode === 'EACH' ? Math.round(Number(v.stockQty)) : 0,
      currency: v.currency.toUpperCase(),
      cgstRate: Number(v.cgstRate) || 0,
      sgstRate: Number(v.sgstRate) || 0,
      measurement: this.composeMeasurement(v.measurementQty, v.measurementUnit),
      productType: v.productType?.trim() || null,
      productSubType: v.productSubType?.trim() || null,
      imageUrl: v.imageUrl?.trim() || null,
      active: v.active,
      saleMode: mode,
      baseUnit: mode === 'LOOSE' ? (v.loose.baseUnit?.trim() || null) : null,
      pricePerBaseUnitCents: mode === 'LOOSE' ? this.toCents(v.loose.pricePerBaseUnit) : null,
      stepBaseQty: mode === 'LOOSE' ? Math.round(Number(v.loose.stepBaseQty)) : null,
      stockBaseQty: mode === 'LOOSE' ? Math.round(Number(v.loose.stockBaseQty)) : null,
      maxStepCount: mode === 'LOOSE' ? Math.round(Number(v.loose.maxStepCount)) : null,
      variants: mode === 'VARIANT' ? this.collectVariants() : [],
    };
    this.ref.close(payload);
  }

  /** Build the variant request payload from the FormArray. */
  private collectVariants(): ProductVariantRequest[] {
    return this.variantsArray.controls.map((g, idx) => {
      const v = g.getRawValue();
      return {
        id: v.id ?? null,
        label: String(v.label ?? '').trim(),
        sku: v.sku ? String(v.sku).trim() : null,
        mrpCents: this.toCents(v.mrp),
        sellPriceCents: this.toCents(v.sellPrice),
        stockQty: Math.round(Number(v.stockQty) || 0),
        measurement: v.measurement ? String(v.measurement).trim() : null,
        imageUrl: v.imageUrl ? String(v.imageUrl).trim() : null,
        sortOrder: v.sortOrder ?? idx,
        active: v.active ?? true,
      };
    });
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
