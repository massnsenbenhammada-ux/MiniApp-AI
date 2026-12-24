# AGENTS.md — MiniApp AI

## Project purpose
Build a personal Android assistant for inspecting a user-selected Telegram Mini App. The first milestone is a read-only Screen Inspector using Android Accessibility APIs. The app must not conceal automation, imitate human behavior to evade detection, bypass CAPTCHA, automate ad clicks, access wallets/payments, store sensitive data, or operate on bots whose terms prohibit automation.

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
- No automatic clicks in V1. Any future allowed task interaction requires explicit user approval and a verified, unambiguous target.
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
- `docs/PROGRESS.md` is the authoritative task and phase tracker.
- `docs/DEVELOPMENT_LOG.md` records dated engineering activity and ODRCA evidence.
- Read both before work and update both at the end of work.
