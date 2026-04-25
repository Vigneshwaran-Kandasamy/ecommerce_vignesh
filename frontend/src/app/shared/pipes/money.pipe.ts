import { Pipe, PipeTransform } from '@angular/core';

const LOCALE_BY_CURRENCY: Record<string, string> = {
  INR: 'en-IN',
  USD: 'en-US',
  EUR: 'en-IE',
  GBP: 'en-GB',
};

/**
 * Formats integer minor units (e.g. paise / cents) using Intl.NumberFormat.
 * Usage: {{ priceCents | money:currency }}
 */
@Pipe({ name: 'money', standalone: true, pure: true })
export class MoneyPipe implements PipeTransform {
  transform(valueCents: number | null | undefined, currency = 'INR', locale?: string): string {
    if (valueCents === null || valueCents === undefined || isNaN(valueCents)) {
      return '';
    }
    const cur = (currency || 'INR').toUpperCase();
    const loc = locale ?? LOCALE_BY_CURRENCY[cur] ?? 'en-US';
    return new Intl.NumberFormat(loc, { style: 'currency', currency: cur }).format(valueCents / 100);
  }
}
