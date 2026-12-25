# ADR-0001: Modular monolith with bounded contexts

- Status: Accepted
- Date: 2026-11-27

## Context

The platform covers several business capabilities (claims, workflow, documents, assistant, reporting, identity) that change for different reasons. One small team builds and runs it. Microservices from day one would bring distributed transactions, network failures, separate pipelines and operational overhead before the domain boundaries have proven themselves. A classic layered monolith on the other hand tends to become a "big ball of mud" where everything depends on everything.

## Decision

The backend is one deployable Spring Boot application, structured as a **modular monolith**:

- One top level package per bounded context: `claims`, `workflow`, `documents`, `assistant`, `reporting`, `identity`, plus a minimal `shared` kernel.
- The base package of a module is its **public API** (interfaces, events, value types). Sub packages (`domain`, `application`, `web`, `infrastructure`) are internal.
- Modules interact only through those APIs: synchronous calls to published interfaces (`ClaimLookup`, `WorkflowLauncher`, `DocumentTextProvider`) or domain events (`ClaimSubmittedEvent`, `ClaimStatusChangedEvent`).
- Each module owns a database schema and never reads another module's tables.
- **Spring Modulith** verifies the rules in a test (`ModularityTest`): no cycles, no access to internals. **ArchUnit** (`LayeringTest`) enforces the layering inside each module.

## Consequences

- Clear ownership and low coupling, while keeping the simplicity of one build, one deployment and local transactions.
- Boundary violations fail the build instead of being discovered in code review.
- Splitting a module into a service later is a mechanical change (see [migration-to-microservices.md](../migration-to-microservices.md)).
- The shared kernel must stay small; anything business specific belongs into a module.

## Alternatives considered

- **Microservices now:** rejected, the operational cost outweighs the benefit at this size.
- **Layered monolith (controller / service / repository across the whole app):** rejected, it does not express business boundaries and invites cross dependencies.
- **Maven multi module build per context:** stronger compile time isolation, but more build configuration. Spring Modulith gives the same guarantees in tests with a single module; the step to Maven modules stays open.
