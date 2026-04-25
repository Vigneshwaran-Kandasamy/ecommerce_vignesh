import { ChangeDetectionStrategy, Component, OnInit, ViewChild, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { firstValueFrom } from 'rxjs';

import { Product, ProductRequest } from '../../../core/models/product.model';
import { ProductService } from '../../../core/services/product.service';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { ConfirmDialogComponent } from '../../../shared/confirm-dialog/confirm-dialog.component';
import { ProductFormDialogComponent } from '../product-form-dialog/product-form-dialog.component';

@Component({
  selector: 'app-admin-product-list',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatButtonModule,
    MatIconModule,
    MatChipsModule,
    MatProgressBarModule,
    MatTooltipModule,
    MatDialogModule,
    MatSnackBarModule,
    MoneyPipe,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './admin-product-list.component.html',
  styleUrl: './admin-product-list.component.scss',
})
export class AdminProductListComponent implements OnInit {
  private readonly products = inject(ProductService);
  private readonly dialog = inject(MatDialog);
  private readonly snack = inject(MatSnackBar);

  readonly displayed = ['sku', 'name', 'mrp', 'sellPrice', 'gst', 'stock', 'measurement', 'active', 'actions'];
  readonly dataSource = new MatTableDataSource<Product>([]);
  readonly loading = signal(true);

  @ViewChild(MatPaginator) paginator?: MatPaginator;
  @ViewChild(MatSort) sort?: MatSort;

  ngOnInit(): void {
    this.load();
  }

  ngAfterViewInit(): void {
    if (this.paginator) this.dataSource.paginator = this.paginator;
    if (this.sort) this.dataSource.sort = this.sort;
  }

  load(): void {
    this.loading.set(true);
    this.products.adminList().subscribe({
      next: (list) => {
        this.dataSource.data = list;
        if (this.paginator) this.dataSource.paginator = this.paginator;
        if (this.sort) this.dataSource.sort = this.sort;
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.snack.open(err?.error?.message ?? 'Failed to load products', 'Dismiss', { duration: 4000 });
      },
    });
  }

  openCreate(): void {
    this.openForm(null);
  }

  openEdit(p: Product): void {
    this.openForm(p);
  }

  private async openForm(product: Product | null): Promise<void> {
    const result = await firstValueFrom(
      this.dialog
        .open(ProductFormDialogComponent, { data: { product }, autoFocus: 'first-tabbable' })
        .afterClosed(),
    );
    if (!result) return;
    if (product) this.save(product.id, result, 'updated');
    else this.save(null, result, 'created');
  }

  private save(id: number | null, req: ProductRequest, verb: 'created' | 'updated'): void {
    const op$ = id ? this.products.update(id, req) : this.products.create(req);
    op$.subscribe({
      next: () => {
        this.snack.open(`Product ${verb}`, 'OK', { duration: 2500 });
        this.load();
      },
      error: (err) => {
        const msg = err?.error?.message ?? `Failed to ${verb === 'created' ? 'create' : 'update'} product`;
        this.snack.open(msg, 'Dismiss', { duration: 5000 });
      },
    });
  }

  async delete(p: Product): Promise<void> {
    const confirmed = await firstValueFrom(
      this.dialog
        .open(ConfirmDialogComponent, {
          data: {
            title: `Delete "${p.name}"?`,
            message: 'This will permanently remove the product. This action cannot be undone.',
            confirmLabel: 'Delete',
            danger: true,
          },
        })
        .afterClosed(),
    );
    if (!confirmed) return;
    this.products.delete(p.id).subscribe({
      next: () => {
        this.snack.open('Product deleted', 'OK', { duration: 2500 });
        this.load();
      },
      error: (err) =>
        this.snack.open(err?.error?.message ?? 'Failed to delete product', 'Dismiss', { duration: 5000 }),
    });
  }
}
