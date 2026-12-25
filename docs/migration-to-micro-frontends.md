# Splitting features into micro frontends

The Angular application is a single build today. Its features are prepared to become independently deployed micro frontends, for example with Native Federation (`@angular-architects/native-federation`).

## Why it is possible

- Features never import each other (ESLint boundaries). They depend only on `core` and `shared`.
- Every feature is loaded lazily through `loadChildren` / `loadComponent` in `app.routes.ts`, the only place that knows all features.
- Features exchange no in-memory state: they communicate through the URL (route parameters such as `:claimId`) and the backend API.
- Configuration is loaded at runtime (`config.json`), so remotes need no environment specific builds.

## Steps

1. **Extract shared code into libraries:** `core` (authentication, interceptors, configuration) and `shared` (design system, models) become versioned packages or a shared federated module, declared as singletons (one `AuthSession`, one `HttpClient` configuration).
2. **Create a remote per feature**, for example `workflow`, exposing its route file:
   ```json
   { "exposes": { "./routes": "./src/app/features/workflow/workflow.routes.ts" } }
   ```
3. **Turn the application into the shell:** replace
   ```ts
   loadChildren: () => import('./features/workflow/workflow.routes')
   ```
   by
   ```ts
   loadChildren: () => loadRemoteModule('workflow', './routes').then((m) => m.default)
   ```
   The route structure, guards and the claim page frame stay unchanged.
4. **Deploy remotes independently**; the shell reads their URLs from the federation manifest, which can itself be part of the runtime configuration.

## Trade-offs

Micro frontends make sense when several teams release features independently. They add version alignment of Angular and shared libraries, a federation manifest and more complex end-to-end testing; for a single team the current lazy loaded monolith is the better choice.
