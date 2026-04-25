import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { Product, ProductRequest, UploadResponse } from '../models/product.model';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/products`;
  private readonly adminBase = `${environment.apiBaseUrl}/admin/products`;
  private readonly uploadsBase = `${environment.apiBaseUrl}/admin/uploads`;

  list(): Observable<Product[]> {
    return this.http.get<Product[]>(this.base);
  }

  get(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.base}/${id}`);
  }

  adminList(): Observable<Product[]> {
    return this.http.get<Product[]>(this.adminBase);
  }

  create(req: ProductRequest): Observable<Product> {
    return this.http.post<Product>(this.adminBase, req);
  }

  update(id: number, req: ProductRequest): Observable<Product> {
    return this.http.put<Product>(`${this.adminBase}/${id}`, req);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.adminBase}/${id}`);
  }

  uploadImage(file: File): Observable<UploadResponse> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<UploadResponse>(this.uploadsBase, form);
  }

  listProductTypes(): Observable<string[]> {
    return this.http.get<string[]>(`${this.adminBase}/types`);
  }

  listProductSubTypes(type?: string | null): Observable<string[]> {
    let params = new HttpParams();
    if (type && type.trim()) params = params.set('type', type.trim());
    return this.http.get<string[]>(`${this.adminBase}/sub-types`, { params });
  }
}
