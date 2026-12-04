# Changelog

## [Current State] - Context Mesh Added (2026-12-04)

### Existing Features (documented)
- File upload, replacement, metadata, and deletion.
- Bucket management and client-specific bucket authorization.
- Public/private file delivery and signed temporary URLs.
- Optional content cache, direct access tracking, integrity reporting, and V2 migration.

### Tech Stack (documented)
- Java 21 and Spring Boot 3.5.9.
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
