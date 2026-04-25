import { MoneyPipe } from './money.pipe';

describe('MoneyPipe', () => {
  let pipe: MoneyPipe;

  beforeEach(() => {
    pipe = new MoneyPipe();
  });

  it('formats INR cents into Indian rupee format', () => {
    const out = pipe.transform(150000, 'INR');
    expect(out).toContain('1,500');
    expect(out).toMatch(/[₹]|INR/);
  });

  it('formats USD cents into US dollar format', () => {
    const out = pipe.transform(199, 'USD');
    expect(out).toContain('1.99');
    expect(out).toMatch(/[$]|USD/);
  });

  it('defaults to INR when currency is omitted', () => {
    const out = pipe.transform(100);
    expect(out).toMatch(/[₹]|INR/);
  });

  it('uppercases the currency code', () => {
    const out = pipe.transform(100, 'usd');
    expect(out).toMatch(/[$]|USD/);
  });

  it('returns empty string for null', () => {
    expect(pipe.transform(null)).toBe('');
  });

  it('returns empty string for undefined', () => {
    expect(pipe.transform(undefined)).toBe('');
  });

  it('returns empty string for NaN', () => {
    expect(pipe.transform(NaN)).toBe('');
  });

  it('honors an explicit locale override', () => {
    const out = pipe.transform(100000, 'USD', 'de-DE');
    expect(out).toContain('1.000');
  });
});
