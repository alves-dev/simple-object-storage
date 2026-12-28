# Decision: Admin Console UI and Authentication

## Context
The service already contains bucket, file, client, and authorization services, but administration is split between API endpoints and a CLI. The requested console is for a trusted operator and must not expose API keys or private file credentials to browser code.

## Decision
Add a server-rendered Thymeleaf console within the Spring Boot application under `/admin/**`. Protect that route space with a dedicated Spring Security filter chain using a stateful form login whose single operator username and password come from environment-backed configuration. Keep CSRF protection enabled for console forms. Keep the existing stateless API-key security chain for `/api/v2/**` and public content delivery. When the console is disabled, deny `/admin/**` requests. Use existing application services/repositories for console actions, and authorize private image previews through the authenticated console session. For private file URL copying, create a short-lived signed URL rather than exposing the stored permanent access key.

## Rationale
Server rendering fits the existing Spring MVC application and avoids creating a second frontend build/deployment. A separate ordered security chain preserves the existing API authentication behavior while giving browser forms session authentication and CSRF protection. Calling application services directly avoids putting API keys in browser storage. Short-lived links allow private files to be copied without disclosing permanent access keys. These are choices made for this feature; no previous console approach was present.

## Alternatives Considered
- A separate JavaScript frontend using the V2 API would require distributing/storing a client API key in browser requests and maintaining an additional frontend build.
- Reusing the API-key filter for the UI would not provide a browser login/session flow.
- Permanent private access keys in rendered pages would expose long-lived file credentials; use temporary signed URLs instead.

## Outcomes
The initial console is disabled by default and uses `ADMIN_UI_ENABLED`, `ADMIN_UI_USERNAME`, and `ADMIN_UI_PASSWORD`. The separate `/admin/**` chain uses form login, an in-memory BCrypt-encoded operator, and CSRF protection. The console runs within the existing application and uses a 15-minute temporary signed URL for private file copying. Image previews, including SVG, are delivered through the authenticated console route with a sandbox Content Security Policy and no-store caching.

## Related
- [Project Intent](../intent/project-intent.md)
- [Admin Console](../intent/feature-admin-console.md)
- [Decision: Client authorization and access model](003-access-control.md)
- [Decision: Content delivery and cache approach](004-content-delivery.md)
- [Decision: Independent multi-file upload in the admin console](008-admin-multi-file-upload.md)
- [Pattern: Request authentication and client context](../knowledge/patterns/client-authentication.md)
- [Pattern: Admin console session and CSRF](../knowledge/patterns/admin-console-session.md)

## Status
- **Created**: 2026-12-04 (Phase: Build)
- **Status**: Accepted
- **Note**: Selected for the requested admin console implementation.
