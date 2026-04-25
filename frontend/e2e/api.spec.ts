import { test, expect, request } from '@playwright/test';

const API = 'http://localhost:8080/api';

test.describe('Backend API smoke', () => {
  test('GET /api/health reports UP', async ({ request }) => {
    const res = await request.get(`${API}/health`);
    expect(res.ok()).toBeTruthy();
    const body = await res.json();
    expect(body.status).toBe('UP');
    expect(body.service).toBe('ecommerce-backend');
  });

  test('GET /api/products returns array', async ({ request }) => {
    const res = await request.get(`${API}/products`);
    expect(res.ok()).toBeTruthy();
    expect(Array.isArray(await res.json())).toBeTruthy();
  });

  test('GET /api/settings returns brandName', async ({ request }) => {
    const res = await request.get(`${API}/settings`);
    expect(res.ok()).toBeTruthy();
    const body = await res.json();
    expect(typeof body.brandName).toBe('string');
    expect(body.brandName.length).toBeGreaterThan(0);
  });

  test('Admin product CRUD round-trip', async ({ request }) => {
    const sku = `E2E-${Date.now()}`;
    const create = await request.post(`${API}/admin/products`, {
      data: {
        sku,
        name: 'E2E Widget',
        description: 'created by playwright',
        mrpCents: 2500,
        sellPriceCents: 2000,
        currency: 'INR',
        cgstRate: 9,
        sgstRate: 9,
        stockQty: 4,
        measurement: '500 g',
        imageUrl: null,
        active: true,
      },
    });
    expect(create.status()).toBe(201);
    const created = await create.json();
    expect(created.sku).toBe(sku);

    const get = await request.get(`${API}/products/${created.id}`);
    expect(get.ok()).toBeTruthy();

    const update = await request.put(`${API}/admin/products/${created.id}`, {
      data: { ...created, name: 'E2E Updated' },
    });
    expect(update.ok()).toBeTruthy();
    expect((await update.json()).name).toBe('E2E Updated');

    const del = await request.delete(`${API}/admin/products/${created.id}`);
    expect(del.status()).toBe(204);

    const gone = await request.get(`${API}/products/${created.id}`);
    expect(gone.status()).toBe(404);
  });

  test('Duplicate SKU returns 409', async ({ request }) => {
    const sku = `DUP-${Date.now()}`;
    const body = {
      sku, name: 'Dup', description: null,
      mrpCents: 100, sellPriceCents: 80, currency: 'INR',
      cgstRate: 0, sgstRate: 0, stockQty: 1,
      measurement: null, imageUrl: null, active: true,
    };
    const first = await request.post(`${API}/admin/products`, { data: body });
    expect(first.status()).toBe(201);
    const id = (await first.json()).id;

    const second = await request.post(`${API}/admin/products`, { data: body });
    expect(second.status()).toBe(409);

    await request.delete(`${API}/admin/products/${id}`);
  });

  test('Validation failure returns 400', async ({ request }) => {
    const res = await request.post(`${API}/admin/products`, {
      data: { name: '', currency: 'X', mrpCents: 0, sellPriceCents: 0, stockQty: 0 },
    });
    expect(res.status()).toBe(400);
  });
});
