# AGENTS.md — MiniApp AI

## Project purpose
Build a personal Android assistant for understanding and eventually carrying out user-authorized tasks in Telegram Mini Apps. The approved long-term product scope and three task-complexity classes are defined in `docs/PRODUCT_SCOPE.md`. The currently implemented technical milestone remains a read-only Screen Inspector using Android Accessibility APIs; future task execution is a roadmap direction, not an implemented capability or authorization to start a phase. The app must not conceal automation, imitate human behavior to evade detection, bypass CAPTCHA, fabricate ad views or rewards, access wallets/payments, store sensitive data, or operate in ways prohibited by applicable platform/provider terms.

## Mandatory workflow
1. Before any work, inspect the repository state and read this file and `docs/PROGRESS.md`. If either is absent, record that fact and bootstrap the missing project documentation before implementation.
2. Work on one phase at a time. Provide a short plan, implementation, tests, and acceptance evidence. Do not start the next phase without explicit user approval.
3. Keep changes small and focused. Use short feature branches and Conventional Commits. Never claim a change, test, build, or device check succeeded unless there is direct evidence.
4. At the end of every work session, update `docs/PROGRESS.md` and `docs/DEVELOPMENT_LOG.md` with actual outcomes, test evidence, commit/PR references, and remaining work.
5. Mark a task `[x]` and strike its text only when the task is actually complete and supported by evidence. Do not strike a phase until its GitHub Actions checks pass and the user explicitly approves that phase.
6. Never delete completed tasks. If a regression or newly discovered issue invalidates one, reopen it as `[ ]`, remove the strike-through, and add a dated explanation and evidence.
7. Record the completion date and commit SHA or PR number beside every completed phase.
8. Follow ODRCA for failures, in this order:
   - Observe: capture logs, reproduction steps, expected result, and actual result.
   - Diagnose: isolate the failing component and test one hypothesis at a time.
   - Root Cause: establish the cause with evidence before editing code.
   - Correct: make the smallest change that fixes the cause, not just the symptom.
   - Assure: add a regression test that fails before and passes after the fix; rerun relevant tests and document the result.
9. Fail safe: if the UI state, target element, or task result is ambiguous, do not interact; ask the user.
10. Apply YAGNI, KISS, DRY, SOLID, and pragmatic MVVM/Clean Architecture. Minimize permissions and data collection.

## Technical constraints
- Target Android 15 and validate on the stated Infinix HOT 60i where practical.
- Kotlin for Android implementation.
- AccessibilityService is the primary inspection mechanism; OCR is a fallback only when required. Use Tesseract for Arabic OCR if OCR becomes necessary. OpenCV is optional and must be justified by a concrete requirement.
- V1 starts without a local LLM.
- Current read-only inspector milestone: no automatic clicks, gestures, text entry, or target-app actions. Future task-execution phases may add only narrowly scoped interactions after separate explicit phase authorization, task-specific capability/safety checks, a verified unambiguous target, regression tests, and real-device validation. Never weaken the read-only baseline to make a future task appear supported.
- Do not inspect or retain password fields, authentication secrets, payment data, wallet data, or unrelated personal content. Redact sensitive values from logs.
- Do not add dependencies without verifying their existence, maintenance status, license, and compatibility.

## Testing and CI expectations
- Unit tests: JUnit and MockK for decision/state logic.
- Robolectric and UI tests where suitable; validate Accessibility behavior with instrumentation/manual device tests because Robolectric cannot fully reproduce Android system accessibility.
- Store sanitized UI snapshots and accessibility-tree fixtures for recognition tests; never commit real account data.
- Test network loss, UI changes, stopped service, missing/duplicate targets, and sensitive-field redaction.
- GitHub Actions on every PR: separate build/APK artifact, ktlint, detekt, Android Lint, unit-test, and Kover jobs; Semgrep Community Edition static analysis; and secret scanning. Each job has `timeout-minutes: 30`.
- Signing keys must be stored only in GitHub Secrets. Never commit keystores or passwords. For personal testing, prefer an unsigned/debug APK unless a release-signing workflow is explicitly configured.
- State clearly which tests were not run and which behaviors remain unverified.

## Documentation
- `docs/PRODUCT_SCOPE.md` is the authoritative approved product scope, task taxonomy, primary-app rules, and staged delivery direction.
- `docs/PROGRESS.md` is the authoritative task and phase tracker.
- `docs/DEVELOPMENT_LOG.md` records dated engineering activity and ODRCA evidence.
- Read both before work and update both at the end of work.

## Change-control and anti-patch rules (mandatory)
1. Before renaming or changing any function, property, class, or API, search the entire repository for every declaration, call site, reference, test, and documentation use. Record the search scope and results in the change/PR notes.
2. Run relevant checks before pushing whenever a local environment permits. If checks cannot be run locally, state explicitly which checks were not run and why; never imply they passed.
3. One root cause per commit. Each corrective commit must contain the minimal production/configuration change and its regression test together whenever a test is applicable. Do not bundle unrelated fixes.
4. Never silence a failure by disabling, weakening, excluding, or suppressing a check/rule, or by adding an unjustified exception.
5. If two consecutive corrective attempts for the same problem fail, stop editing. Re-observe and re-diagnose from fresh evidence, then present the user with evidence-based options, including rollback to the last known-good version. Do not attempt a third fix until the user explicitly chooses an option.
6. Do not add a feature or start the next phase while any required CI check is red or pending. Keep the current phase open until all required checks pass on the exact final PR head and the user approves it.
7. No merge, phase transition, or scope expansion without explicit user approval.
