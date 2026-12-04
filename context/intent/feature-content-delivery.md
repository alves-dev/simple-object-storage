# Feature: Content Delivery and Temporary Links

## What
The service delivers file content through stable URLs, supports public and private files, provides time-limited links for authorized access, and reports file information to authorized clients.

## Why
Applications need reliable content URLs for direct use while retaining control over private assets and offering access that expires automatically.

## Acceptance Criteria
- [ ] Public files can be fetched without management credentials.
- [ ] Private files require valid permanent or temporary access credentials.
- [ ] Temporary links stop authorizing access after their expiry.
- [ ] Content responses support conditional retrieval and cache-aware headers.

## Related
- [Project Intent](project-intent.md)
- [Decision: Client authorization and access model](../decisions/003-access-control.md)
- [Decision: Content delivery and cache approach](../decisions/004-content-delivery.md)
- [Pattern: Signed temporary URLs](../knowledge/patterns/temporary-urls.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Active (already implemented)
