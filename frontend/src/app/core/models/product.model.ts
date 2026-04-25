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
}

/** SKU is server-generated when omitted on create; ignored on update. */
export type ProductRequest = Omit<Product, 'id' | 'sku' | 'createdAt' | 'updatedAt'> & {
  sku?: string | null;
};

export interface UploadResponse {
  url: string;
  filename: string;
  size: number;
  contentType: string;
}
