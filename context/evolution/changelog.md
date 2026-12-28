# Changelog

## 2026-12-28 - Separate bucket files and settings

- Bucket cards now open the file listing and upload page. Manage opens visibility defaults and client permissions.

## [Current State] - Context Mesh Added (2026-12-04)

### Existing Features (documented)
- File upload, replacement, metadata, and deletion.
- Bucket management and client-specific bucket authorization.
- Public/private file delivery and signed temporary URLs.
- Optional content cache, direct access tracking, integrity reporting, and V2 migration.

### Tech Stack (documented)
- Java 21 and Spring Boot 3.5.9 with Thymeleaf for the admin console.
- Gradle, Spring Web, Spring Security, Spring Data MongoDB, Spring Data Redis, and springdoc-openapi.
- Local filesystem storage and Docker packaging with Amazon Corretto 21.

### Patterns Identified
- Constructor injection and service orchestration.
- Safe file replacement with optimistic version checks and cleanup compensation.
- Request authentication through an authenticated client context.
- Signed, expiry-bound temporary URLs.

---
*Context Mesh added: 2026-12-04.*
*This entry documents the observed repository state when Context Mesh was added.*
*Future changes will be tracked below.*

## 2026-12-28 - Multi-file admin uploads

- Added local multi-file selection and drag-and-drop to the bucket upload form.
- Processed each selected file independently so one failure does not cancel the others.
- Kept friendly URL generation and same-name replacement disabled unless explicitly selected.
- Added per-file upload results with copyable generated URLs and isolated error messages.
- Recorded the behavior in the admin-console feature intent and decision 008.
- Disabled single-file naming and remote URL input when multiple local files are selected.
- Added image thumbnails to successful upload result rows when the uploaded MIME type is an image.
- Added a per-bucket private/public default for admin uploads, defaulting new and legacy buckets to private.

## 2026-12-04 - Admin Console

- Added an optional Thymeleaf admin console with environment-configured operator credentials and a dedicated session security chain.
- Added bucket create/enable/delete management, client create/enable management, and per-client bucket action editing.
- Added paginated file browsing, authenticated raster-image previews, upload, details, URL copying, and deletion.
- Private file URLs copied from the console use a 15-minute signed token; client API keys are revealed only once at client creation.
- Added `ADMIN_UI_ENABLED`, `ADMIN_UI_USERNAME`, and `ADMIN_UI_PASSWORD` configuration and documented console setup.
- Recorded the admin console feature, security decision, implementation pattern, and links in Context Mesh.
- Added friendly URL generation and explicit same-name replacement to console uploads; successful uploads now open file details.
- Added a copy action for each bucket's public random-image URL in the console bucket list.
- Fixed the bucket list page to load the shared copy-button script.
- Made bucket permission and file upload sections collapsible and collapsed by default.
- Added the SOS SVG logo to the admin console and README, plus a bold multi-size favicon in SVG and ICO formats served at `/favicon.svg` and `/favicon.ico`.
- Added server-side raster image URL import in the admin console, with public-destination, redirect, duration, media-type, and size validation.
- Enabled SVG thumbnails and detail previews in the admin console; preview responses include a sandbox Content Security Policy.
