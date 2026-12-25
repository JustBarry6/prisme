# ADR-0008: Frontend architecture

- Status: Accepted
- Date: 2026-11-27

## Context

The Angular application serves four roles with different screens. It should mirror the backend's bounded contexts, stay maintainable as features grow and allow splitting into micro frontends later.

## Decision

- **Structure:** `core/` (authentication, HTTP interceptors, configuration, layout), `shared/` (models, small reusable UI components, pipes, utils) and `features/` (`claims`, `workflow`, `documents`, `assistant`, `dashboard`, `admin`). A component used by several features lives in `shared/ui`, one used inside a feature in `features/<feature>/ui`.
- **Independent features:** a feature may import `core` and `shared`, never another feature. ESLint (`eslint-plugin-boundaries`) fails the build otherwise. The claim page is composed in `app.routes.ts` from lazy loaded child routes of four features, so no feature needs to know another.
- **State with Signals, HTTP with RxJS:** one API service per resource returns Observables; components hold state in signals and load data with `rxResource`. Route parameters are bound to component inputs.
- **Standalone, OnPush, zoneless:** every component is standalone and uses `OnPush` (enforced by lint).
- **Runtime configuration:** `config.json` is loaded before bootstrap and rendered from environment variables (dev script, container entrypoint), so one build runs in every environment.
- **Design system:** Material 3 theme plus tokens for spacing, shape, elevation and motion (`src/styles`), see [frontend-design-system.md](../frontend-design-system.md).

## Consequences

- Features can be developed, tested and lazy loaded in isolation; each `loadChildren` is a natural micro frontend boundary.
- Small duplication is accepted between features (for example each has its own API service) instead of coupling them.

## Alternatives considered

- **NgRx store:** powerful, but heavy for mostly request scoped state; signals and resources cover the needs.
- **Nx monorepo with libraries per feature:** stronger boundaries, more tooling; ESLint boundaries give the same rule with the default Angular CLI.
