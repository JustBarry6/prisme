# Architecture

## System context

```mermaid
flowchart LR
    customer([Customer])
    handler([Claim handler / senior handler])
    admin([Administrator])

    subgraph platform[PRISME]
        frontend[Angular SPA<br/>nginx]
        backend[Spring Boot backend<br/>modular monolith]
        db[(PostgreSQL<br/>schema per module)]
        files[(Document storage)]
    end

    keycloak[Keycloak<br/>OpenID Connect]
    ollama[Ollama<br/>local language model]

    customer --> frontend
    handler --> frontend
    admin --> frontend
    frontend -- "/api (JWT)" --> backend
    frontend -- "login (code flow + PKCE)" --> keycloak
    backend -- "JWKS, user directory" --> keycloak
    backend --> db
    backend --> files
    backend -- "Spring AI" --> ollama
```

## Backend modules

```mermaid
flowchart TB
    claims[claims<br/>report & search claims]
    workflow[workflow<br/>state machine & audit history]
    documents[documents<br/>upload, storage, text extraction]
    assistant[assistant<br/>AI summary & suggestions]
    reporting[reporting<br/>KPI read model]
    identity[identity<br/>roles, current user, user directory]

    claims -- "WorkflowLauncher (sync)" --> workflow
    workflow -. "ClaimStatusChangedEvent" .-> claims
    workflow -. "ClaimStatusChangedEvent" .-> reporting
    claims -. "ClaimSubmittedEvent" .-> reporting
    documents -- "ClaimLookup" --> claims
    assistant -- "ClaimLookup, ClaimCategorization" --> claims
    assistant -- "DocumentTextProvider" --> documents
```

Solid arrows are calls to published interfaces, dotted arrows are domain events delivered through the Spring Modulith event publication registry (transactional outbox). Every module also uses `identity` (current user, roles) and the `shared` kernel (money, base exceptions, error handling). The module diagrams generated from the code are written to `backend/target/spring-modulith-docs` by `ModularityTest`.

### Inside a module

```
<module>/                 public API: interfaces, events, value types used by other modules
  domain/                 aggregates, value objects, business rules, repository ports
  application/            use cases (transaction boundary, authorization of ownership)
  web/                    REST controllers and request/response DTOs
  infrastructure/         adapters to external systems (Keycloak, Ollama, file system, PDFBox)
```

Dependencies point inwards: `web` and `infrastructure` depend on `application`, which depends on `domain`. `LayeringTest` (ArchUnit) enforces this.

## Claim lifecycle

```mermaid
stateDiagram-v2
    [*] --> SUBMITTED: customer reports
    SUBMITTED --> IN_REVIEW: handler takes the claim
    IN_REVIEW --> ASSESSMENT: assignee
    IN_REVIEW --> REJECTED: assignee, reason required
    ASSESSMENT --> APPROVED: assignee, amount required,<br/>senior handler above threshold
    ASSESSMENT --> REJECTED: assignee, reason required
    APPROVED --> PAID: handler
    REJECTED --> [*]
    PAID --> [*]
```

## Request flow: approving a claim

```mermaid
sequenceDiagram
    participant UI as Angular (workflow feature)
    participant API as WorkflowController
    participant UC as WorkflowService
    participant WF as ClaimWorkflow
    participant DB as PostgreSQL
    participant C as claims module
    participant R as reporting module

    UI->>API: POST /claims/{id}/transitions {APPROVED, 2000}
    API->>UC: transition(claimId, request, currentUser)
    UC->>DB: load workflow + history (one query)
    UC->>WF: transition(command, policy, now)
    WF->>WF: state table, guards, rules
    UC->>DB: commit workflow, history entry and event publication
    UC-->>UI: 200 workflow incl. available transitions
    DB-->>C: ClaimStatusChangedEvent (async, after commit)
    DB-->>R: ClaimStatusChangedEvent (async, after commit)
```

## Frontend

```
src/app/
  app.routes.ts           composition root: lazy routes of all features
  core/                   auth (OIDC session, guards), http (interceptors), config, layout, notifications
  shared/                 models, ui (design system components), utils
  features/
    claims/               report a claim, claim lists, claim page frame + overview tab
    workflow/             workflow tab: journey, actions, history
    documents/            documents tab: upload and download
    assistant/            assistant tab: analysis and handler decision
    dashboard/            key figures and chart
    admin/                user directory
```

Features never import each other (enforced by ESLint). The claim page (`/claims/:claimId`) is a frame from the claims feature whose tabs are child routes loaded from four different features.
