import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';

import { ProductService } from './product.service';
import { Product, ProductRequest } from '../models/product.model';
import { environment } from '../../../environments/environment';

describe('ProductService', () => {
  let service: ProductService;
  let http: HttpTestingController;
  const base = `${environment.apiBaseUrl}/products`;
  const adminBase = `${environment.apiBaseUrl}/admin/products`;

  const sample: Product = {
    id: 1, sku: 'S-1', name: 'Item', description: null,
    mrpCents: 1000, sellPriceCents: 900, currency: 'INR',
    cgstRate: 0, sgstRate: 0, stockQty: 5, measurement: null,
    productType: null, productSubType: null,
    imageUrl: null, active: true,
    createdAt: '2024-01-01T00:00:00Z', updatedAt: '2024-01-02T00:00:00Z',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ProductService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProductService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('list() GETs /api/products', () => {
    service.list().subscribe((res) => expect(res).toEqual([sample]));
    const req = http.expectOne(base);
    expect(req.request.method).toBe('GET');
    req.flush([sample]);
  });

  it('get(id) GETs /api/products/{id}', () => {
    service.get(1).subscribe((res) => expect(res).toEqual(sample));
    const req = http.expectOne(`${base}/1`);
    expect(req.request.method).toBe('GET');
    req.flush(sample);
  });

  it('adminList() GETs /api/admin/products', () => {
    service.adminList().subscribe((res) => expect(res).toEqual([]));
    const req = http.expectOne(adminBase);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('create() POSTs the request body', () => {
    const body: ProductRequest = {
      name: 'New', description: null, mrpCents: 100, sellPriceCents: 80,
      currency: 'INR', cgstRate: 0, sgstRate: 0, stockQty: 1,
      measurement: null, productType: 'Beverages', productSubType: 'Honey',
      imageUrl: null, active: true,
    };
    service.create(body).subscribe();
    const req = http.expectOne(adminBase);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush(sample);
  });

  it('update(id, req) PUTs to /api/admin/products/{id}', () => {
    service.update(1, { ...sample } as any).subscribe();
    const req = http.expectOne(`${adminBase}/1`);
    expect(req.request.method).toBe('PUT');
    req.flush(sample);
  });

  it('delete(id) DELETEs /api/admin/products/{id}', () => {
    service.delete(1).subscribe();
    const req = http.expectOne(`${adminBase}/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('uploadImage() POSTs multipart form data', () => {
    const file = new File([new Uint8Array([1, 2])], 'a.png', { type: 'image/png' });
    service.uploadImage(file).subscribe();
    const req = http.expectOne(`${environment.apiBaseUrl}/admin/uploads`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body instanceof FormData).toBeTrue();
    req.flush({ url: '/u/x.png', filename: 'x.png', size: 2, contentType: 'image/png' });
  });

  it('listProductTypes() GETs /api/admin/products/types', () => {
    service.listProductTypes().subscribe((res) => expect(res).toEqual(['Beverages', 'Snacks']));
    const req = http.expectOne(`${adminBase}/types`);
    expect(req.request.method).toBe('GET');
    req.flush(['Beverages', 'Snacks']);
  });

  it('listProductSubTypes() without type GETs /api/admin/products/sub-types', () => {
    service.listProductSubTypes().subscribe((res) => expect(res).toEqual(['Honey']));
    const req = http.expectOne((r) =>
      r.url === `${adminBase}/sub-types` && !r.params.has('type'),
    );
    expect(req.request.method).toBe('GET');
    req.flush(['Honey']);
  });

  it('listProductSubTypes(type) appends ?type= filter', () => {
    service.listProductSubTypes('Beverages').subscribe((res) => expect(res).toEqual(['Honey']));
    const req = http.expectOne((r) =>
      r.url === `${adminBase}/sub-types` && r.params.get('type') === 'Beverages',
    );
    expect(req.request.method).toBe('GET');
    req.flush(['Honey']);
  });
});
