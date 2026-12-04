# Decision: Client Authorization and Access Model

## Context
Management operations need client authentication and fine-grained access to buckets, while public content delivery should remain directly accessible. Private content needs separate access authorization.

## Decision
Authenticate V2 management requests with `X-API-Key`; store client API keys as SHA-256 hashes. Represent the authenticated client in a request-scoped client context and authorize bucket actions through client permissions or administrator status. Separate management authorization from private-file access, which uses a permanent access key or a signed temporary token. Keep public content routes unauthenticated at the management API level.

## Rationale
The model separates administrative identity from permission to retrieve a private object and supports per-bucket authorization. This rationale is inferred from `ClientAuthenticationService`, `BucketAuthorizationService`, `TemporaryUrlService`, and the controllers; historical rationale is not documented.

## Alternatives Considered
Alternatives are not documented in the existing codebase.

## Outcomes
The README states API keys are stored only as SHA-256 hashes. CORS is limited to `GET` and `HEAD` under `/files/**`; it does not grant access to management APIs.

## Related
- [Project Intent](../intent/project-intent.md)
- [File Management](../intent/feature-file-management.md)
- [Bucket and Client Access Management](../intent/feature-access-management.md)
- [Content Delivery and Temporary Links](../intent/feature-content-delivery.md)
- [Pattern: Request authentication and client context](../knowledge/patterns/client-authentication.md)
- [Pattern: Signed temporary URLs](../knowledge/patterns/temporary-urls.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Accepted
