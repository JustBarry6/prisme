# ADR-0007: Database design

- Status: Accepted
- Date: 2026-11-27

## Context

Claims data is financial and auditable. The schema must stay consistent even if application code has a bug, perform well for the main access paths and allow modules to move to their own database later.

## Decision

**Ownership and boundaries**

- One PostgreSQL database, **one schema per module** (`claims`, `workflow`, `documents`, `assistant`, `reporting`), each with its own Flyway migrations (`db/migration/<module>`).
- **No foreign keys across schemas.** References between modules are plain UUIDs (documented with `COMMENT ON COLUMN`). Foreign keys are used inside a module (`status_transition -> claim_workflow`).
- `ddl-auto: validate`: Flyway is the only source of the schema; Hibernate only checks the mapping.

**Integrity in the database, not only in code**

- Named constraints with a consistent naming scheme (`pk_`, `uq_`, `fk_`, `ck_`, `idx_`), so violations are readable in logs.
- `CHECK` constraints for every enumerated column, formats (policy number, currency, country), amounts (`> 0`) and cross column invariants, for example: an approved amount exists exactly for approved or paid claims and never exceeds the claimed amount; a rejection always has a reason; a finished analysis has a completion time; the reporting row is closed exactly for terminal states.
- The audit history (`workflow.status_transition`) is **append only**: a trigger rejects `UPDATE` and `DELETE`.
- A **partial unique index** guarantees at most one pending analysis per claim, also under concurrent requests (the API answers 409).
- **Optimistic locking** (`version`) on every mutable table; conflicts are answered with 409.

**Performance**

- **UUIDv7 primary keys**, generated in the application (`Ids.newId()`): identifiers exist before the insert (needed for events and storage keys) but are time ordered, so B-tree indexes grow at the end like with a sequence instead of fragmenting like random UUIDs.
- Indexes follow the actual queries: `(customer_id, submitted_at DESC)` for "my claims", `(status, submitted_at DESC)` and `(type, submitted_at DESC)` for the filtered and sorted handler list, `(claim_id, occurred_at)` for the history, a partial index on closed reporting rows for the processing time average.
- The workflow and its history are loaded with one query (`@EntityGraph`) instead of N+1 queries; JDBC batching and ordered inserts are enabled.
- Sorting is restricted to whitelisted, indexed properties (`SortMapping`); page size is capped.
- Binary document content is stored outside the database; the table only holds metadata and a SHA-256 checksum.
- Money is `NUMERIC(15,2)` (never floating point) plus an ISO currency code; timestamps are `TIMESTAMPTZ` in UTC.

## Consequences

- Invalid states are impossible even for direct SQL access or future services writing to the same schema.
- Enum values exist in Java and in check constraints: adding a value requires a migration (intended: schema changes are explicit and reviewed).
- Without cross schema foreign keys, consistency between modules is guaranteed by the application (events, synchronous launch of the workflow), which is exactly what a later split requires.

## Alternatives considered

- **PostgreSQL native enum types:** harder to evolve (values cannot be removed), check constraints are simpler.
- **Database sequences as primary keys:** identifiers would only exist after the insert.
- **Random UUIDv4:** index fragmentation on insert heavy tables.
- **Storing files as `bytea`:** bloats the database and backups.
