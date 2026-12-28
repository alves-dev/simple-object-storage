# Decision: Independent multi-file upload in the admin console

## Context
The admin bucket page previously submitted one local file and redirected to its
details page. Operators need to select or drag several files and obtain the
generated links without losing the result of files that succeeded when another
file fails.

## Decision
Keep the existing single-file upload service as the unit of work and invoke it
once per selected local file, sequentially, from the admin console controller.
Each file gets the original filename unless the optional display filename is
used for a single-file submission. A failure is captured in that file's result
and does not stop subsequent files. After processing, redirect to the bucket
page and render a result row for every attempted file, including a copyable URL
for successful uploads.

The multi-file form defaults `friendlyUrl` and `forceReplace` to false. The
existing remote URL source remains single-source and mutually exclusive with
local files.

## Rationale
Reusing the established upload service preserves filename validation,
authorization, storage cleanup, replacement semantics, and response URL rules.
Sequential processing makes the requested failure isolation explicit and avoids
introducing a second batch transaction that would make partial success harder
to explain or recover.

## Related
- [Admin Console](../intent/feature-admin-console.md)
- [Decision: Admin Console UI and Authentication](006-admin-console.md)
- [Pattern: Safe file replacement](../knowledge/patterns/safe-file-replacement.md)

## Status
- **Created**: 2026-12-28 (Phase: Build)
- **Status**: Accepted
