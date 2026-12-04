# Pattern: Safe Remote File Download

## Description
Treat user-provided remote URLs as untrusted network destinations. Validate each URL and redirect target, restrict requests to public hosts, and bound network and memory use before passing bytes into normal storage workflows.

## When to Use
Use when a trusted administrative workflow must import content from an internet URL. Keep these checks on the server even when the caller is an authenticated operator.

## Pattern
- Accept only HTTP or HTTPS URLs on their default ports and reject URL user information.
- Resolve the host and reject loopback, private, link-local, multicast, and reserved addresses.
- Disable automatic redirects; resolve and validate each redirect target before requesting it.
- Limit redirect count, request duration, and streamed bytes.
- Validate the response media type; reject active vector formats when importing images.
- Do not log or persist the supplied URL because it may contain signed query credentials.
- Pass the resulting file through existing upload validation and metadata handling.

## Example
```java
URI next = current.resolve(location);
validatePublicHttpUri(next);
// Continue only after validating the next destination.
```

## Files Using This Pattern
- `src/main/java/com/alves_dev/sos/service/RemoteFileDownloadService.java` — validates URLs and redirects, bounds the download, and returns raster image content.
- `src/main/java/com/alves_dev/sos/service/AdminConsoleService.java` — submits downloaded bytes to the existing upload workflow.

## Related
- [Decision: Remote file import](../../decisions/007-remote-file-import.md)
- [Admin Console](../../intent/feature-admin-console.md)
- [Decision: Admin console UI and authentication](../../decisions/006-admin-console.md)

## Status
- **Created**: 2026-12-04
- **Status**: Active
