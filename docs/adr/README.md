# Architecture Decision Records

This folder records the significant architecture decisions of the project, following the format described by Michael Nygard. Each record is short and answers four questions: what is the context, what did we decide, what are the consequences, and which alternatives were rejected.

Records are immutable once accepted. If a decision changes, a new record supersedes the old one, and the old one is marked `Superseded by ADR-XXXX`.

## Index

| ADR | Title | Status |
|-----|-------|--------|
| [0001](0001-modular-monolith.md) | Modular monolith with bounded contexts | Accepted |
| [0002](0002-workflow-state-machine.md) | Workflow as a transition table with guards and rules | Accepted |
| [0003](0003-authentication-keycloak.md) | Authentication with Keycloak and OAuth2 resource server | Accepted |
| [0004](0004-ai-assistant-provider.md) | AI assistant behind a port, Spring AI with Ollama, human in the loop | Accepted |
| [0005](0005-jpa-annotations-on-aggregates.md) | JPA annotations on domain aggregates | Accepted |
| [0006](0006-module-communication.md) | Module communication with events and a transactional outbox | Accepted |
| [0007](0007-database-design.md) | Database design | Accepted |
| [0008](0008-frontend-architecture.md) | Frontend architecture | Accepted |

## Template

```markdown
# ADR-XXXX: Title

- Status: Proposed | Accepted | Superseded by ADR-XXXX
- Date: YYYY-MM-DD

## Context
What forces are at play? What problem are we solving?

## Decision
What did we decide, in one or two paragraphs?

## Consequences
What becomes easier, what becomes harder?

## Alternatives considered
Which options were rejected, and why?
```
