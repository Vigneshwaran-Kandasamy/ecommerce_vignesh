-- Initial demo catalogue so the storefront has something to render.
INSERT INTO products (sku, name, description, price_cents, currency, stock_qty, image_url, active) VALUES
  ('SKU-001', 'Wireless Headphones', 'Over-ear bluetooth headphones with 30h battery life and active noise cancellation.',  7999, 'USD',  20, 'https://placehold.co/400x300?text=Headphones',   TRUE),
  ('SKU-002', 'Mechanical Keyboard', '87-key tenkeyless mechanical keyboard with hot-swappable switches and RGB backlight.', 12999, 'USD',  10, 'https://placehold.co/400x300?text=Keyboard',     TRUE),
  ('SKU-003', 'USB-C Cable',         'Braided 2 m USB-C to USB-C cable, 100W Power Delivery, 10 Gbps.',                       999, 'USD', 100, 'https://placehold.co/400x300?text=USB-C+Cable', TRUE),
  ('SKU-004', 'Webcam 1080p',        'Full HD webcam with built-in stereo microphone and privacy shutter.',                  3999, 'USD',  25, 'https://placehold.co/400x300?text=Webcam',       TRUE),
  ('SKU-005', 'Laptop Stand',        'Aluminium adjustable laptop stand, supports up to 17-inch laptops.',                   2499, 'USD',  50, 'https://placehold.co/400x300?text=Laptop+Stand', TRUE);
