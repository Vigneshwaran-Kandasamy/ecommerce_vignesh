import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';

import { ProductListComponent } from './product-list.component';
import { Product } from '../../../core/models/product.model';
import { environment } from '../../../../environments/environment';

describe('ProductListComponent', () => {
  let fixture: ComponentFixture<ProductListComponent>;
  let component: ProductListComponent;
  let http: HttpTestingController;

  const sample: Product = {
    id: 1, sku: 'S-1', name: 'Widget', description: null,
    mrpCents: 1500, sellPriceCents: 1200, currency: 'INR',
    cgstRate: 0, sgstRate: 0, stockQty: 3, measurement: null,
    productType: null, productSubType: null,
    imageUrl: null, active: true,
    createdAt: '2024-01-01T00:00:00Z', updatedAt: '2024-01-02T00:00:00Z',
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProductListComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideAnimationsAsync(),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ProductListComponent);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('creates the component', () => {
    expect(component).toBeTruthy();
  });

  it('loads products on init and stores them in the signal', () => {
    fixture.detectChanges();
    const req = http.expectOne(`${environment.apiBaseUrl}/products`);
    req.flush([sample]);
    expect(component.items()).toEqual([sample]);
    expect(component.loading()).toBeFalse();
    expect(component.error()).toBeNull();
  });

  it('captures the error and clears loading on HTTP failure', () => {
    fixture.detectChanges();
    const req = http.expectOne(`${environment.apiBaseUrl}/products`);
    req.flush({ message: 'boom' }, { status: 500, statusText: 'Server Error' });
    expect(component.loading()).toBeFalse();
    expect(component.error()).toBe('boom');
  });
});
