import { defineConfig, devices } from '@playwright/test';

/**
 * Playwright config for E2E/functional tests against the dockerized stack.
 * Frontend: http://localhost:4200 (nginx + Angular bundle)
 * Backend:  http://localhost:8080 (Spring Boot)
 *
 * Both must already be up (`docker compose up -d`) before running:
 *   npx playwright test
 */
export default defineConfig({
  testDir: './e2e',
  timeout: 30_000,
  expect: { timeout: 5_000 },
  fullyParallel: false,
  retries: 0,
  workers: 1,
  reporter: [['list'], ['html', { open: 'never', outputFolder: 'playwright-report' }]],
  use: {
    baseURL: 'http://localhost:4200',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    video: 'off',
    headless: true,
  },
  projects: [
    {
      name: 'chromium',
      use: {
        ...devices['Desktop Chrome'],
        launchOptions: {
          executablePath:
            process.env['PLAYWRIGHT_CHROME'] ||
            'C:\\Users\\112787\\.cache\\puppeteer\\chrome\\win64-147.0.7727.57\\chrome-win64\\chrome.exe',
        },
      },
    },
  ],
});
