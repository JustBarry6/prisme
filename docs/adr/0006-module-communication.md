# ADR-0006: Module communication with events and a transactional outbox

- Status: Accepted
- Date: 2026-11-27

## Context

Modules must cooperate without knowing each other's internals: the claims list filters by the workflow status, the dashboard aggregates claims and statuses, the workflow must start when a claim is submitted.

## Decision

- **Synchronous calls** to published interfaces where the caller needs an answer or consistency within the same transaction: `WorkflowLauncher.startWorkflow` (a claim never exists without its workflow), `ClaimLookup`, `DocumentTextProvider`, `ClaimCategorization`.
- **Domain events** where other modules only react: `ClaimSubmittedEvent`, `ClaimStatusChangedEvent`. Listeners are `@ApplicationModuleListener`s: they run asynchronously, after the publishing transaction committed, in their own transaction.
- Events are stored in the **Spring Modulith event publication registry** (JDBC) in the same transaction as the business change: a transactional outbox. Incomplete publications are republished after a restart, so no event is lost.
- Read models (claim status projection in `claims`, `reporting.claim_report_entry`) are updated from events. They are **eventually consistent**, typically within milliseconds.
- The dependency graph has no cycles: `workflow` knows nobody, `claims` depends on `workflow`, `documents` on `claims`, `assistant` on `claims` and `documents`, `reporting` listens to `claims` and `workflow`.

## Consequences

- A slow or failing listener never breaks the business transaction that published the event.
- The status in the claim list can lag the workflow by a moment; the workflow tab always shows the authoritative state.
- Events are plain records, which can be serialized and sent to a broker later (`@Externalized`, see the migration guide).

## Alternatives considered

- **Reading other modules' tables (joins across schemas):** rejected, couples schemas and blocks splitting.
- **Only synchronous calls:** creates cycles and couples availability of modules.
- **Message broker now:** unnecessary infrastructure inside one process; the outbox gives the same delivery guarantees.
