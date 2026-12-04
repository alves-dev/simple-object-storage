# Decision: Content Delivery and Cache Approach

## Context
File content is served directly to clients and can be requested repeatedly. Public and private content require different cache behavior, and temporary access needs expiry validation.

## Decision
Serve content from local storage through dedicated content endpoints with `GET` and `HEAD`, ETag-based conditional requests, and public/private cache headers. Support an optional Redis-compatible content cache for files within configured size limits. Sign temporary URL tokens with a configured secret and enforce configured expiry bounds.

## Rationale
This retains filesystem delivery as the fallback and makes cache infrastructure optional. Conditional requests reduce repeated transfers, and signed expiry-bound tokens provide temporary access without a stored session. These reasons are inferred from current configuration and implementation; the original rationale is not documented.

## Alternatives Considered
Alternatives are not documented in the existing codebase.

## Outcomes
Valkey/Redis is optional; when unavailable, content is served directly from the filesystem. OpenAPI is disabled by default and exposed under the `dev` profile per the README.

## Related
- [Project Intent](../intent/project-intent.md)
- [Content Delivery and Temporary Links](../intent/feature-content-delivery.md)
- [Decision: Client authorization and access model](003-access-control.md)
- [Pattern: Signed temporary URLs](../knowledge/patterns/temporary-urls.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Accepted
