# --- Build stage ---------------------------------------------------------
FROM node:20-alpine AS build
WORKDIR /workspace

# Install deps first (better layer caching).
COPY package.json package-lock.json* ./
RUN npm install --no-audit --no-fund

# Build the Angular app for production.
COPY . .
RUN npx --yes ng build --configuration=production

# --- Runtime stage -------------------------------------------------------
FROM nginx:1.27-alpine AS runtime

# Custom nginx config: SPA fallback + reverse-proxy /api -> backend:8080
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy built bundle. Angular 18 application builder writes to dist/<name>/browser.
COPY --from=build /workspace/dist/ecommerce-frontend/browser /usr/share/nginx/html

EXPOSE 80
