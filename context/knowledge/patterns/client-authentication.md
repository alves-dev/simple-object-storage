# Pattern: Request Authentication and Client Context

## Description
A request authentication filter validates a client API key and exposes the resulting authenticated client through a small context abstraction used by controllers and authorization services.

## When to Use
Use this flow for protected V2 management endpoints that need client identity and bucket permissions.

## Pattern
The filter delegates key validation to `ClientAuthenticationService`; application code obtains the current client from `ClientContext` and passes it to services that enforce permissions. Never log the presented key.

## Example
```java
var client = ClientContext.requireCurrentClient();
authorizationService.requireDelete(client, bucketService.findOrThrow(file.getBucket()));
```

## Files Using This Pattern
- `src/main/java/com/alves_dev/sos/security/ApiKeyAuthFilter.java` — request authentication filter.
- `src/main/java/com/alves_dev/sos/security/ClientAuthenticationService.java` — API key validation.
- `src/main/java/com/alves_dev/sos/security/ClientContext.java` — access to current authenticated client.
- `src/main/java/com/alves_dev/sos/service/BucketAuthorizationService.java` — action-level permission checks.

## Related
- [Decision: Client authorization and access model](../../decisions/003-access-control.md)
- [Bucket and Client Access Management](../../intent/feature-access-management.md)
- [File Management](../../intent/feature-file-management.md)

## Status
- **Created**: 2026-12-04
- **Status**: Active
