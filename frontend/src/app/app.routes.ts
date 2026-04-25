import { Routes } from '@angular/router';

/**
 * Route table. Feature pages are lazy-loaded as standalone components.
 */
export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./features/catalog/product-list/product-list.component').then(
        (m) => m.ProductListComponent,
      ),
  },
  {
    path: 'admin',
    loadComponent: () =>
      import('./features/admin/admin-layout/admin-layout.component').then(
        (m) => m.AdminLayoutComponent,
      ),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'products' },
      {
        path: 'products',
        loadComponent: () =>
          import('./features/admin/admin-product-list/admin-product-list.component').then(
            (m) => m.AdminProductListComponent,
          ),
      },
      {
        path: 'branding',
        loadComponent: () =>
          import('./features/admin/branding/branding.component').then(
            (m) => m.BrandingComponent,
          ),
      },
    ],
  },
  // Future routes (uncomment as the features land):
  // { path: 'cart', loadComponent: () => import('./features/cart/...') },
  // { path: 'login', loadComponent: () => import('./features/auth/...') },
  { path: '**', redirectTo: '' },
];
