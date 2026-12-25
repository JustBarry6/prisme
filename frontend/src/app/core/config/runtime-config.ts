import { InjectionToken } from '@angular/core';

/**
 * Configuration loaded at startup from /config.json, so the same build runs in every environment.
 */
export interface RuntimeConfig {
  apiBaseUrl: string;
  /** ISO 4217 code of the currency in which claims are reported. */
  currency: string;
  auth: {
    issuer: string;
    clientId: string;
    scope: string;
  };
  assistant: {
    pollIntervalMs: number;
  };
  /** Upload limits shown to the user; the backend validates them again. */
  documents: {
    acceptedContentTypes: string[];
    maxFileSizeBytes: number;
  };
}

export const RUNTIME_CONFIG = new InjectionToken<RuntimeConfig>('RUNTIME_CONFIG');

export const RUNTIME_CONFIG_URL = '/config.json';

export async function loadRuntimeConfig(): Promise<RuntimeConfig> {
  const response = await fetch(RUNTIME_CONFIG_URL, { cache: 'no-store' });
  if (!response.ok) {
    throw new Error(`Runtime configuration could not be loaded (HTTP ${response.status})`);
  }
  return (await response.json()) as RuntimeConfig;
}
