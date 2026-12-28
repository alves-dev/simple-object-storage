# Feature: Bucket and Client Access Management

## What
The service organizes files into named buckets and lets authorized clients manage buckets and perform actions permitted for their role on each bucket. Administrative clients can perform elevated management operations.

## Why
Buckets provide logical organization and a manageable boundary for sharing storage responsibilities among API clients.

## Acceptance Criteria
- [ ] Authorized clients can list and inspect buckets and their files.
- [ ] Bucket operations respect enabled state and permission rules.
- [ ] Clients can only perform actions granted to them, unless they have administrative privileges.
- [ ] A bucket cannot be removed while it contains files.
- [ ] Operators can configure each bucket to default new files to private or public; new buckets default to private.

## Related
- [Project Intent](project-intent.md)
- [Decision: Client authorization and access model](../decisions/003-access-control.md)
- [Decision: Bucket default file visibility](../decisions/009-bucket-default-file-visibility.md)
- [Pattern: Request authentication and client context](../knowledge/patterns/client-authentication.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Active (already implemented)
