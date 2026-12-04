# Decision: Technology Stack

## Context
The project is a Java HTTP service with persistence, security, API documentation, and a Gradle build. The selected versions and dependencies are visible in `build.gradle` and runtime configuration.

## Decision
Use Java 21 with Spring Boot 3.5.9 and Gradle. Use Spring Web and Security for HTTP and authentication, Spring Data MongoDB for metadata, Spring Data Redis for optional cache integration, Thymeleaf for the server-rendered admin console, springdoc-openapi for API documentation, and JUnit Platform through Spring Boot Test. Package the executable as `application.jar` and use an Amazon Corretto 21 Docker base image.

## Rationale
This combination is directly evidenced by build configuration and provides the framework integration used throughout the code. Historical selection rationale is not documented in the existing codebase; rationale here is inferred from implementation.

## Alternatives Considered
Alternatives are not documented in the existing codebase.

## Outcomes
Outcomes to be documented as the project evolves.

## Related
- [Project Intent](../intent/project-intent.md)
- [File Management](../intent/feature-file-management.md)
- [Storage Operations](../intent/feature-storage-operations.md)
- [Admin Console](../intent/feature-admin-console.md)
- [Decision: Admin console UI and authentication](006-admin-console.md)

## Status
- **Created**: 2026-12-04 (Phase: Intent)
- **Status**: Accepted
- **Note**: Documented from existing build and runtime configuration; historical rationale is inferred. Thymeleaf was added for the admin console.
