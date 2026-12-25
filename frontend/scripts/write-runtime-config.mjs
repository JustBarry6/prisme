// Generates public/config.json for local development from runtime-config.template.json and the root .env file.
// In the Docker image the same template is rendered by the container entrypoint, so the build stays
// environment independent ("build once, deploy anywhere").
import { existsSync, readFileSync, writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const root = fileURLToPath(new URL('..', import.meta.url));
const envFile = `${root}../.env`;
if (existsSync(envFile)) {
  process.loadEnvFile(envFile);
}

const template = readFileSync(`${root}runtime-config.template.json`, 'utf8');
const rendered = template.replace(/\$\{(\w+)}/g, (_, name) => {
  const value = process.env[name];
  if (value === undefined) {
    throw new Error(`Environment variable ${name} is required to render the runtime configuration`);
  }
  return value;
});

writeFileSync(`${root}public/config.json`, rendered);
console.log('Runtime configuration written to public/config.json');
