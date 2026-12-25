# ADR-0003: Authentication with Keycloak and OAuth2 resource server

- Status: Accepted
- Date: 2026-11-27

## Context

Customers, handlers, senior handlers and administrators use the platform. Passwords, login pages, MFA and account management are not our business and are security critical.

## Decision

- **Keycloak** is the identity provider. The realm (`infra/keycloak`) is imported at startup and defines the roles `CUSTOMER`, `HANDLER`, `SENIOR_HANDLER` (composite, includes `HANDLER`) and `ADMIN`.
- The Angular app uses the **authorization code flow with PKCE** (public client, no secret in the browser) through `angular-oauth2-oidc`, wrapped in `AuthSession` so the library can be replaced.
- The backend is a stateless **OAuth2 resource server**. It validates signature, issuer, expiry and **audience** (`claims-api`, added by a Keycloak audience mapper) of every JWT.
- Keycloak puts the realm roles into a flat `roles` claim, mapped to Spring authorities by configuration only (`authorities-claim-name`), no custom converter.
- Authorization happens with **method security** (`@PreAuthorize`) next to the use cases, using constants from `SecurityExpressions`; ownership checks ("customers only see their own claims") are done in the application services.
- Foreign resources return **404, not 403**, so identifiers of other customers' claims cannot be probed.
- Other modules only see `CurrentUser`; they do not depend on Spring Security or JWT types.
- The backend reads the user directory with its own **confidential client** (client credentials grant, minimal realm-management roles).

## Consequences

- No credentials are stored by the application; MFA or social login can be enabled in Keycloak without code changes.
- Tokens carry the public issuer URL; inside Docker the backend fetches keys through the internal host name (`jwk-set-uri`) while still validating the public issuer.
- Role names exist in three places (realm, Java enum, TypeScript type); a unit test keeps the security expressions in sync with the enum.

## Alternatives considered

- **Spring Authorization Server:** more code to own and operate for the same result.
- **Session cookies with a backend for frontend:** stronger protection against token theft via XSS, but adds a component; a valid next step if the threat model requires it.
- **keycloak-js / keycloak-angular:** couples the frontend to Keycloak; the generic OIDC library keeps the identity provider replaceable.
