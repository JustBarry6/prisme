# Splitting a module into a microservice

The modular monolith is prepared so that a module can become its own service without rewriting business logic. This guide uses `reporting` as the example, the module with the lowest risk.

## Why it is possible

- Modules only talk through published interfaces and events (verified by `ModularityTest`).
- Each module owns its schema; there are no foreign keys or joins across schemas.
- Events are plain records stored in a transactional outbox (Spring Modulith event publication registry).
- Domain and application code do not depend on how they are called (REST adapter, event listener).

## Steps

1. **Externalize the events.** Add `spring-modulith-events-kafka` (or `-amqp`) and annotate the events the new service needs:
   ```java
   @Externalized("claims.claim-submitted")
   public record ClaimSubmittedEvent(...) {}
   ```
   The outbox now also publishes them to the broker, reliably and after commit. The monolith keeps working unchanged.
2. **Create the service** from the module package: copy `reporting/**`, its migrations (`db/migration/reporting`) and the shared kernel types it uses. Replace the `@ApplicationModuleListener`s by broker listeners (`@KafkaListener`); the projection code stays the same.
3. **Move the data.** Point the service at its own database (or keep the `reporting` schema in the beginning) and replay or migrate the read model.
4. **Route the API.** Send `/api/v1/reports/**` to the new service (API gateway or reverse proxy). The token validation configuration is identical (same issuer and audience).
5. **Remove the module** from the monolith once traffic has moved.

## Synchronous dependencies

Modules called synchronously (`ClaimLookup`, `DocumentTextProvider`, `WorkflowLauncher`) need a remote implementation of the same interface when the caller and callee are split: an HTTP client adapter in the caller (for example with Spring's HTTP interface clients) or, preferably, replacing the call by an event. `WorkflowLauncher` would become a `ClaimSubmitted` message consumed by the workflow service, accepting that a claim may exist for a moment before its workflow.

## What changes in operations

Per service: its own pipeline, deployment, database, monitoring and on call. This is the real cost of the split and the reason it is not done before a module needs to scale or be released independently.
