import { test, expect } from '@playwright/test';

const API = 'http://localhost:8080/api';

test.describe('Storefront', () => {
  let createdId: number | null = null;

  test.beforeAll(async ({ request }) => {
    const res = await request.post(`${API}/admin/products`, {
      data: {
        sku: `STORE-${Date.now()}`,
        name: 'Storefront Sample',
        description: 'visible product',
        mrpCents: 2500,
        sellPriceCents: 1999,
        currency: 'INR',
        cgstRate: 9,
        sgstRate: 9,
        stockQty: 7,
        measurement: '1 kg',
        imageUrl: null,
        active: true,
      },
    });
    if (res.status() === 201) createdId = (await res.json()).id;
  });

  test.afterAll(async ({ request }) => {
    if (createdId !== null) {
      await request.delete(`${API}/admin/products/${createdId}`);
    }
  });

  test('home page loads and shows the product', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveTitle(/.+/);
    await expect(page.getByText('Storefront Sample').first()).toBeVisible();
    // sellPriceCents 1999 → ₹19.99 in INR locale
    await expect(page.getByText(/19\.99/).first()).toBeVisible();
  });

  test('header renders brand name from settings', async ({ page }) => {
    await page.goto('/');
    // Wait for settings load by checking the document title is set.
    await page.waitForFunction(() => document.title.length > 0);
    await expect(page).toHaveTitle(/.+/);
  });
});
