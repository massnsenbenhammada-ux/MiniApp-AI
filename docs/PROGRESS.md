# MiniApp AI — Progress Tracker

This file is the authoritative project roadmap and completion tracker. Read `AGENTS.md` and this file before every work session.

## Tracking rules

## Change-control and anti-patch rules (mandatory)
1. Before renaming or changing any function, property, class, or API, search the entire repository for every declaration, call site, reference, test, and documentation use. Record the search scope and results in the change/PR notes.
2. Run relevant checks before pushing whenever a local environment permits. If checks cannot be run locally, state explicitly which checks were not run and why; never imply they passed.
3. One root cause per commit. Each corrective commit must contain the minimal production/configuration change and its regression test together whenever a test is applicable. Do not bundle unrelated fixes.
4. Never silence a failure by disabling, weakening, excluding, or suppressing a check/rule, or by adding an unjustified exception.
5. If two consecutive corrective attempts for the same problem fail, stop editing. Re-observe and re-diagnose from fresh evidence, then present the user with evidence-based options, including rollback to the last known-good version. Do not attempt a third fix until the user explicitly chooses an option.
6. Do not add a feature or start the next phase while any required CI check is red or pending. Keep the current phase open until all required checks pass on the exact final PR head and the user approves it.
7. No merge, phase transition, or scope expansion without explicit user approval.

- A task may be marked `[x] ~~task~~` only after implementation and its stated evidence exist.
- A phase may be marked complete/struck through only after its GitHub Actions checks pass and the user explicitly approves the phase.
- Never delete completed tasks. Reopen regressions as `[ ] task` and record the dated reason and evidence.
- Record completion date and commit SHA or PR number for every completed phase.
- Update this file and `docs/DEVELOPMENT_LOG.md` at the end of each work session.
- Work on one phase at a time; do not proceed to the next phase without user approval.

## Phase 0 — Project foundation
**Status:** Approved; merge pending fresh CI on documentation-updated head  
**Acceptance criteria:**
- Repository conventions and safety constraints are documented.
- Android project builds in GitHub Actions.
- CI runs the agreed static checks and tests, with unavailable checks explicitly documented.
- User reviews and approves the phase after successful GitHub Actions checks.

Tasks:
- [x] ~~Create and maintain `AGENTS.md` with mandatory workflow, safety, testing, and documentation rules.~~
- [x] ~~Create this `docs/PROGRESS.md` with all phases, tasks, and acceptance criteria.~~
- [x] ~~Create `docs/ARCHITECTURE.md` describing the minimal V1 architecture and data boundaries.~~
- [x] ~~Create `docs/TEST_PLAN.md` with unit, UI, fixture, failure, and manual-device tests.~~
- [x] ~~Create `docs/DEVELOPMENT_LOG.md` and record the initial repository bootstrap.~~
- [x] ~~Create the minimal Kotlin Android project targeting Android 15 (API 35).~~
- [x] ~~Configure Gradle wrapper and dependency/plugin versions using verified compatible releases (AGP 8.11.1, Kotlin 2.2.21, Gradle 8.13; ktlint 14.2.0, detekt 2.0.0-alpha.8, Kover 0.9.11).~~
- [x] ~~Add baseline GitHub Actions workflow with separate build/APK artifact, ktlint, detekt, Android Lint, unit-test, and Kover jobs; Semgrep Community Edition and secret scanning; `timeout-minutes: 30` on every job.~~
- [x] ~~Verify a clean GitHub Actions run on the exact phase commit/PR head: run #51610792686, all 8/8 jobs PASS on `6c4d11bfaf54d26d2346dd7436fdae90bfb14ab4`. A fresh run is required after this documentation update before merge.~~
- [x] ~~Obtain explicit user approval for Phase 0; user approved merge after all eight checks pass (2026-12-24).~~

Implementation submission (2026-12-24): Android/Kotlin scaffold, Gradle 9.9.4 wrapper, one JUnit test, and baseline GitHub Actions were added in PR #1 at commit `d4598d60c57bbbefd4ba0f7e86b4122664445cc5`. All implementation and CI-verification tasks remain unchecked pending a passing run on the final PR head. The first CI attempt (#51578155510) exposed two environment/configuration failures; the workflow was corrected and now documents the unavailable GitHub Dependency Review feature. The next run (#51578433079) confirmed the Kotlin build-script failure: Kotlin 2.5 treats `kotlinOptions.jvmTarget` as a deprecated-with-error API. Replaced it with the typed `kotlin.compilerOptions.jvmTarget` DSL in commit `1a7dab87b3ecaa6a56e03046b29071def24a2f83`. A fresh run was queued on that commit; all implementation and CI-verification tasks remain unchecked until it passes. The latest observed run (#51579071310, head `f1dbec5f9dfae19a2310095abd45942db5cc7c03`) passed runtime dependency resolution but failed test dependency resolution: `testDebugRuntimeClasspath` did not exist. Logs also showed AGP 9 built-in Kotlin / legacy Kotlin Android plugin conflicts. Root cause: the selected Kotlin Gradle Plugin 2.5.0 support matrix ends at AGP 9.4.1 and Gradle 9.8.1, while this branch used AGP 9.5.3 and Gradle 9.9.4. Corrected to the compatible AGP 8.11.1 + Kotlin 2.2.21 + Gradle 8.13 baseline and JDK 17; removed obsolete AGP 9 flags. Fix commits: `fd542cedddbc8b4b8d1b9dcc37eb0d0a681ed533`, `c9e25cc1061f743825c68c9fc6604623e0f035ce`, `7f2f6fc83acf2bd2ea3ad9336c67dd0d0ec8bb4e`, `6d8c9c373c4f2ef0c092072fc431cf08b4f5028c`. Awaiting a new Actions run on the updated head. All implementation/CI tasks remain unchecked. Phase 0 remains unapproved.

Completion record: Phase 0 approved by the user on 2026-12-24. The implementation and CI tasks above are evidenced by PR #1 and run #51610792686 (8/8 PASS) on commit `6c4d11bfaf54d26d2346dd7436fdae90bfb14ab4`. A documentation-only follow-up commit requires a fresh complete run on its exact head before merge. Phase 1 remains not started.

## Phase 1 — Read-only Screen Inspector
**Status:** Not started  
**Acceptance criteria:**
- User can enable the AccessibilityService through Android Settings.
- Service observes the active window and extracts only permitted, non-sensitive accessibility metadata.
- No click, gesture, text entry, or other UI action is performed.
- Logs are local, bounded, redacted, and inspectable in the app.
- Unit/instrumentation tests cover empty trees, missing labels, duplicate nodes, service shutdown, and sensitive-field redaction.
- Manual test on the target phone confirms what Telegram Mini App exposes to AccessibilityService.

Tasks:
- [ ] Implement minimal Arabic RTL / English inspector screen and service status.
- [ ] Declare a narrowly scoped AccessibilityService configuration and user-facing disclosure.
- [ ] Implement safe accessibility-tree traversal with depth/node limits.
- [ ] Extract visible text/description, class, bounds, clickable/enabled flags, and package/window metadata where available.
- [ ] Exclude password and sensitive input contents; redact potentially sensitive text from logs.
- [ ] Add bounded local inspection history and clear-history control.
- [ ] Add unit tests for extraction, limits, redaction, empty and duplicate nodes.
- [ ] Add instrumentation/manual verification steps for Telegram Mini App accessibility exposure.
- [ ] Demonstrate 20 read-only inspections without any UI interaction.

## Phase 2 — Telegram launch and single-bot setup
**Status:** Not started  
**Acceptance criteria:**
- User configures one explicitly permitted bot using a validated Telegram link/username.
- App opens the intended bot and user manually launches its Mini App if Telegram requires it.
- No Telegram credentials, session tokens, or bot secrets are collected or stored.
- Unsupported/deep-link failures are reported safely.

Tasks:
- [ ] Add bot-link validation and allowlist confirmation.
- [ ] Implement Telegram launch using supported Android intents/deep links.
- [ ] Detect whether Telegram is installed and handle fallback safely.
- [ ] Document bot terms/permission review before enabling inspection.
- [ ] Verify the selected bot and Mini App manually on device.

## Phase 3 — Screen recognition and optional OCR fallback
**Status:** Not started  
**Acceptance criteria:**
- Accessibility metadata remains the primary source.
- OCR is invoked only when accessibility data is insufficient and user has enabled it.
- Arabic OCR uses a verified Tesseract integration and tested Arabic language data.
- Recognition fixtures are sanitized and deterministic; uncertainty yields no action.

Tasks:
- [ ] Define evidence-based conditions that trigger OCR fallback.
- [ ] Verify Tesseract Android library, license, maintenance, and Arabic traineddata provenance before adoption.
- [ ] Implement OCR adapter behind a small interface only if Phase 1 evidence requires it.
- [ ] Add sanitized Arabic/English screenshot fixtures and recognition tests.
- [ ] Evaluate OpenCV only if a documented image-processing requirement cannot be met more simply.

## Phase 4 — Daily reward button detection
**Status:** Not started  
**Acceptance criteria:**
- Detector identifies the intended daily-reward candidate from accessibility evidence.
- Missing, ambiguous, or duplicate candidates are reported without interaction.
- Test fixtures cover layout/text variations and false positives.
- No click is implemented in this phase.

Tasks:
- [ ] Define the daily-reward element contract and allowed labels/semantics with the user.
- [ ] Implement deterministic candidate scoring and ambiguity thresholds.
- [ ] Add positive, negative, missing, and duplicate-target fixtures.
- [ ] Validate 20 consecutive detections on the permitted test Mini App with zero interaction.

## Phase 5 — User-approved single interaction and result verification
**Status:** Not started  
**Acceptance criteria:**
- User sees the exact target and approves each interaction.
- Interaction is unavailable for ads, CAPTCHA, wallet/payment, or prohibited bot flows.
- A single approved daily-reward action is performed only when target identity is unambiguous.
- Result is verified from fresh post-action evidence; otherwise status is unknown and app stops.

Tasks:
- [ ] Add explicit target preview and one-time approval UI.
- [ ] Implement a narrowly scoped single-action adapter with fail-safe guards.
- [ ] Add duplicate/stale-node and changed-screen protections.
- [ ] Verify success from fresh accessibility evidence; never infer success from a click alone.
- [ ] Add ODRCA regression tests for interaction failures.

## Phase 6 — Reliability and device validation
**Status:** Not started  
**Acceptance criteria:**
- Failure scenarios stop safely and are observable.
- Manual validation documents battery, memory, and service behavior on the target phone.
- No unsupported background execution assumptions are made.

Tasks:
- [ ] Test network loss, app/window changes, service stop/restart, missing target, duplicate target, and stale node.
- [ ] Measure memory and battery during a defined inspection session.
- [ ] Test on Infinix HOT 60i / Android 15 and record OS/build details.
- [ ] Review accessibility disclosure, permissions, privacy, and data retention.

## Phase 7 — Release packaging and maintenance
**Status:** Not started  
**Acceptance criteria:**
- Reproducible CI build and documented APK artifact.
- Release signing secrets are protected and never committed.
- User approves release scope and known limitations.

Tasks:
- [ ] Configure release signing only after secure GitHub Secrets setup and explicit approval.
- [ ] Produce and verify APK artifact from a passing CI run.
- [ ] Document installation, accessibility setup, privacy, limitations, and rollback.
- [ ] Tag the approved V1 release.

## Reopened tasks / regressions
None recorded.


Latest CI failure investigation (2026-12-24): Run #51579394476, job `159417380751`, failed only at the test-dependency resolution step because CI requested the nonexistent `testDebugRuntimeClasspath` configuration. The Android app's local unit-test runtime configuration is `testDebugUnitTestRuntimeClasspath`; the workflow command was corrected in commit `857db806d947926a85bbaaa9f53d01fcecf372da`. The correct configuration and the complete CI gates are awaiting a fresh Actions run on the updated PR head. No implementation task was checked off; Phase 0 remains unapproved and Phase 1 remains unstarted.

Latest CI failure investigation (2026-12-24, run #51580004537): On PR head `b77c09dc3fe38276922a3a11dd3311a575ef1e2a`, runtime dependency resolution passed, but the added test dependency preflight failed with the exact error `configuration 'testDebugUnitTestRuntimeClasspath' not found in configuration container for project ':app'`. This disproves the prior assumption that this configuration is addressable through the `dependencies --configuration` report command in this AGP/project setup. Root cause is the redundant CI preflight's hard-coded configuration selector; it prevents the actual `testDebugUnitTest` task from running and is not evidence that the JUnit dependency itself is missing. Removed this preflight instead of guessing another configuration name; the real `testDebugUnitTest` task in the quality-gates command will resolve test dependencies and validate the test runtime directly. The run's CodeQL job was still running at last observation; secret scanning passed. No task was checked off; Phase 0 remains in progress/unapproved; Phase 1 remains not started.

CI/ODRCA update (2026-12-24): Run #51580618273 exposed Detekt failure on `FoundationStatus.message()` because it returned a constant string (`FunctionOnlyReturningConstant`). The approved correction changes it to `const val MESSAGE` and updates its JUnit assertion without weakening or disabling the Detekt rule. The workflow now replaces CodeQL with Semgrep Community Edition and splits build/APK upload, ktlint, detekt, Android Lint, unit tests, Kover, Semgrep, and Gitleaks into independent jobs, each with `timeout-minutes: 30`. Debug APK upload uses `miniapp-ai-debug-apk` and fails if no APK is produced. Changes are committed to PR #1; all Phase 0 implementation and CI tasks remain unchecked pending a complete passing run on the final PR head and explicit user approval. Phase 1 remains not started.


Latest CI correction (2026-12-24, PR #1): Run #51581793505 identified one stale FoundationStatus.message() call in MainActivity.kt, an extra blank line in app/build.gradle.kts, and an unpinned Semgrep installation. The sole stale call was replaced with FoundationStatus.MESSAGE after enumerating and searching all three Kotlin files; one extra blank line was removed; Semgrep is now pinned to semgrep==1.190.0 while retaining --error and p/default. The 26 Semgrep findings were classified and documented in DEVELOPMENT_LOG.md only; none were fixed, suppressed, excluded, or disabled. Awaiting CI on the new final PR head. No Phase 0 implementation/CI task is checked off; Phase 0 remains unapproved and Phase 1 remains not started.

Semgrep pin verification note (2026-12-24): Post-write review caught a duplicated version suffix before accepting any CI result; the workflow was corrected to the exact requirement semgrep==1.190.0 in commit a63450cc4cbf06fba2154e21021b982cb7784046. The following documentation-only update is commit 000afee63c089ef1ff416e541d6df171b767da8b. Await a fresh run on the resulting PR head; prior queued runs are not final evidence. No Phase 0 task status changed.


## Latest Phase 0 remediation batch — 2026-12-24

The following five user-approved corrections were committed independently on PR #1:
- ktlint diagnostic output and formatting correction: commit `5d5172f1f133a2d3f29b5a605bcc7ee31484f162`. CI log identified `MainActivity.kt:12:26 A multiline expression should start on a new line`; the report is now printed on every ktlint job completion when generated.
- Android 15 system-bar insets and light status-bar icons: commit `2cafb410addb94c7229d995c2f18c23e6e773bb1`. Device/emulator visual verification remains pending.
- Full SHA pins for all external GitHub Actions references: commit `d86231706e2345ace022f24ff3cdef94696c6dc2`. SHAs were taken from GitHub Actions' official action download resolution logs; version comments are retained.
- Dependabot cooldown of 7 days for Gradle and GitHub Actions: commit `3cd2731c7260edbda6f259f36972c27ce3374b97`.
- Rule-specific nosemgrep annotation for only MainActivity's required launcher export: commit `5fcfd469eada10a4aac9239d1719cccf33fb38f3`.

All Phase 0 tasks remain unchecked. These corrections require a fresh complete GitHub Actions run on the final PR head and, for the Android system-bar behavior, a manual Android 15 device/emulator check. PR #1 remains open/unmerged. Phase 1 / Screen Inspector remains not started.


## Reopened tasks / regressions
- 2026-12-24: The user reported that the latest debug APK crashes at launch on Infinix HOT 60i / Android 15. Added a Robolectric API 35 launch test in commit `b3a3a190de1bb651414767367274f28353fcbe3e`; CI reproduced a `NullPointerException` at `MainActivity.configureStatusBar(MainActivity.kt:32)` when reading `window.insetsController` before `setContentView`. Full trace is recorded in `docs/DEVELOPMENT_LOG.md`. Diagnostic test/logging commits: `b3a3a190de1bb651414767367274f28353fcbe3e`, `55d88b641ebb4492c8276f085cdb9a4cea8a7292`; run #51606305559. No production fix has been applied; awaiting explicit user approval. PR #1 remains open/unmerged; Phase 0 remains open; Phase 1 remains not started.


## 2026-12-24 — Dark navigation-bar icons and Activity launch regression coverage (ODRCA)
- Observe: User confirmed the previous APK launches on the Infinix HOT 60i and requested dark navigation-bar icons plus assurance that CI launches MainActivity.
- Diagnose: `MainActivityLaunchTest` already launches `MainActivity` with Robolectric at API 35. The `unit-tests` GitHub Actions job runs `:app:testDebugUnitTest`, so this launch test is part of required CI. The API 30+ appearance mask currently requested only light status-bar appearance; the pre-30 flags also omitted light navigation-bar appearance.
- Root Cause: Navigation-bar light appearance was not requested, and the regression test did not assert the system-bar appearance flags.
- Correct: Request both `APPEARANCE_LIGHT_STATUS_BARS` and `APPEARANCE_LIGHT_NAVIGATION_BARS` on API 30+; on API 26–29 request both legacy light-system-bar flags and use a white navigation-bar color. Extend the existing Robolectric Activity-launch test to assert both appearance flags. CI workflow already runs this test via `:app:testDebugUnitTest`; no workflow bypass or weakened check was introduced.
- Assure: Changes are committed on PR #1; a fresh full Actions run on the exact new PR head is required. No merge or phase transition is authorized. Manual confirmation of the new APK on the Infinix HOT 60i remains required before merge.


## 2026-12-24 — Android 15 three-button navigation icon follow-up (ODRCA)
- Observe: User reports navigation buttons remain white on Infinix HOT 60i / Android 15 with three-button navigation, despite the runtime request for `APPEARANCE_LIGHT_NAVIGATION_BARS` in commit `4596c3d760b24f17054e31ee3853b4f99acca8dc`.
- Correlate: The manifest selects `@style/AppTheme`; `themes.xml` inherited `Theme.Material.Light.NoActionBar` but did not explicitly set `android:windowLightNavigationBar`. The runtime request is made in `onCreate`, before the Activity window is attached. AndroidX documents that theme-specified navigation-bar appearance is only reflected after the window is attached; Android 15 also applies edge-to-edge behavior to three-button navigation. References: AndroidX `WindowInsetsControllerCompat.isAppearanceLightNavigationBars` API and Android 15 edge-to-edge documentation.
- Root Cause: The app relied only on an early runtime appearance request and left the theme's navigation-bar icon appearance unspecified. The missing explicit theme attribute is the concrete configuration gap; this attempt addresses it declaratively rather than adding another runtime timing workaround.
- Correct: Set `android:windowLightNavigationBar=true` in `AppTheme`; extend the existing API 35 Robolectric MainActivity launch test to assert the resolved theme attribute is true. Existing runtime appearance assertions remain. The test is included in CI through `:app:testDebugUnitTest`.
- Assure: This is the single authorized correction attempt. CI and APK/device verification are pending. If the user reports that the navigation icons are still white on the Infinix HOT 60i, record it as a known issue in `PROGRESS.md` without marking the task complete; make no further patch unless the user explicitly authorizes one. PR #1 remains open/unmerged; no phase is approved.


## Known issue — Android 15 three-button navigation icons (2026-12-24)
- Status: OPEN / NOT FIXED. The user reports that navigation-bar icons remain white on an Infinix HOT 60i running Android 15 with three-button navigation. Do not mark this issue complete or check it off.
- Attempt 1: commit `4596c3d760b24f17054e31ee3853b4f99acca8dc` requests `APPEARANCE_LIGHT_NAVIGATION_BARS` at API 30+ and the legacy light-navigation flag on API 26–29, alongside the status-bar appearance settings.
- Attempt 2 (rolled back): commit `2d65337f95c342be1664c098a197f69950495e1f` added `android:windowLightNavigationBar=true` to `AppTheme` and an API 35 Robolectric theme assertion. Its CI run #51609639899 failed Unit tests, Kover, and Android Lint; the assertion expected `TypedValue.data == 1` although a resolved boolean true is represented as `-1`, and Lint reported the API 27 attribute in unqualified `values` resources. The user requested this commit be reverted without deleting history.
- Rollback: a new revert commit restores the theme and launch test to their pre-2d65337 contents. The earlier runtime appearance request remains in place; it has not been demonstrated to fix the user's device. No further navigation-bar patch is authorized by this record.
- Device validation of the rolled-back APK is not claimed. Keep this issue open until a separately authorized fix is tested on the actual device.
