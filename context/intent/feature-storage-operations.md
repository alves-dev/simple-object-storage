# Feature: Storage Operations and Maintenance

## What
Operators can migrate legacy file metadata into the current model and inspect discrepancies between recorded files and physical storage. Optional content caching and access statistics support delivery and operational visibility.

## Why
Migration and integrity visibility help evolve and maintain stored content without silently discarding user files. Cache and access statistics support efficient delivery and operational insight.

## Acceptance Criteria
- [ ] Migration supports a dry-run before applying changes and can be safely rerun according to the documented migration behavior.
- [ ] Integrity checks report orphaned stored content without deleting it automatically.
- [ ] Cache and tracking behavior can be configured for the deployment.

## Related
- [Project Intent](project-intent.md)
- [Decision: Migration and integrity operations](../decisions/005-storage-operations.md)
- [Pattern: Safe file replacement](../knowledge/patterns/safe-file-replacement.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Active (already implemented)
