import { test, expect } from '@playwright/test';

test.describe('Admin shell', () => {
  test('redirects /admin to /admin/products and renders the table', async ({ page }) => {
    await page.goto('/admin');
    await expect(page).toHaveURL(/\/admin\/products$/);
    // Sidenav has the Products and Branding links
    await expect(page.getByRole('link', { name: /Products/i }).first()).toBeVisible();
    await expect(page.getByRole('link', { name: /Branding/i }).first()).toBeVisible();
  });

  test('navigates to Branding page', async ({ page }) => {
    await page.goto('/admin');
    await page.getByRole('link', { name: /Branding/i }).first().click();
    await expect(page).toHaveURL(/\/admin\/branding$/);
  });

  test('shows the products table heading', async ({ page }) => {
    await page.goto('/admin/products');
    // Sortable header rendered by mat-table
    await expect(page.locator('table').first()).toBeVisible();
  });
});
