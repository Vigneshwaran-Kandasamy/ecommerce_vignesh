import { ChangeDetectionStrategy, Component, OnInit, computed, effect, inject } from '@angular/core';
import { CommonModule, DOCUMENT } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { AppSettingsService } from './core/services/app-settings.service';
import { ensureGoogleFontLoaded, fontStackFor } from './core/branding/font-catalog';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule, RouterOutlet, RouterLink, RouterLinkActive,
    MatButtonModule, MatIconModule,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',
})
export class AppComponent implements OnInit {
  private readonly settingsSvc = inject(AppSettingsService);
  private readonly document = inject(DOCUMENT);

  readonly brandName = this.settingsSvc.brandName;
  readonly brandLogoUrl = this.settingsSvc.brandLogoUrl;
  readonly brandFont = this.settingsSvc.brandFont;
  readonly brandFontSize = this.settingsSvc.brandFontSize;
  readonly brandColor = this.settingsSvc.brandColor;
  readonly brandLogoSize = this.settingsSvc.brandLogoSize;
  readonly brandLogoShape = this.settingsSvc.brandLogoShape;
  readonly brandLogoShapeClass = computed(() => `logo-shape--${this.brandLogoShape() ?? 'square'}`);
  readonly brandFontStack = computed(() => fontStackFor(this.brandFont()));
  readonly currentYear = new Date().getFullYear();

  constructor() {
    // Reactively sync the document title and favicon with the live settings.
    effect(() => {
      const name = this.brandName();
      if (name) this.document.title = name;
      const fav = this.settingsSvc.faviconUrl();
      const link = this.document.getElementById('app-favicon') as HTMLLinkElement | null;
      if (link) link.href = fav || 'favicon.ico';
    });

    // Lazy-load the configured Google Font whenever it changes.
    effect(() => ensureGoogleFontLoaded(this.document, this.brandFont()));

    // Expose the brand colour as a CSS custom property so any component can opt
    // in via `color: var(--brand-color, <fallback>)`. Removed when unset so the
    // fallback applies cleanly.
    effect(() => {
      const c = this.brandColor();
      const root = this.document.documentElement;
      if (c) root.style.setProperty('--brand-color', c);
      else root.style.removeProperty('--brand-color');
    });
  }

  ngOnInit(): void {
    this.settingsSvc.load().subscribe({ error: () => { /* keep defaults */ } });
  }
}
