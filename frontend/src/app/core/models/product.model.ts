/** Drives pricing / stock / cart-line shape. See docs/PRODUCT_SALES_MODES.md. */
export type SaleMode = 'EACH' | 'LOOSE' | 'VARIANT';

/** One pack-size row under a VARIANT-mode product. */
export interface ProductVariant {
  id: number;
  label: string;
  sku: string;
  mrpCents: number;
  sellPriceCents: number;
  stockQty: number;
  measurement: string | null;
  imageUrl: string | null;
  sortOrder: number;
  active: boolean;
}

export interface Product {
  id: number;
  sku: string;
  name: string;
  description: string | null;
  mrpCents: number;
  sellPriceCents: number;
  currency: string;
  cgstRate: number;
  sgstRate: number;
  stockQty: number;
  measurement: string | null;
  productType: string | null;
  productSubType: string | null;
  imageUrl: string | null;
  active: boolean;
  createdAt: string;
  updatedAt: string;
  // Sale-mode fields. Optional so legacy fixtures without these still typecheck;
  // the backend always sends them and defaults saleMode to 'EACH'.
  saleMode?: SaleMode;
  baseUnit?: string | null;
  pricePerBaseUnitCents?: number | null;
  stockBaseQty?: number | null;
  stepBaseQty?: number | null;
  maxStepCount?: number | null;
  /** Derived: EACH=sellPriceCents, LOOSE=stepBaseQty*ppu, VARIANT=min variant sell. */
  displaySellPriceCents?: number | null;
  variants?: ProductVariant[];
}

/** Variant row inside ProductRequest.variants[]. id present = update, absent = create. */
export interface ProductVariantRequest {
  id?: number | null;
  label: string;
  sku?: string | null;
  mrpCents: number;
  sellPriceCents: number;
  stockQty: number;
  measurement?: string | null;
  imageUrl?: string | null;
  sortOrder?: number | null;
  active?: boolean | null;
}

/** SKU is server-generated when omitted on create; ignored on update.
 *  Sale-mode fields are optional; the server rejects fields that don't
 *  belong to the chosen mode. */
export type ProductRequest = Omit<Product,
  'id' | 'sku' | 'createdAt' | 'updatedAt' | 'displaySellPriceCents' | 'variants'> & {
  sku?: string | null;
  variants?: ProductVariantRequest[];
};

export interface UploadResponse {
  url: string;
  filename: string;
  size: number;
  contentType: string;
}
