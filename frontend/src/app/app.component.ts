import { ChangeDetectionStrategy, Component, OnInit, effect, inject } from '@angular/core';
import { CommonModule, DOCUMENT } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { AppSettingsService } from './core/services/app-settings.service';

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

  constructor() {
    // Reactively sync the document title and favicon with the live settings.
    effect(() => {
      const name = this.brandName();
      if (name) this.document.title = name;
      const fav = this.settingsSvc.faviconUrl();
      const link = this.document.getElementById('app-favicon') as HTMLLinkElement | null;
      if (link) link.href = fav || 'favicon.ico';
    });
  }

  ngOnInit(): void {
    this.settingsSvc.load().subscribe({ error: () => { /* keep defaults */ } });
  }
}
