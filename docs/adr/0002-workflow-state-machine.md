# ADR-0002: Workflow as a transition table with guards and rules

- Status: Accepted
- Date: 2026-11-27

## Context

A claim moves through `SUBMITTED -> IN_REVIEW -> ASSESSMENT -> APPROVED | REJECTED -> PAID`. Transitions depend on business rules: only handlers act, the assigned handler owns the claim, approvals above a configurable amount need a senior handler, rejections need a reason, payment is only possible after approval. Every change must be audited. The rules will grow (four eyes principle, fraud checks, deadlines).

## Decision

- `ClaimStatus` (enum) is the **transition table**: each state lists its allowed targets.
- **Guards** (`TransitionGuard`) decide *who* may perform a transition (`HandlerRoleGuard`, `AssigneeGuard`). They only look at the actor and the workflow, so the same code computes the actions the UI offers (`availableTransitions`).
- **Rules** (`TransitionRule`) validate the *input* of a transition (`RejectionReasonRule`, `ApprovedAmountRule`, `SeniorApprovalRule`).
- `TransitionPolicy` combines table, guards and rules. The aggregate `ClaimWorkflow` only changes its status through `transition(...)`, which verifies the policy and appends an immutable `StatusTransition` to the history.
- The approval threshold is configuration (`app.workflow.senior-approval-threshold`), injected into the rule.
- Errors: a guard failure is HTTP 403, a rule violation HTTP 422 with a stable `code`.

Pattern: this is the **State** idea (behaviour depends on the current state) implemented as a table, combined with small **Strategy**-like rule objects. Adding a rule means adding a class (Open/Closed principle); each rule is unit tested on its own.

## Consequences

- Business rules are explicit, small and testable without Spring (`ClaimWorkflowTest`).
- The backend stays the single source of truth; the frontend only renders `availableTransitions`.
- The database repeats the most important invariants as constraints (see ADR-0007), so even a bug cannot store an invalid state.

## Alternatives considered

- **Classic GoF State pattern (one class per state):** rejected, the rules cut across states (e.g. the assignee rule applies to two states), so one class per state would duplicate them.
- **Spring Statemachine:** rejected, heavy configuration, persistence of machine state is awkward, and the business rules disappear into framework configuration.
- **If/else in a service:** rejected, grows into an untestable method and mixes authorization with validation.
