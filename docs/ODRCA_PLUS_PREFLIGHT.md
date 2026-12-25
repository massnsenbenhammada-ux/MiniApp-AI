# ODRCA-Plus: mandatory CI preflight gate

## Purpose

Prevent avoidable failures and cross-tool conflicts from reaching the eight existing CI checks. This gate is a prerequisite, not a replacement for any existing check.

## Required sequence before changing code

1. **Observe:** record the base/head SHA, working branch, current CI state, relevant source/configuration files, dependency versions, and complete failure logs.
2. **Correlate:** trace each failure to its source, task, dependency, and affected callers/tests. Distinguish source defects from runner, registry, network, quota, and provider failures.
3. **Diagnose:** establish a reproducible root cause with evidence. Do not patch from a guessed error message.
4. **Predictive risk review:** before editing, identify affected files and dependency edges; assess compilation/build, test, lint/format, security/privacy, runtime behavior, compatibility, and rollback risks. State what must remain unchanged.
5. **Minimal repair:** make one root-cause-focused change. Do not weaken, disable, skip, exclude, or suppress checks to obtain a green result.
6. **Regression prevention:** add or update a focused regression test when applicable; inspect the complete diff; run formatter and all relevant static checks together to detect rule conflicts; run targeted tests and build/compile checks.
7. **Preflight gate:** CI runs the formatter in check-by-diff mode, then ktlint, detekt, Android Lint, and Kotlin compilation. If formatting would change tracked source, the gate fails and prints the diff. The eight existing CI jobs do not start unless this gate passes.
8. **Confirm:** inspect every job and relevant logs on the exact final commit SHA. A skipped, pending, cancelled, or infrastructure-failed check is not a pass. Do not claim success until all required checks have completed successfully.
9. **Record & learn:** record the root cause, evidence, exact SHA, files changed, checks run, outcome, and a concrete prevention measure in the project engineering log.

## External infrastructure failures

HTTP 429, DNS/TLS failures, unavailable registries, runner outages, and provider failures must be classified separately from application defects. Preserve the failing test and its evidence. Retry only transient failures using bounded backoff where appropriate. Never turn an infrastructure failure into a passing test, remove a dependency/test, or weaken validation to hide it.

## Change-control rules

- Never push directly to `main`; work on the approved feature branch/PR.
- Do not merge, close the PR, or advance the phase without explicit user approval.
- If local tooling is unavailable, say exactly which local checks were not run; rely on the mandatory CI gate for remote evidence.
- After two consecutive failed corrective attempts for the same root cause, stop and re-diagnose before another repair.
- No absolute guarantee against all future failures is possible; the goal is to detect preventable failures before downstream checks and make regressions harder to reintroduce.
