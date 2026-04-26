# Product Sales Modes — Design

Companion to [`DESIGN.md`](./DESIGN.md). Defines how a single `Product`
can be sold in three fundamentally different shapes, end-to-end
(database → backend → admin form → storefront → cart → order).

## 1. Goals

Support three real-world selling shapes with one coherent model:

1. **EACH** — discrete, indivisible units (e.g. a computer sold as 1, 2,
   3 pcs). This is today's behaviour and must remain unchanged for
   existing products.
2. **LOOSE** — sold by a continuous measure (e.g. pulses by weight,
   honey by volume). Admin sets a step (e.g. 100 g) and the customer
   picks how many steps (1×, 2×, … 6×). Inventory is tracked in a
   fine-grained base unit (g or ml).
3. **VARIANT** — one product with multiple fixed pack sizes (e.g.
   honey 250 ml / 500 ml / 750 ml / 1 L). Each size is its own SKU
   with its own price, stock, and optional image. The customer picks a
   variant before adding to cart.

Non-goals (deferred):

- Tracking purchase packs separately ("received 5 sacks of 10 kg" → +50 kg).
  Column is reserved but no UI in v1.
- Per-variant tax rates. GST stays at the product level.
- Real payment gateway integration (the cart still uses `NoopPaymentGateway`).

## 2. Sale-mode summary

| Mode | Stock unit | Price field(s) | Customer picks | Cart line carries |
|------|------------|----------------|----------------|-------------------|
| EACH | integer count | `mrp_cents`, `sell_price_cents` on product | integer qty | `productId, qty` |
| LOOSE | base units (g/ml), integer | `price_per_base_unit_cents` on product | step count (1..N) | `productId, qty=stepCount × stepBaseQty, unit` |
| VARIANT | integer per variant | per-variant `mrp_cents`, `sell_price_cents` | variantId + integer qty | `productId, variantId, qty` |

## 3. Data model

### 3.1 `products` — additive changes (Flyway V13)

```
sale_mode                     VARCHAR(16)  NOT NULL DEFAULT 'EACH'
                              CHECK (sale_mode IN ('EACH','LOOSE','VARIANT'))
-- LOOSE-only (NULL otherwise; CHECK enforces this):
base_unit                     VARCHAR(8)            -- 'g' | 'ml'
price_per_base_unit_cents     BIGINT                -- e.g. 6 = ₹0.06/g = ₹60/kg
stock_base_qty                BIGINT                -- inventory in base_unit
step_base_qty                 BIGINT                -- step the customer picks (e.g. 100)
max_step_count                INT                   -- upper bound on step picker (default 6)
-- Reserved for future "purchase pack" helper, NULL in v1:
pack_base_qty                 BIGINT
```

For `EACH` mode, `mrp_cents`/`sell_price_cents`/`stock_qty` keep their
current meaning. For `VARIANT` mode, those three columns on `products`
are ignored (variants own them); the API will report the **cheapest
variant** as a derived `displaySellPriceCents` so list pages stay simple.

### 3.2 `product_variants` — new table (Flyway V13)

```
id              BIGSERIAL PRIMARY KEY
product_id      BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE
label           VARCHAR(120) NOT NULL          -- e.g. "250 ml", "1 L"
sku             VARCHAR(64)  NOT NULL UNIQUE
mrp_cents       BIGINT NOT NULL CHECK (mrp_cents >= 0)
sell_price_cents BIGINT NOT NULL CHECK (sell_price_cents >= 0)
stock_qty       INT    NOT NULL CHECK (stock_qty >= 0)
measurement     VARCHAR(64)                    -- mirrors product.measurement
image_url       VARCHAR(1024)                  -- optional; falls back to product
sort_order      INT    NOT NULL DEFAULT 0
active          BOOLEAN NOT NULL DEFAULT TRUE
created_at      TIMESTAMP NOT NULL DEFAULT NOW()
updated_at      TIMESTAMP NOT NULL DEFAULT NOW()

INDEX (product_id, sort_order)
```

### 3.3 Mode-change rules

The admin can switch `sale_mode` at any time, with a confirm dialog
that explains the side-effects. Past orders are unaffected because
order lines snapshot price/label/unit (see §6.2).

| From → To | Side-effect on save |
|-----------|--------------------|
| EACH → LOOSE | `mrp_cents`, `sell_price_cents`, `stock_qty` cleared. Admin must fill `base_unit`, `price_per_base_unit_cents`, `stock_base_qty`, `step_base_qty`. |
| EACH → VARIANT | Product price/stock cleared. At least one variant required. |
| LOOSE → EACH | LOOSE columns cleared. Admin must fill product price + stock. |
| LOOSE → VARIANT | LOOSE columns cleared. At least one variant required. |
| VARIANT → EACH | All variants deleted. Admin must fill product price + stock. |
| VARIANT → LOOSE | All variants deleted. Admin must fill LOOSE fields. |

The backend `ProductService` validates required fields per mode and
deletes/zeroes the irrelevant columns in a single transaction. Existing
order_items remain valid because they hold their own snapshotted data.

## 4. Backend API

Base path `/api` as per `DESIGN.md` §6.

### 4.1 Product DTO additions (response)

```jsonc
{
  // existing fields unchanged...
  "saleMode": "EACH" | "LOOSE" | "VARIANT",
  "baseUnit": "g" | "ml" | null,
  "pricePerBaseUnitCents": 6,            // LOOSE only
  "stockBaseQty": 9500,                  // LOOSE only
  "stepBaseQty": 100,                    // LOOSE only
  "maxStepCount": 6,                     // LOOSE only
  "displaySellPriceCents": 4990,         // derived: EACH=sell, LOOSE=step×ppu, VARIANT=min(variant.sell)
  "variants": [                          // VARIANT only; [] for others
    { "id": 12, "label": "250 ml", "sku": "HON-250", "mrpCents": 19900,
      "sellPriceCents": 17900, "stockQty": 24, "measurement": "250 ml",
      "imageUrl": null, "sortOrder": 0, "active": true }
  ]
}
```

### 4.2 Product request (admin create/update)

`POST /api/admin/products` and `PUT /api/admin/products/{id}` accept
the full union; the service rejects fields that don't belong to the
chosen `saleMode`.

```jsonc
{
  "saleMode": "VARIANT",
  // EACH-only: mrpCents, sellPriceCents, stockQty (ignored for LOOSE/VARIANT)
  // LOOSE-only: baseUnit, pricePerBaseUnitCents, stockBaseQty,
  //             stepBaseQty, maxStepCount
  // VARIANT-only: variants: [{ label, sku, mrpCents, sellPriceCents,
  //                            stockQty, measurement, imageUrl, sortOrder, active }]
  // Always: name, description, currency, cgstRate, sgstRate,
  //         productType, productSubType, imageUrl, active, measurement
}
```

Variants are managed inline with the product (no separate endpoints in
v1). On update, the request lists the **complete desired set**: the
service diffs against the DB and inserts/updates/deletes accordingly.
A delete auto-converts to `active = false` if any past order references
the variant, so order history stays intact.

### 4.3 Public read endpoints

- `GET /api/products` returns the full DTO above (variants inlined).
- `GET /api/products/{id}` same shape.
- `displaySellPriceCents` is computed in the mapper; the storefront
  uses it for card prices and "from ₹X" badges.

## 5. Admin UX — New/Edit Product dialog

A **mode chooser** (`mat-button-toggle-group`) sits at the top of the
dialog, above all existing fields:

```
[ Each ] [ Loose ] [ Variants ]
```

The form re-renders the relevant section underneath. Common fields
(name, description, type/sub-type, GST, image, measurement label,
active toggle, currency) stay visible for all modes.

### 5.1 EACH section (today's fields, unchanged)

MRP, sell price, stock qty.

### 5.2 LOOSE section

| Field | Control | Notes |
|-------|---------|-------|
| Base unit | `mat-select` (g, ml) | Drives the unit suffix on price/stock/step inputs. |
| Price per base unit (₹) | numeric input | Stored as `price_per_base_unit_cents` (× 100). A read-only helper line shows the equivalent "per kg / per L". |
| Step quantity | numeric input + unit suffix | E.g. 100 g. Customer-facing step. |
| Max step count | numeric input (default 6) | Caps the picker on the storefront. |
| Stock on hand | numeric input + unit suffix | In base units. |

### 5.3 VARIANT section

A `mat-table` of variants with these columns: **Label, SKU, MRP, Sell
price, Stock, Measurement, Active, Actions (edit/remove)**, plus an
**"Add variant"** button below the table. Each row is editable inline
using the same controls as EACH for price/stock. Rows can be reordered
(drag handle → updates `sortOrder`). At least one variant must exist
before save is enabled.

Variant image is optional and reuses `<app-image-upload-crop>` in a
small popover; if blank the storefront falls back to the product image.

### 5.4 Mode-change confirm dialog

When the user changes the toggle and a) any mode-specific field
already holds data, or b) the product is being edited, show a
`ConfirmDialog`:

> Switching this product from **Variants** to **Each** will delete its
> 4 variants. Past orders for those variants are not affected. Continue?

Cancel → revert the toggle. Confirm → form rebuilds for the new mode
with prior fields cleared.

## 6. Storefront UX

### 6.1 Product card (list)

| Mode | Price shown | CTA |
|------|-------------|-----|
| EACH | `sellPriceCents` (strike MRP if different) | "Add to cart" + integer qty |
| LOOSE | "₹X / kg" (or per L) | "Choose quantity" → details page |
| VARIANT | "from ₹X" (cheapest active variant) | "Choose size" → details page |

### 6.2 Product details page

- **EACH**: numeric qty input + "Add to cart".
- **LOOSE**: a step × count picker — large `−` / value / `+` buttons
  capped at `maxStepCount`. Live total = `count × stepBaseQty ×
  pricePerBaseUnitCents`. A unit toggle (g ↔ kg) is display-only.
- **VARIANT**: a `mat-chip-listbox` of active variants ordered by
  `sortOrder`. Selecting one updates price, image, and stock display.
  "Add to cart" disabled until a variant is selected.

## 7. Cart & checkout

### 7.1 Cart line item (client + server)

```ts
interface CartLine {
  productId: number;
  variantId?: number | null;   // VARIANT mode only
  qty: number;                 // integer count for EACH/VARIANT;
                               // total base units for LOOSE (= stepCount × stepBaseQty)
  unit?: string | null;        // 'g' / 'ml' for LOOSE; null otherwise
  unitLabel: string;           // "1 pcs" | "500 ml" | "100 g"  (snapshot)
  unitPriceCents: number;      // EACH/VARIANT: sell_price_cents;
                               // LOOSE: pricePerBaseUnitCents × stepBaseQty
  lineTotalCents: number;      // unitPriceCents × (LOOSE: stepCount; else: qty)
}
```

The cart lives in a client-side service (signal-backed, persisted to
`localStorage`). On checkout the client posts the lines to
`POST /api/orders`; the server **re-prices** every line from the DB
and rejects the order on any mismatch greater than the snapshot value
(stale price/stock). Stock is decremented atomically inside the order
transaction.

### 7.2 Order item — DB snapshot fields

`order_items` (Flyway in the order-module step) carries:

```
product_id, variant_id NULL, label_snapshot, sku_snapshot,
unit_snapshot ('pcs'|'g'|'ml'), qty, unit_price_cents, line_total_cents,
cgst_rate_snapshot, sgst_rate_snapshot
```

This guarantees that historical orders render correctly even after a
product's `saleMode` changes or variants are removed.

## 8. Backwards compatibility

- All existing rows backfill to `sale_mode = 'EACH'`. Their
  `mrp_cents` / `sell_price_cents` / `stock_qty` keep working.
- Existing API consumers see new fields they can ignore; required
  fields and types of existing fields are unchanged.
- Existing admin UI continues to function until the mode chooser is
  added; LOOSE/VARIANT sections are purely additive.

## 9. Implementation plan (phased)

Each phase ends with green tests before the next starts.

1. **DB**: Flyway V13 — add columns + `product_variants` table.
2. **Backend domain**: `SaleMode` enum, `ProductVariant` entity +
   repo, extend `Product` entity.
3. **Backend service/API**: mode-aware validation, variant
   diff-on-save, mode-change cleanup, mapper computes
   `displaySellPriceCents`. Update existing controller tests.
4. **Frontend models/service**: extend `Product` model + service.
5. **Admin form**: mode toggle, LOOSE section, Variants table,
   confirm dialog on mode change. Update component spec.
6. **Storefront**: mode-aware product card + details page (chips
   for variants, step×count picker for loose).
7. **Cart**: client-side cart service + cart page + checkout page
   (no payment).
8. **Order module**: `Order`/`OrderItem` entities + Flyway,
   `POST /api/orders` re-pricing & stock decrement using
   `NoopPaymentGateway`, `GET /api/orders/me`,
   `GET /api/admin/orders`. Tests.

## 10. Out of scope (tracked for future)

- Purchase-pack helper using the reserved `pack_base_qty` column.
- Per-variant tax rates.
- Variant-level images requiring crop ratios different from product.
- Stock reservations (current model decrements at order placement).
- Real payment gateway (slot already exists via `PaymentGateway`).
