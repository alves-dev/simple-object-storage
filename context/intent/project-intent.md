# Project Intent: SOS (Simple Object Storage)

## What
SOS is an HTTP service for storing files in buckets, managing file metadata, and delivering public or access-controlled content.

## Why
It provides an application-owned file storage API so clients can upload, organize, retrieve, and manage files without handling the local storage layout or metadata persistence themselves. This value is inferred from the README and implemented API.

## Current State
The repository contains a Java 21 / Spring Boot service with a V2 management API, public and private content delivery, MongoDB metadata, local filesystem content, per-client authorization, signed temporary URLs, optional Redis-compatible caching, access tracking, storage-integrity reporting, a V2 migration command, and an optional server-rendered admin console. The former `/api/files/**` JSON API is documented as removed; the historical `/files/{fileId}` content route remains supported. Swagger/OpenAPI is disabled by default and enabled in the `dev` profile. The README describes the project as under active development.

## Current Features
- File upload, replacement, metadata, and deletion
- Bucket lifecycle, listing, and client permission management
- Public/private content delivery with permanent and temporary access
- Optional content caching and file access tracking
- Scheduled storage-integrity reporting and V2 migration
- Admin console for bucket, client, permission, and file management

## Related
- [File management and storage](feature-file-management.md)
- [Bucket and client access management](feature-access-management.md)
- [Content delivery and temporary links](feature-content-delivery.md)
- [Storage operations](feature-storage-operations.md)
- [Admin console](feature-admin-console.md)
- [Decision: Technology stack](../decisions/001-tech-stack.md)
- [Decision: File storage and metadata architecture](../decisions/002-storage-architecture.md)
- [Decision: Client authorization and access model](../decisions/003-access-control.md)
- [Decision: Content delivery and cache approach](../decisions/004-content-delivery.md)
- [Decision: Migration and integrity operations](../decisions/005-storage-operations.md)
- [Decision: Admin console UI and authentication](../decisions/006-admin-console.md)
- [Decision: Remote file import](../decisions/007-remote-file-import.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Active
- **Note**: Documented from the repository, README, build and runtime configuration.
