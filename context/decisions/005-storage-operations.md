# Decision: Migration and Integrity Operations

## Context
The codebase includes migration support and scheduled checks for inconsistencies between metadata and stored content. Automatic deletion of discovered files would risk data loss.

## Decision
Provide an explicit V2 migration command with a dry-run mode and deterministic conflict handling. Run configurable integrity scans that report orphan files without deleting stored content. Configure optional caching and scheduled tracking/integrity behavior through application properties and environment variables.

## Rationale
Dry-run and non-destructive reporting make operational effects reviewable and avoid automatic loss of user content. The migration behavior is stated in the README and implementation. The original decision rationale is not documented and this rationale is inferred.

## Alternatives Considered
Alternatives are not documented in the existing codebase.

## Outcomes
Migration commands documented in README are `migrate-v2 --dry-run` and `migrate-v2`. Integrity checks are enabled by default in configuration and run on a configured schedule.

## Related
- [Project Intent](../intent/project-intent.md)
- [Storage Operations](../intent/feature-storage-operations.md)
- [Decision: File storage and metadata architecture](002-storage-architecture.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Accepted
