# Pattern: Signed Temporary URLs

## Description
Temporary content access is represented by a signed token containing expiry information, so a client can grant short-lived access through a URL without exposing a permanent access key.

## When to Use
Use when an authorized caller needs to share private content for a bounded time.

## Pattern
Create the token through `TemporaryUrlService` using the configured signing secret and allowed duration bounds. At content delivery, validate the signature and expiry before allowing private-file access. Return the URL and expiry to the authorized caller.

## Example
```java
var temporary = temporaryUrlService.create(file, request.expiresInSeconds());
return ApiResponseDto.success(new TemporaryUrlResponse(temporary.url(), temporary.expiresAt()));
```

## Files Using This Pattern
- `src/main/java/com/alves_dev/sos/service/TemporaryUrlService.java` — token creation and validation.
- `src/main/java/com/alves_dev/sos/controller/v2/FileControllerV2.java` — creates a URL after private-file authorization.
- `src/main/java/com/alves_dev/sos/controller/FileContentController.java` — serves content after access validation.

## Related
- [Decision: Client authorization and access model](../../decisions/003-access-control.md)
- [Decision: Content delivery and cache approach](../../decisions/004-content-delivery.md)
- [Content Delivery and Temporary Links](../../intent/feature-content-delivery.md)

## Status
- **Created**: 2026-12-04
- **Status**: Active
