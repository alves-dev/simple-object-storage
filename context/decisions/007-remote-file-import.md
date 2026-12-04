# Decision: Remote File Import

## Context
The admin console currently accepts files selected from the operator's device. Operators also need to import a remote image without downloading it locally first. Since the application performs the request, arbitrary URLs could otherwise reach loopback, private networks, or cloud metadata endpoints.

## Decision
Download remote image URLs on the server using the JDK HTTP client. Permit HTTP and HTTPS on their standard ports only, reject URL credentials and non-public DNS/IP destinations, disable automatic redirects and revalidate each redirect target, cap redirects and request duration, and stop reading at the configured maximum file size. Accept raster image content types only and reject SVG. Pass the downloaded bytes through the existing upload service so filename, bucket, replacement, visibility, and friendly URL behavior remain consistent. Do not log or persist the source URL.

## Rationale
Server-side download fulfills the requested workflow while enforcing the same storage and metadata path as ordinary uploads. Host and redirect validation and a byte cap reduce SSRF and resource-exhaustion risk. Rejecting SVG avoids importing active vector content as an image. Using the JDK client avoids a new networking dependency.

## Alternatives Considered
- Requiring the operator to download the image and select it locally does not remove the manual step.
- Downloading through the browser would depend on remote CORS policy and would not let the application fetch the resource directly.
- Following redirects automatically would skip validation of redirect destinations.
- Accepting arbitrary URL schemes or private-network destinations would broaden SSRF exposure.

## Outcomes
The importer follows at most three redirects, limits each request to 20 seconds, caps data at the configured maximum file size, and accepts a fixed set of raster image media types. Private and reserved network destinations are rejected.

## Related
- [Project Intent](../intent/project-intent.md)
- [Admin Console](../intent/feature-admin-console.md)
- [Decision: Admin console UI and authentication](006-admin-console.md)
- [Pattern: Safe remote file download](../knowledge/patterns/safe-remote-download.md)

## Status
- **Created**: 2026-12-04 (Phase: Build)
- **Status**: Accepted
- **Note**: Selected for URL-based uploads in the admin console.
