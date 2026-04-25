import { ChangeDetectionStrategy, Component, ViewChild, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatSidenavModule, MatSidenav } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatToolbarModule } from '@angular/material/toolbar';
import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [
    CommonModule, RouterOutlet, RouterLink, RouterLinkActive,
    MatSidenavModule, MatListModule, MatIconModule, MatButtonModule, MatToolbarModule,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './admin-layout.component.html',
  styleUrl: './admin-layout.component.scss',
})
export class AdminLayoutComponent {
  private readonly breakpoints = inject(BreakpointObserver);

  @ViewChild(MatSidenav) sidenav?: MatSidenav;

  /** True on desktop (\u22651024px), used to pick "side" vs "over" mode. */
  readonly isDesktop = signal(true);

  readonly nav: { label: string; icon: string; link: string }[] = [
    { label: 'Products', icon: 'inventory_2', link: '/admin/products' },
    { label: 'Branding', icon: 'palette', link: '/admin/branding' },
  ];

  constructor() {
    // Mirror the breakpoint into a signal so the template re-renders.
    this.breakpoints.observe(['(min-width: 1024px)'])
      .subscribe((state) => this.isDesktop.set(state.matches));
  }

  closeIfMobile(): void {
    if (!this.isDesktop()) this.sidenav?.close();
  }
}
