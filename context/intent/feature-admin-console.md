# Feature: Admin Console

## What
An operator can sign in to one place to review and manage buckets, clients, bucket permissions, and stored files. The console supports file upload, image previews, file details, URL copying, and file removal.

## Why
Operators need a convenient way to administer stored content and access without switching to another project or managing the service through command-line and API tools.

## Acceptance Criteria
- [x] An operator can access the console using credentials configured for the deployment.
- [x] Operators can list, create, enable/disable, and delete buckets; buckets containing files cannot be deleted.
- [x] Operators can list, create, enable/disable clients and assign or change their bucket actions.
- [x] Operators can copy the public random-image URL from a bucket row.
- [x] Clicking a bucket card opens its files and upload page. Manage opens bucket settings and client permissions.
- [x] Operators can browse paginated files, preview public and private raster and SVG images, upload files, view details, copy a usable URL, and delete files.
- [x] Bucket permissions and file upload controls start collapsed and can be expanded when needed.
- [x] Upload can generate a friendly URL or replace an existing same-name file when explicitly selected; successful uploads open that file's details.
- [x] Operators can select or drag multiple local files; each file is processed independently with friendly URLs and same-name replacement disabled by default, and the bucket page shows each result with a copyable generated URL.
- [x] Operators can paste a public image URL and import it through the same upload flow.
- [x] Private previews require an authenticated console session; copied private URLs expire.
- [x] Newly created API keys are shown only at creation time and are not exposed in ordinary client listings.

## Related
- [Project Intent](project-intent.md)
- [Decision: Technology stack](../decisions/001-tech-stack.md)
- [Decision: Admin console UI and authentication](../decisions/006-admin-console.md)
- [Decision: Independent multi-file upload in the admin console](../decisions/008-admin-multi-file-upload.md)
- [Decision: Bucket default file visibility](../decisions/009-bucket-default-file-visibility.md)
- [Decision: Remote file import](../decisions/007-remote-file-import.md)
- [Decision: Client authorization and access model](../decisions/003-access-control.md)
- [Decision: Content delivery and cache approach](../decisions/004-content-delivery.md)
- [Pattern: Service orchestration and constructor injection](../knowledge/patterns/service-orchestration.md)
- [Pattern: Request authentication and client context](../knowledge/patterns/client-authentication.md)
- [Pattern: Admin console session and CSRF](../knowledge/patterns/admin-console-session.md)
- [Pattern: Safe remote file download](../knowledge/patterns/safe-remote-download.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Active (implemented)
