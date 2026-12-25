# ADR-0005: JPA annotations on domain aggregates

- Status: Accepted
- Date: 2026-11-27

## Context

Strict hexagonal architecture keeps the domain model free of persistence concerns: separate domain classes and JPA entities, mapped in a persistence adapter. That doubles the number of classes and the mapping code. At the size of this application the domain model and the table structure are almost identical.

## Decision

- Aggregates (`Claim`, `ClaimWorkflow`, `Document`, `ClaimAnalysis`) carry JPA annotations directly. Value objects (`Money`, `ClaimNumber`, `PolicyNumber`, `IncidentLocation`, `ExtractedFields`) are records mapped as embeddables.
- Repositories are Spring Data interfaces declared in the `domain` package and act as the persistence port.
- The domain still owns its behaviour: no public setters, state changes only through intention revealing methods (`submit`, `transition`, `confirmCategory`, `accept`), invariants checked in the domain.
- Architecture tests keep web and application concerns out of the domain (`LayeringTest`).
- Persistence performance details are part of the design: identifiers are created in the domain (UUIDv7, see ADR-0007), `@Version` fields are nullable so new entities are inserted without a preceding select.

## Consequences

- Much less code, easier to read and explain; the trade-off is a dependency of the domain on `jakarta.persistence` annotations and Spring Data interfaces.
- If the persistence model ever diverges from the domain model (for example a document database or a legacy schema), the affected module can introduce separate persistence entities without changing other modules.

## Alternatives considered

- **Separate persistence model with MapStruct mapping:** cleaner in theory, rejected because it adds a mapping layer that brings no value while both models are identical.
