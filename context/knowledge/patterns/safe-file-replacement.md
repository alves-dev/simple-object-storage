# Pattern: Safe File Replacement

## Description
Replacement writes new content to a temporary path, moves it to a new physical name, then conditionally updates metadata using the current version. It removes the new file if the metadata update fails and removes the old content after the metadata commit.

## When to Use
Use this pattern when replacing filesystem content whose metadata is stored separately and concurrent updates must not silently overwrite each other.

## Pattern
1. Authorize the replacement and validate visibility constraints.
2. Store and hash new content under a temporary name.
3. Move it to a unique final path.
4. Update metadata with a version match and increment.
5. On a version mismatch, remove the uncommitted new file and report a conflict.
6. After metadata commits, invalidate cache and attempt old-file cleanup.

## Example
```java
UpdateResult result = mongoTemplate.updateFirst(
    Query.query(Criteria.where("fileId").is(existing.getFileId())
        .and("version").is(previousVersion)),
    update, FileMetadata.class);
if (result.getModifiedCount() != 1) {
    storage.deleteIfExists(newPath);
    throw new VersionConflictException(existing.getFileId());
}
metadataCommitted = true;
cache.invalidate(existing);
storage.deleteIfExists(existing.getFilePath());
```

## Files Using This Pattern
- `src/main/java/com/alves_dev/sos/service/FileV2Service.java` — replacement workflow with optimistic version check and cleanup compensation.
- `src/main/java/com/alves_dev/sos/service/AdminConsoleService.java` — delegates console replacement requests to the same workflow.

## Related
- [Decision: File storage and metadata architecture](../../decisions/002-storage-architecture.md)
- [File Management](../../intent/feature-file-management.md)
- [Storage Operations](../../intent/feature-storage-operations.md)

## Status
- **Created**: 2026-12-04
- **Status**: Active
