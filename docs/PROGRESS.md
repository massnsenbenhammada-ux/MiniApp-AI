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
**Status:** Completed and merged on 2026-12-24; merge commit `ac5d4549113ee1d333b506f978c33479757f9f09` (PR #1). CI before merge passed 8/8 on final PR head `dcf680607f97526596492ebef4fc860f52b93e6d`; post-merge CI run #51612062719 also completed 8/8 PASS on exact `main` merge SHA `ac5d4549113ee1d333b506f978c33479757f9f09`.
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

Implementation submission (2026-12-24): Android/Kotlin scaffold, Gradle 9.9.4 wrapper, one JUnit test, and baseline GitHub Actions were added in PR #1 at commit `d4598d60c57bbbefd4ba0f7e86b4122664445cc5`. All implementation and CI-verification tasks remain unchecked pending a passing run on the final PR head. The first CI attempt (#51578155510) exposed two environment/configuration failures; the workflow was corrected and now documents the unavailable GitHub Dependency Review feature. The next run (#51578433079) confirmed the Kotlin build-script failure: Kotlin 2.5 treats `kotlinOptions.jvmTarget` as a deprecated-with-error API. Replaced it with the typed `kotlin.compilerOptions.jvmTarget` DSL in commit `1a7dab87b3ecaa6a56e03046b29071def24a2f83`. A fresh run was queued on that commit; all implementation and CI tasks remain unchecked until it passes. The latest observed run (#51579071310, head `f1dbec5f9dfae19a2310095abd45942db5cc7c03`) passed runtime dependency resolution but failed test dependency resolution: `testDebugRuntimeClasspath` did not exist. Logs also showed AGP 9 built-in Kotlin / legacy Kotlin Android plugin conflicts. Root cause: the selected Kotlin Gradle Plugin 2.5.0 support matrix ends at AGP 9.4.1 and Gradle 9.8.1, while this branch used AGP 9.5.3 and Gradle 9.9.4. Corrected to the compatible AGP 8.11.1 + Kotlin 2.2.21 + Gradle 8.13 baseline and JDK 17; removed obsolete AGP 9 flags. Fix commits: `fd542cedddbc8b4b8d1b9dcc37eb0d0a681ed533`, `c9e25cc1061f743825c68c9fc6604623e0f035ce`, `7f2f6fc83acf2bd2ea3ad9336c67dd0d0ec8bb4e`, `6d8c9c373c4f2ef0c092072fc431cf08b4f5028c`. Awaiting a new Actions run on the updated head. All implementation/CI tasks remain unchecked. Phase 0 remains unapproved.

Completion record: Phase 0 approved by the user on 2026-12-24. The implementation and CI tasks above are evidenced by PR #1 and run #51610792686 (8/8 PASS) on commit `6c4d11bfaf54d26d2346dd7436fdae90bfb14ab4`. A documentation-only follow-up commit requires a fresh complete run on its exact head before merge. Phase 1 remains not started.

## Phase 1 — Read-only Telegram Mini App Inspector
**Status:** Completed and merged on 2026-12-24. PR #2 merged as `70caae6291f5e1495f9066fb09ee7e50df23b4ab`; post-merge Android CI run #51682268154 completed 8/8 PASS on that exact `main` SHA. The user approved Phase 2 start on 2026-12-25.
**Approved scope (2026-12-24):** inspect only the official Telegram Android package (`org.telegram.messenger`), and only when the active Telegram tree exposes a WebView subtree. The user initiates each inspection from an action button in an app notification while Telegram is foregrounded. Extract visible text, element class/type, and clickable state only. Exclude editable/password/sensitive nodes. Keep a bounded local history with a clear-history control.
**Explicit exclusions:** no clicks, gestures, text entry, OCR, screenshots, network upload, bot launch, payment/wallet inspection, or UI redesign.
**Important validation boundary:** package + WebView gating is a conservative technical proxy, not proof that every WebView is a Telegram Mini App. Device testing verified the observed Mini App tree on the test phone; do not generalize this to every Telegram version or Mini App.

**Acceptance criteria:**
- User can enable the AccessibilityService through Android Settings.
- Service observes the active window and extracts only permitted, non-sensitive accessibility metadata.
- No click, gesture, text entry, or other UI action is performed.
- Logs are local, bounded, redacted, and inspectable in the app.
- Unit/instrumentation tests cover empty trees, missing labels, duplicate nodes, service shutdown, and sensitive-field redaction.
- Manual test on a physical Android 15 phone confirms what Telegram Mini App exposes to AccessibilityService.

Tasks:
- [x] ~~Request Android notification permission and provide an ongoing notification with a user-triggered “Scan Telegram” action.~~
- [x] ~~Register a narrowly scoped AccessibilityService for `org.telegram.messenger`; never inspect another package.~~
- [x] ~~Accept scan requests only while Telegram is the active package and a WebView subtree is exposed; otherwise return a safe “not in supported Mini App view” result.~~
- [x] ~~Traverse only the exposed WebView subtree with depth/node/text limits; extract visible text, class/type, and clickable flag.~~
- [x] ~~Exclude editable/password fields and nodes with sensitive labels/identifiers; never persist excluded values.~~
- [x] ~~Store bounded, local-only inspection history and provide a clear-history action.~~
- [x] ~~Add unit/Robolectric tests for package gating, WebView gating, traversal limits, sensitive-field exclusion, empty trees, and clear-history behavior.~~
- [x] ~~Document and perform manual Telegram Mini App validation on a physical Android 15 phone. The service read 112 elements, including text and button metadata; this is observation only, not button activation.~~
- [x] ~~Keep all implementation and CI checks green on the exact final PR head; deliver APK for user testing. PR-head runs #51681183907 and #51681211647 passed 8/8 on `12638eefe209cce8e3c3ffa665d2b71bbd086b69`.~~
- [x] ~~Merge PR #2 after the fresh final-head CI passes. Merged as `70caae6291f5e1495f9066fb09ee7e50df23b4ab`; post-merge run #51682268154 passed 8/8 on exact `main` SHA.~~

**Installation note (2026-12-24):** APK installation required temporarily disabling Google Play Protect and allowing the app's restricted settings. This records the observed installation friction only; it does not imply these protections should remain disabled. Re-enable Play Protect after installation. No account name, username, personal identifier, or personal content is recorded here.

**Device-test result (2026-12-24):** On a physical Android 15 phone, the service successfully read 112 elements from the Telegram Mini App accessibility WebView, including visible text and button metadata. The app remained observational/read-only; button metadata was read, not clicked. No user identity or personal data is included in this record.


## Phase 2 — Semantic Understanding
**Status:** In progress. Phase 2 implementation PR #3 is merged; the user's three physical-device scans exposed additional false negatives. Corrective PR #5 is open on branch `fix/phase2-semantic-label-coverage`, based on current `main` SHA `7584f3c78fa997bf4fe5a3629936e4aa56f93110`. No merge or Phase 3 transition is authorized.

**Approved direction:** Turn the read-only element metadata into an understandable, evidence-backed description of the visible interface. Interpret visible labels and Android element types in Arabic, English, and French; derive a probable UI role and intent; expose confidence and the textual evidence; flag high-consequence intents (purchase, transfer/withdrawal, deletion, sharing, and authentication) as requiring review/approval. This phase remains observational: it must not click, type, gesture, submit, publish, purchase, transfer, or delete anything.

**Phase 2 implementation boundary (current increment):** The first vertical slice classifies each extracted element using its visible label, class/type, and clickable flag. It is a deterministic local heuristic, not an LLM and not full screen-level contextual reasoning. Confidence values are heuristic indicators, not statistically calibrated probabilities. Unknown labels must remain unknown/display-only; never invent a specific action from weak evidence. No screen text is uploaded or sent to an external service.

**Acceptance criteria:**
- Produce a semantic role for visible elements (button, link, input, checkable, text, or unknown).
- Infer only a probable intent from explicit Arabic/French/English label evidence; otherwise return display/unknown. Generic destination nouns may imply navigation only when Android reports the element clickable.
- Return a heuristic confidence indicator and human-readable evidence for each interpretation; display the detected language and explain observed clickability. The UI must state that the score is approximate, not a statistical probability.
- Mark consequential intents as review-required; this is a warning only and does not enable execution.
- Display semantic labels, language, and evidence alongside the original local inspection history in a scrollable history region without changing the Phase 1 extraction contract or persistence schema.
- Add unit tests for Arabic, French, and English labels, role classification, reward-claim and exchange intents, clickable-only destinations, static headings, unknown labels, and risk flags.
- Preserve all Phase 1 privacy, package gating, sensitive-field exclusion, local-only storage, and read-only constraints.
- All eight CI checks must pass on the exact final PR head; then obtain user approval before merge or any Phase 3 work.

Tasks:
- [x] Implement and CI-verify semantic role/intent/risk interpretation for Arabic and English labels.
- [x] Add regression tests for known intents, unknown labels, confidence bounds, and approval-required risk flags (unit tests PASS in run #51753395473).
- [x] Display semantic interpretation in the local history without changing stored raw inspection records (Build APK and Android Lint PASS in run #51753395473).
- [ ] Validate the corrected interpretation on a physical Android device using non-sensitive Arabic, French, and English labels; record false positives and unknowns. Three live Mini App scans have been reviewed, but the corrected APK has not yet been re-tested.
- [ ] Verify French reward-claim/exchange vocabulary and clickable-only destination labels on the corrected build (PR #5).
- [ ] Verify evidence/language display and the approximate-score notice in the scrollable local history.
- [x] Pass all 8 downstream CI jobs plus the required ODRCA-Plus preflight on exact final PR #5 head `b326f58e6e949cba97b9a2441c82ceaf807e28de` (run #51796163904; all jobs PASS). This verifies CI only; corrected APK device validation and explicit merge approval remain pending.
- [x] Pass all 8 CI jobs on PR #3 head `b22b4135ba18199154224660396e7025b5dc4435` (run #51753395473, 8/8 PASS); this verifies the original Phase 2 increment only, not the corrective PR #5 changes.

## Approved product direction — future task automation (2026-12-25)

**Status:** Product scope approved for documentation. This section is a roadmap direction only; it does not start a new development phase or authorize implementation.

Authoritative detail: [docs/PRODUCT_SCOPE.md](PRODUCT_SCOPE.md).

### Three task-complexity classes

- **Simple — first task-execution release:** genuine ad viewing with completion/close-state handling and verification; Telegram channel subscriptions; opening another Mini App when required by a task in the current primary app; bounded daily check-ins and reward claims; other similarly simple, understandable, permitted tasks.
- **Complex — later update:** YouTube channel subscriptions, YouTube video viewing, and bounded website tasks.
- **Very complex — later update:** nested workflows in which a task in the current primary Mini App requires opening another Mini App, understanding its tasks, executing supported child tasks, returning to the parent, and verifying completion.

### Multiple ordered Primary Task Apps

The user can configure multiple primary apps and their order. The agent processes tasks in the current primary app before advancing to the next selected app. It may open an external app or another Mini App only as a necessary sub-step of a task owned by the current primary app, then returns and verifies. It must not search for unrelated tasks in other apps or add apps to the configured list itself. Before advancing, it records every task as completed, partially completed, blocked, unsupported, ambiguous, or awaiting user action; it must not silently abandon work.

### First task-execution release — future acceptance criteria (not started)

- User can select multiple supported primary apps and explicitly order them.
- Agent processes one primary app's task queue at a time and advances only when that app has no remaining safely actionable tasks; blocked/unsupported tasks are reported rather than hidden.
- Agent understands each task's goal, target, preconditions, dependencies, and expected completion evidence before acting.
- Agent runs a capability/safety preflight and clearly reports unsupported or ambiguous tasks before attempting them.
- Initial supported task workflows cover legitimate ad viewing, Telegram channel subscription, task-required Mini App opening/navigation, and bounded daily check-in/reward-claim actions.
- Ad workflow waits for genuine provider/app completion evidence, closes only through the actual permitted close affordance (X is one possible signal), verifies return to the task app, and verifies the app/provider registered completion before proceeding to the next ad.
- Every task uses bounded waits/timeouts, limited retries, safe stop/recovery behavior, and an auditable per-step result.
- No fake views, early ad closure, verification bypass, fabricated rewards, purchases, sales, payments, wallet actions, transfers, or withdrawals.
- External apps are opened only when required by a task belonging to the current primary app; after the dependency step the agent returns to the origin and verifies it.
- Automated tests cover workflow state transitions, timeouts, missing/ambiguous controls, app switching/return, duplicate prevention, false-success prevention, and recovery. Real-device tests validate actual Telegram/ad-provider behavior; CI alone is insufficient.

### Deferred updates

- **Complex tasks:** YouTube subscriptions/views and website tasks, after feasibility, platform terms, account-consent, and verification design.
- **Very complex tasks:** nested Mini App workflows and child-task orchestration, after the simple task engine is stable and tested.

The current Phase 2 status and its existing acceptance evidence are unchanged by this product-scope decision. No future phase is started or marked complete by this documentation update.


## 2026-12-25 — ODRCA-Plus: split semantic classifier after LargeClass failure

- **Observe:** PR #5 head `95d86a157b8f3943ecb903bcd2a115778bc08a9c` failed in run #51821056878. The required preflight log identifies `SemanticUnderstanding.kt:66:8 Class SemanticUnderstanding is too large [LargeClass]`. All downstream jobs were skipped; they are not passes. The preflight formatter-diff check itself completed successfully.
- **Correlate:** the single 715-line object combined curated intent vocabulary, clickable-only destination policy, language markers, normalization, language detection, role classification, intent resolution, context analysis, evidence generation, and confidence scoring. These responsibilities are independently testable and do not belong in one class.
- **Diagnose:** the root cause is excessive responsibility and class size in `SemanticUnderstanding`, not a Detekt configuration issue. No suppression, exclusion, or threshold change is justified.
- **Predictive risk:** extraction can accidentally change rule ordering, normalized phrase boundaries, risk labels, language fallback, context scoring, or the independent Android clickability signal. Mitigation: preserve rule order and formulas; keep the lexical vocabulary separate from language vocabulary; retain the existing end-to-end tests; add explicit counterexamples for non-clickable reward intent and the distinct purchase meaning of `COMMANDER`. No dependency, manifest, persistence, privacy, or execution behavior is changed.
- **Repair:** extracted `SemanticModels`, `SemanticLexicon`, `LanguageLexicon`, `SemanticTextNormalizer`, `LanguageDetector`, `IntentClassifier`, and `ContextAnalyzer`. `SemanticUnderstanding` is now a small composition facade. Added regression tests proving that semantic intent does not imply clickability and that `COMMANDER` remains PURCHASE rather than CLAIM_REWARD.
- **Regression prevention:** all prior observed French/Arabic/English tests remain in `SemanticUnderstandingTest`; the new counterexamples protect the two most important semantic boundaries. No task execution or UI interaction was introduced.
- **Confirm:** pending. Latest code head at this record is `03402f2a37e25126874c02029852001c8cb6b506`; a complete ODRCA-Plus preflight and all eight downstream CI jobs must pass on the exact final head. The prior run #51821056878 is a failure on the pre-refactor SHA and cannot validate this repair. No corrected APK/device validation is requested until a successful current build exists.
- **Record:** PR #5 remains open and unmerged. `main` remains `7584f3c78fa997bf4fe5a3629936e4aa56f93110`. PR #6 is documentation-only and remains open as Draft; its last observed run #51821122684 passed on its own head, not on PR #5.


- **Formatting preflight follow-up:** run #51828571157 on intermediate head `f2b04b9ab23994ad8d7acaa7384f85eab839f3d8` stopped because `ktlintFormat` would make four formatting-only changes in `SemanticLexicon.kt`, `SemanticModels.kt`, `SemanticTextNormalizer.kt`, and `SemanticUnderstanding.kt`. All eight downstream jobs were skipped. Applied exactly those formatter-reported changes without changing behavior or rules. Latest source head before this documentation update: `2125ccf1973541111aa88dd7a89053705bc8d342`. Final-head CI remains pending.


## 2026-12-25 — ODRCA-Plus: language fallback regression found by unit tests

- **Observe:** run #51828900117 on intermediate head `fa8e21ec95028a83e87809c4c6b2f1f6c33c11a2` passed the required preflight, Detekt, ktlint, Android Lint, APK build, Semgrep, and secret scanning. Unit tests reported 2 failures out of 39; Kover failed downstream because the unit-test task failed.
- **Correlate:** both failures involved a matched intent marker whose language was UNKNOWN (`pointer`) while the full visible label or section description contained clear French markers.
- **Diagnose:** the Elvis fallback treated `SemanticLanguage.UNKNOWN` as a non-null result, so it never evaluated the full element text or context. This was a language-fallback control-flow defect, not missing French vocabulary or a test-environment issue.
- **Predictive risk:** changing fallback order could mislabel short ambiguous markers. Mitigation: accept the marker language only when it is not UNKNOWN; otherwise try the complete element text, then section title/description. If all remain ambiguous, preserve UNKNOWN. Intent, role, risk, confidence, clickability, and execution boundaries remain unchanged.
- **Repair:** PR #5 now applies `.takeUnless { it == SemanticLanguage.UNKNOWN }` to the marker-derived language before falling back to the full text and context. Existing regression tests cover both reported examples.
- **Confirm:** Android CI run #51830124143 passed on exact PR #5 head `a62e25dc2dff3c1721f5842ed07c63464aae84e9`: ODRCA-Plus preflight and all eight downstream jobs PASS (9/9). The earlier unit-test failure and dependent Kover failure remain recorded as regression evidence on their intermediate SHA; they are not current failures. Corrected APK physical-device/Telegram validation remains pending. PR #5 remains open/unmerged; `main` is unchanged; no Phase 3 transition is authorized.


## 2026-12-25 — Winter-event card navigation regression
- Added a narrow, reviewed disambiguation for the observed clickable `Active ÉVÉNEMENT D'HIVER ...` composite card: it is NAVIGATE because tapping it opens the event page; `Active` alone remains ACTIVATE.
- Added regression coverage for clickable composite navigation, standalone activation, and non-clickable static display.
- This is a semantic-classification correction only. It does not add click execution or mark Phase 2 complete.
- Final-head CI is pending; no Phase transition or PR merge is claimed.


## 2026-12-25 — ODRCA-Plus: final-head CI gate result for winter-event correction

- **Observe:** Android CI run #51858101699 was created for PR #5 head `3737f41783ad22119afbf24e10024c6499be7a56`. The required ODRCA-Plus preflight failed; all eight downstream jobs were skipped.
- **Evidence limitation:** GitHub's job response returned `steps: null` and `logs_url: null`; fetching the log returned a BlobNotFound 404 and no job-step summaries. Therefore the exact failing preflight command/output is unavailable through the current GitHub connection.
- **Diagnose:** root cause is not yet established. Do not infer a formatting, Detekt, compiler, or source defect from the failed gate alone.
- **Confirm:** this SHA is not accepted. Do not merge PR #5, do not start a new phase, and do not request device validation. Obtain the exact preflight error output before the next repair. Re-run all required checks on the eventual final PR head.
