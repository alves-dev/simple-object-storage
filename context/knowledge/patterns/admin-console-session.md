# Pattern: Admin Console Session and CSRF

## Description
Browser-only administrative pages use a separate session-based security chain scoped to `/admin/**`. The existing API-key chain remains stateless, and console forms keep CSRF protection enabled.

## When to Use
Use this pattern for trusted operator workflows rendered by the Spring application. Keep API credentials and private file access keys out of browser storage and rendered client listings.

## Pattern
- Scope the UI filter chain to its route prefix and give it higher precedence than the general API chain.
- Authenticate the configured operator with a form login and server-side session.
- Hash the environment-provided password with a `PasswordEncoder`; fail startup if the console is enabled without both credentials.
- Keep CSRF enabled for state-changing browser forms.
- Serve private image previews only through authenticated UI routes and disable response caching. Add a sandbox Content Security Policy to preview responses so directly opened SVG files cannot execute active content with the console origin.
- For a private URL that must be shared outside the console, issue a short-lived signed URL rather than returning a stored permanent access key.

## Example
```java
http
    .securityMatcher("/admin", "/admin/**")
    .authorizeHttpRequests(auth -> auth
        .requestMatchers("/admin/login").permitAll()
        .anyRequest().hasRole("ADMIN_UI"))
    .formLogin(form -> form.loginPage("/admin/login").permitAll());
```

## Files Using This Pattern
- `src/main/java/com/alves_dev/sos/config/AdminUiSecurityConfig.java` — scoped form-login session chain and in-memory operator.
- `src/main/java/com/alves_dev/sos/config/SecurityConfig.java` — ordered stateless API chain denies the UI route if the optional console is disabled.
- `src/main/java/com/alves_dev/sos/controller/AdminConsoleController.java` — authenticated pages, private preview, and state-changing forms.
- `src/main/java/com/alves_dev/sos/service/AdminConsoleService.java` — admin operations using application services and short-lived private links.

## Related
- [Decision: Admin console UI and authentication](../../decisions/006-admin-console.md)
- [Admin Console](../../intent/feature-admin-console.md)
- [Decision: Client authorization and access model](../../decisions/003-access-control.md)

## Status
- **Created**: 2026-12-04
- **Status**: Active
