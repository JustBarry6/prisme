// Development proxy: the browser talks to the dev server only, API calls are forwarded to the backend.
// This mirrors the production setup where nginx proxies /api, so no CORS configuration is needed.
import { existsSync } from 'node:fs';

const envFile = new URL('../.env', import.meta.url);
if (existsSync(envFile)) {
  process.loadEnvFile(envFile);
}

export default {
  '/api': {
    target: `http://localhost:${process.env.BACKEND_PORT}`,
    secure: false,
  },
};
