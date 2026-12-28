# Decision: Bucket default file visibility

## Context
The admin upload form currently defaults every file to public. Operators need
some buckets to default to private files without removing the ability to choose
the visibility of an individual upload.

## Decision
Store a `privateByDefault` setting on each bucket. New buckets start with this
setting enabled, and buckets created before the field existed are treated as
private by default when the value is absent. The admin bucket page can update
the setting. The setting initializes the admin upload checkbox; an operator can
still uncheck it for a public upload.

The setting is an admin-console default only. API clients continue to provide
their explicit `isPublic` upload value and retain the existing API contract.

## Rationale
Keeping the preference on the bucket makes the console behavior predictable
for each storage boundary while preserving explicit per-file control. Treating
missing legacy values as private follows the new safer default without requiring
a data migration.

## Related
- [Bucket and Client Access Management](../intent/feature-access-management.md)
- [Admin Console](../intent/feature-admin-console.md)
- [Decision: Admin Console UI and Authentication](006-admin-console.md)

## Status
- **Created**: 2026-12-28 (Phase: Build)
- **Status**: Accepted
