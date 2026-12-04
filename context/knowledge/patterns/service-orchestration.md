# Pattern: Service Orchestration and Constructor Injection

## Description
Controllers receive dependencies through constructors and coordinate request handling, while services own reusable application operations and domain workflow.

## When to Use
Use constructor injection for Spring components and keep orchestration in a service when an operation spans authorization, storage, metadata, or other services.

## Pattern
Declare dependencies as final fields, assign them in a public constructor, and let the controller translate HTTP inputs/outputs while the service owns the operation.

## Example
```java
@Service
public class FileV2Service {
    private final FileMetadataRepository repository;
    private final FileStorageService storage;

    public FileV2Service(FileMetadataRepository repository, FileStorageService storage) {
        this.repository = repository;
        this.storage = storage;
    }
}
```

## Files Using This Pattern
- `src/main/java/com/alves_dev/sos/service/FileV2Service.java` — constructor-injected workflow dependencies.
- `src/main/java/com/alves_dev/sos/controller/v2/FileControllerV2.java` — injects service and response collaborators.

## Related
- [Decision: Technology stack](../../decisions/001-tech-stack.md)
- [Decision: File storage and metadata architecture](../../decisions/002-storage-architecture.md)
- [File Management](../../intent/feature-file-management.md)

## Status
- **Created**: 2026-12-04
- **Status**: Active
