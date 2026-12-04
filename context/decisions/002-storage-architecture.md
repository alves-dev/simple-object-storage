# Decision: File Storage and Metadata Architecture

## Context
The service handles uploaded binary content and searchable metadata, and needs stable identifiers independent of physical names. The configuration and services show local filesystem content, MongoDB records, generated stored names, and hashes.

## Decision
Store file bytes on the local filesystem under configured storage paths and persist file metadata in MongoDB. Expose generated file IDs as public identifiers while retaining physical paths and stored names as internal data. Hash file content with SHA-256. Use temporary filesystem placement followed by final placement during upload.

## Rationale
This separates large binary content from queryable metadata and keeps physical layout out of the public API. It is inferred from `FileStorageService`, `FileMetadata`, `FileV2Service`, and MongoDB configuration; the historical decision rationale is not documented.

## Alternatives Considered
Alternatives such as object-storage providers or storing binary data in MongoDB are not documented in the existing codebase.

## Outcomes
Filesystem and MongoDB are separate stores, so failures can require compensation or operational reconciliation. Storage integrity checks report orphan files and do not delete them automatically.

## Related
- [Project Intent](../intent/project-intent.md)
- [File Management](../intent/feature-file-management.md)
- [Storage Operations](../intent/feature-storage-operations.md)
- [Pattern: Service orchestration and constructor injection](../knowledge/patterns/service-orchestration.md)
- [Pattern: Safe file replacement](../knowledge/patterns/safe-file-replacement.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Accepted
- **Note**: Architecture documented from existing implementation.
