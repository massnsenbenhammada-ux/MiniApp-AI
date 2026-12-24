# Development Log

## 2026-12-24 — Repository bootstrap
- Confirmed repository: `massnsenbenhammada-ux/MiniApp-AI`.
- Default branch: `main`; repository was empty at initial inspection (size 0, no existing files or commits).
- Read check: `AGENTS.md` and `docs/PROGRESS.md` did not exist because the repository was empty. Bootstrapped the required instructions and roadmap.
- Added `AGENTS.md` with safety boundaries, mandatory ODRCA workflow, test/CI expectations, and documentation rules.
- Added `docs/PROGRESS.md` with phases, tasks, acceptance criteria, and completion/reopening rules.
- Added initial architecture and test-plan documentation.
- No Android code, build, tests, CI run, device test, or phase completion claim in this session.
- Bootstrap commit SHAs: AGENTS `3b067a9b4b1e0ee47674d71e76704aa05647bfa1`; PROGRESS `211259a15d8ccff9449a657a5738b274d2f18a5c`.

- Updated `docs/PROGRESS.md` after verifying the five documentation files exist. Marked only those documentation tasks complete; Phase 0 remains in progress.
- Progress update commit: `127f1342d5c0d7dc2a3b35026788c0ef7addef5f`.
- Initial commits were made on `main` because GitHub reported the repository was completely empty and had no base commit from which a feature branch could be created. Future implementation work must use a feature branch.


## 2026-12-24 — Phase 0 Android foundation submitted
- Added a minimal Kotlin Android app targeting compile/target API 35 (Android 15), with no AccessibilityService or screen interaction.
- Added one JUnit unit test for the foundation status helper.
- Pinned Android Gradle Plugin 9.5.3, Kotlin 2.5.0, Gradle wrapper 9.9.4, ktlint Gradle plugin 14.2.0, detekt 2.0.0-alpha.8, and Kover 0.9.11.
- Added GitHub Actions for Android build, ktlint, detekt, Android Lint, unit tests, Kover verification, CodeQL, Gitleaks, and dependency review; added Dependabot configuration.
- Submitted as draft PR #1: https://github.com/massnsenbenhammada-ux/MiniApp-AI/pull/1
- Implementation commit: d4598d60c57bbbefd4ba0f7e86b4122664445cc5
- Initial Actions lookup for this PR head returned no workflow runs. No local Android build or unit test was executed in this environment. Therefore no Phase 0 implementation task is marked complete; CI evidence and explicit user approval are still required.
- Phase 1 / Screen Inspector has not been started.


## 2026-12-24 — CI failure diagnosis and correction (ODRCA)
- Observe: initial GitHub Actions run #51578155510 had Secret scanning succeed; Dependency Review failed because the repository does not have Dependency Graph / GitHub Advanced Security enabled. The Android job failed during Android SDK setup before Gradle build/tests could start. CodeQL was still running at the time of this record.
- Diagnose / Root cause: job logs explicitly reported Dependency Review unsupported for this repository; Android SDK setup logs reported `Failed to find package 'tools'`. The Android setup action version in the workflow was v3, whose default package list still requested the removed SDK `tools` package. The action's current README documents that the package was removed and that v4 no longer requests it.
- Correct: replaced the unsupported blocking Dependency Review action with a visible workflow notice and explicit Gradle runtime/test dependency-resolution steps; upgraded `android-actions/setup-android` to v4; added the `ready_for_review` pull-request activity type and marked PR #1 ready so a fresh run can be triggered.
- Assure: pending a fresh GitHub Actions run on the updated PR head. No Phase 0 implementation task is marked complete. Dependency vulnerability review remains unavailable until the repository's dependency graph / Advanced Security capability is enabled.
- Relevant workflow run with original failures: https://github.com/massnsenbenhammada-ux/MiniApp-AI/actions/runs/51578155510
- Current workflow correction commit: dd2a5abe9b2cdc304f6ac2a025bd1a1dcefcc1c7


## 2026-12-24 — Kotlin compiler DSL correction (ODRCA)
- Observe: run #51578433079 on head `af2681c7cc9541c43e3d7ccdf188cd26de506681` passed checkout, JDK setup, Android SDK setup, and API 35 package installation, then failed during Gradle project configuration at `app/build.gradle.kts:28`.
- Root-cause evidence from the job log: Kotlin 2.5 emitted `'var jvmTarget: String' is deprecated. Please migrate to the compilerOptions DSL` as a script compilation error; no unit test or Android build task ran.
- Correct: migrated the Android module from `android.kotlinOptions.jvmTarget` to the typed `kotlin.compilerOptions.jvmTarget = JvmTarget.JVM_17` API, keeping Java/Kotlin bytecode targets aligned. This is the official Kotlin 2.5 migration path (Kotlin compiler options documentation: https://kotlinlang.org/docs/gradle-compiler-options.html).
- Fix commit: `1a7dab87b3ecaa6a56e03046b29071def24a2f83`.
- A new Actions run was queued for that exact head: https://github.com/massnsenbenhammada-ux/MiniApp-AI/actions/runs/51578865993. At the time of this entry, Android dependency resolution and CodeQL initialization were still running; secret scanning had passed. No Phase 0 task is marked complete.
- Phase 1 / Screen Inspector remains unstarted.


## 2026-12-24 — Android/Kotlin/Gradle compatibility correction (ODRCA)
- Observe: GitHub Actions run #51579071310 on head `f1dbec5f9dfae19a2310095abd45942db5cc7c03` successfully installed Android 15 SDK and resolved `:app:debugRuntimeClasspath`, but failed resolving `:app:testDebugRuntimeClasspath` with `configuration 'testDebugRuntimeClasspath' not found`. The same log showed Kotlin Android source-set deprecation/errors, AGP 9 built-in Kotlin warnings, and deprecated `android.builtInKotlin=false` / `android.newDsl=false` flags.
- Root cause: the previously selected Kotlin Gradle Plugin 2.5.0 compatibility matrix supports Gradle 8.14–9.8.1 and AGP 8.8.2–9.4.1, while the project used Gradle 9.9.4 and AGP 9.5.3. The Android plugin and Kotlin plugin were outside the documented compatibility range; AGP 9 built-in Kotlin was also disabled while the legacy Kotlin Android plugin was applied. Official compatibility matrix: https://kotlinlang.org/docs/gradle-configure-project.html. Android's AGP/Gradle matrix: https://developer.android.com/build/releases/about-agp.
- Correct: aligned to AGP 8.11.1 + Kotlin Gradle Plugin 2.2.21 + Gradle 8.13, a documented compatible combination; removed obsolete AGP 9 flags; set CI JDK to 17, the AGP 8.11 baseline. Commits: `fd542cedddbc8b4b8d1b9dcc37eb0d0a681ed533`, `c9e25cc1061f743825c68c9fc6604623e0f035ce`, `7f2f6fc83acf2bd2ea3ad9336c67dd0d0ec8bb4e`, `6d8c9c373c4f2ef0c092072fc431cf08b4f5028c`.
- Assure: pending fresh GitHub Actions run on final updated head. No local Gradle build was possible in this environment. No Phase 0 implementation task is marked complete. Screen Inspector remains unstarted.


## 2026-12-24 — Android unit-test dependency configuration correction (ODRCA)
- Observe: Actions run #51579394476 on PR #1 head `35cc2fdf1e5099e997a4b2aedd23f703b42428a8` had runtime dependency resolution pass, then failed at the test dependency step. The exact log error was `configuration 'testDebugRuntimeClasspath' not found in configuration container for project ':app'`. The build/test/quality-gate step was skipped as a consequence; CodeQL and secret scanning were separate jobs.
- Diagnose: the CI workflow named the wrong Android unit-test resolvable configuration. This project runs local JVM unit tests (`testDebugUnitTest`), not instrumentation tests; the corresponding configuration is `testDebugUnitTestRuntimeClasspath`. The app module already applies `com.android.application` and declares JUnit under `testImplementation`, so this was a workflow selector error, not a missing Android plugin or missing test dependency.
- Root Cause: the dependency-resolution command used the Java-style/incorrect variant name `testDebugRuntimeClasspath` instead of the Android local-unit-test configuration `testDebugUnitTestRuntimeClasspath`. The successful `debugRuntimeClasspath` step and the explicit missing-configuration error isolate the failure to that command.
- Correct: changed only the CI configuration selector in `.github/workflows/ci.yml` to `testDebugUnitTestRuntimeClasspath`. Fix commit: `857db806d947926a85bbaaa9f53d01fcecf372da`.
- Assure: the corrected command is now part of the PR workflow and will serve as the regression check; a fresh Actions run on the new PR head is required before claiming the fix passes. No local Gradle build was available here. No Phase 0 task was marked complete; Phase 0 remains unapproved; Phase 1 / Screen Inspector remains unstarted.


## 2026-12-24 — Test dependency preflight correction (ODRCA)
- Observe: Actions run #51580004537 on PR head `b77c09dc3fe38276922a3a11dd3311a575ef1e2a` passed `Resolve runtime dependencies`, then failed at `Resolve test dependencies` with `configuration 'testDebugUnitTestRuntimeClasspath' not found in configuration container for project ':app'`. Consequently `Run build and quality gates` was skipped. Secret scanning passed; CodeQL's build was still running at the last status check.
- Diagnose: the second hard-coded configuration selector was not present in the Gradle configuration container for this project under the active AGP/Kotlin setup. The previous correction from `testDebugRuntimeClasspath` to `testDebugUnitTestRuntimeClasspath` was therefore an unverified assumption and did not fix the failure. The JUnit dependency is declared under `testImplementation`; the failed command is a dependency-report preflight, not the actual unit-test task.
- Root Cause: the CI workflow made the test suite conditional on a separately hard-coded configuration name that Gradle does not expose in this build. This redundant preflight blocks the real `testDebugUnitTest` task from exercising and resolving the test runtime.
- Correct: removed only the `Resolve test dependencies` preflight. The existing `testDebugUnitTest` in `Run build and quality gates` remains the authoritative test dependency resolution and execution check. Updated the notice to state that test dependencies are resolved by that task. No alternate configuration name was guessed.
- Assure: pending a fresh Actions run on the updated PR head. This is a workflow-only correction; no local Android/Gradle build was run here. No Phase 0 task was marked complete; Phase 0 remains unapproved; Phase 1 / Screen Inspector remains unstarted.


## 2026-12-24 — Detekt correction, Semgrep migration, and split CI jobs (ODRCA)
- Observe: GitHub Actions run #51580618273 on PR #1 head `d537820f79aa90bf61a895b81bdfe6dc050f5a49` reported the Detekt failure:
  ```
  e: .../FoundationStatus.kt:4:9 message is returning a constant. Prefer declaring a constant instead. [FunctionOnlyReturningConstant]
  > Task :app:detekt FAILED
  > Analysis failed with 1 issues.
  ```
  The function returned the fixed literal `"MiniApp AI foundation is ready"`. This stopped the combined quality-gates command before the subsequent Lint, unit-test, and Kover tasks could run. The user explicitly authorized the three CI/code changes recorded here.
- Diagnose: Detekt's `FunctionOnlyReturningConstant` rule correctly identifies a zero-argument function that always returns the same compile-time string. The unit test asserts that literal through the function; it must instead assert the constant directly. No evidence supports disabling or suppressing the rule.
- Root Cause: `FoundationStatus.message()` unnecessarily wrapped an immutable compile-time constant in a function, violating the active Detekt rule.
- Correct:
  1. Replaced the function with `internal const val MESSAGE` on `FoundationStatus` and updated the JUnit test to assert `FoundationStatus.MESSAGE`. Detekt configuration/rules were not disabled or weakened.
  2. Removed the CodeQL job and added Semgrep Community Edition using the public `p/default` ruleset. The repository is a private personal-account repository; GitHub Code Scanning publication/alert availability is not enabled for this repository, so the prior CodeQL workflow could not provide the intended repository code-scanning integration. Semgrep CE is the requested replacement; it is a CI static-analysis gate and does not depend on GitHub Code Scanning.
  3. Split build/APK artifact, ktlint, detekt, Android Lint, unit tests, Kover verification, Semgrep CE, and Gitleaks into independent jobs. Every job has `timeout-minutes: 30`. The build job runs `:app:assembleDebug` and uploads `app/build/outputs/apk/debug/*.apk` as `miniapp-ai-debug-apk`; missing APK output fails the upload step.
  4. Updated `AGENTS.md` and the Phase 0 CI task wording in `docs/PROGRESS.md` to match the new CI gates. No other application behavior, dependency versions, Phase 1 scope, or merge state was changed.
- Assure: pending the fresh GitHub Actions run on the final PR head. The source and workflow changes have been pushed, but no claim is made yet that Detekt, Semgrep, the Android build, tests, Kover, or APK upload pass. The test change is the direct regression assertion for the constant. No Phase 0 task was checked off; Phase 0 remains in progress and unapproved. PR #1 remains unmerged. Phase 1 / Screen Inspector remains not started.
- Commits: `3c74e1e0182c1c2e9f68d7842f086d4eaf1f996a` (constant), `52413c24722f4261a7160102604ef8b38bd824db` (test), `200d697369aa16eeab15d0adc25ebb69d32a40bd` (CI), `626dc4b5d63f4832791ae7c991cda428c145f838` (AGENTS), `87642e5f5da3b098ef92e9dd60228d273b4e17b0` (PROGRESS).

## 2026-12-24 — MainActivity constant reference, ktlint whitespace, and Semgrep pin (ODRCA)
- Observe: On the PR #1 branch, MainActivity.kt still called FoundationStatus.message() although FoundationStatus.kt exposed const val MESSAGE. The previous CI run #51581793505 reported Unresolved reference 'message' at MainActivity.kt:13:37. ktlint reported an extra blank line in app/build.gradle.kts (line 32). The Semgrep job installed an unpinned package; run #51581793505 resolved Semgrep CE 1.190.0 and ran semgrep scan --config p/default --error.
- Diagnose: The Kotlin repository tree contained exactly three Kotlin files: MainActivity.kt, core/FoundationStatus.kt, and core/FoundationStatusTest.kt. Searching all three found one stale FoundationStatus.message() call, in MainActivity.kt; the source constant and unit test already used the new constant contract. The Gradle script had two consecutive empty lines before testOptions, while only one separator line was needed. The workflow's unversioned semgrep requirement did not guarantee reproducible installs.
- Root Cause: The call-site migration was incomplete; a redundant blank line violated ktlint; and Semgrep was installed without an exact version constraint.
- Correct: Changed the sole stale call to FoundationStatus.MESSAGE; removed one extra blank line from app/build.gradle.kts; pinned installation to semgrep==1.190.0. Kept --error, p/default, all 105 rules, and every CI job enabled. No Semgrep finding was fixed, suppressed, excluded, or reconfigured.
- Assure: A new Actions run is triggered by the PR branch updates; results are pending. The three Kotlin files were enumerated and searched; no other stale Kotlin call was found. Phase 0 tasks remain unchecked pending the complete final-head CI evidence and user approval. PR #1 remains open/unmerged. Phase 1 remains not started.
- Semgrep findings review from run #51581793505 (26 total; findings are recorded for review only, not remediated):
  - yaml.github-actions.security.github-actions-mutable-action-tag.github-actions-mutable-action-tag — 23 references in .github/workflows/ci.yml (uses: references using tags such as @v4, @v5, and @v2). Assessment: genuine supply-chain hardening risk because tags can move; not proof of compromise. Pinning actions to verified full commit SHAs is a reasonable future remediation, but was not performed.
  - package_managers.dependabot.dependabot-missing-cooldown.dependabot-missing-cooldown — 2 ecosystem entries in .github/dependabot.yml (gradle and github-actions). Assessment: a real defense-in-depth gap, but a policy recommendation rather than evidence of a vulnerable dependency or active exploit. No cooldown was added.
  - java.android.security.exported_activity.exported_activity — 1 occurrence in app/src/main/AndroidManifest.xml for .MainActivity with android:exported=true and the MAIN/LAUNCHER intent filter. Assessment: expected for a launcher activity and likely a contextual false positive as a vulnerability claim; exported launchability is required for Android's launcher entry point. It should still be reviewed for sensitive exported components, but no manifest change was made.
  - The 26 blocking findings therefore comprise 23 mutable-action references, 2 missing-cooldown ecosystem entries, and 1 launcher-activity export. Semgrep reported 21 tracked targets scanned, 105 rules run, and one file skipped by .semgrepignore; this is distinct from the 3 Kotlin source/test files in the repository.
- Commits: eb7cfa87a812dc350978ac070babb7b20f7d94c7 (MainActivity), 60d6fc364b3c23ed2d74fcb8e2d20cbf62a85c7b (Gradle whitespace), 88e5192900a4a241879767fe3cc3e629e5197bd8 (Semgrep pin).


- ODRCA follow-up: Post-write verification caught an accidentally duplicated Semgrep version suffix (`semgrep==1.190.0==1.190.0`) before relying on the queued run. Corrected the workflow command to exactly `python -m pip install --disable-pip-version-check semgrep==1.190.0` in commit `a63450cc4cbf06fba2154e21021b982cb7784046`. A fresh CI run on the corrected final PR head is required; the earlier queued run may reference the superseded head and must not be treated as final evidence.

## 2026-12-24 — Change-control / anti-patch rules adopted
- User explicitly approved recording the anti-patch rules. Added the mandatory rules to `AGENTS.md` and `docs/PROGRESS.md`: search all usages before API/name changes; run checks before push or disclose why unavailable; one root cause per corrective commit with regression test; never weaken checks; stop after two consecutive failed attempts on the same issue and present evidence-based options including rollback; no feature work while required CI is red/pending.
- This is a documentation-only policy commit. No application source, CI workflow, Semgrep findings/rules, or phase scope was changed in this entry.
- State at inspection: PR #1 is open and unmerged; Phase 0 remains in progress/unapproved; Phase 1 remains not started.
- ODRCA stop condition: Semgrep version pinning had a failed intermediate edit (duplicated version suffix) followed by a corrective edit. The latest checked workflow text at parent `2ca9b19dc82f8e5aba22633c6236daf5eb4350d2` contains the exact install pin `semgrep==1.190.0` and retains `--error`. Because the same pinning task required a second corrective attempt, no further edits to that workflow or Semgrep configuration will be made in this session. Fresh CI evidence on the final head is required before declaring the pin validated in execution.
- Local Gradle/Android checks were not run in this environment. No task was checked off and no phase completion is claimed.


## 2026-12-24 — ktlint diagnostic and formatting correction (ODRCA)
- Observe: PR #1 run #51587160754, ktlint job `159443309675`, reported the exact violation: `app/src/main/java/com/massnsenbenhammada/minappai/MainActivity.kt:12:26 A multiline expression should start on a new line`.
- Diagnose / Root Cause: the `TextView(this).apply { ... }` multiline expression began on the same line as the assignment. The violation is formatting-only; no behavior change or test is applicable.
- Correct: moved the `TextView(this).apply` expression to the next line and added an always-run CI step that prints the generated ktlint report when present, so future violations are visible in the Actions log. No rule was disabled or suppressed.
- Assure: local Gradle/ktlint was not run because this environment has no local Android SDK/Gradle execution setup. A fresh PR Actions run is required to verify the correction.


## 2026-12-24 — Android 15 system-bar insets (ODRCA)
- Observe: The app targets API 35 and uses a full-screen content root. Android 15 enforces edge-to-edge for target-35 apps, so content can be laid out beneath the transparent status bar unless system-bar insets are applied.
- Diagnose / Root Cause: MainActivity did not configure edge-to-edge handling, did not apply system-bar insets to its content, and did not request light status-bar icon appearance.
- Correct: On API 30+, explicitly opt into edge-to-edge, apply system-bar insets as root padding, and request light status-bar appearance (dark icons). On older supported API levels, retain decor fitting and use a white status bar with the legacy light-status-bar flag. No dependency was added.
- Assure: No local Android build or emulator/device UI test was run in this environment. CI build/lint and a manual visual check on Android 15 remain required; no existing Robolectric dependency/test harness is present for this Activity.


## 2026-12-24 — Pin GitHub Actions to full commit SHAs
- Observe: Semgrep identified mutable action tags in the CI workflow. The latest successful job logs exposed the exact full commit SHA GitHub Actions resolved for each official action repository.
- Diagnose / Root Cause: Workflow references used mutable major tags instead of immutable commits.
- Correct: Pinned checkout, setup-java, setup-android, upload-artifact, setup-python, and gitleaks-action to the full 40-character SHAs observed in GitHub's official action-download log for this repository. Version comments preserve Dependabot visibility. No action was sourced from a fork; the job logs identify the official repository and resolved SHA. No action permissions or CI jobs were changed.
- Assure: Local workflow lint was not run. A fresh GitHub Actions run must confirm that every pinned action can be fetched and executes successfully. The current Gitleaks pin remains on the repository's v2 line to avoid changing behavior/major version within this SHA-pinning-only commit.


## 2026-12-24 — Dependabot update cooldown
- Observe: Semgrep reported two missing-cooldown findings, one for Gradle and one for GitHub Actions updates.
- Diagnose / Root Cause: Both Dependabot update configurations had weekly schedules but no cooldown policy.
- Correct: Added `cooldown: default-days: 7` to each ecosystem entry, limiting update PR churn while retaining weekly update checks. No ecosystem or update type was excluded.
- Assure: Configuration syntax and Semgrep will be validated by the next GitHub Actions run. No local Dependabot schema validator was run.


## 2026-12-24 — Narrow MainActivity exported-activity finding annotation
- Observe: Semgrep reported one exported_activity finding for MainActivity, which declares the MAIN and LAUNCHER intent filters.
- Diagnose / Root Cause: Android requires the launcher activity to be exported so the system launcher can start it. This finding is expected for this entry point; no other activity is declared.
- Correct: Added a rule-specific `nosemgrep: java.android.security.exported_activity.exported_activity` XML comment immediately above MainActivity, with the launcher requirement documented. The annotation is scoped to this one declaration and does not alter the manifest's exported value or disable the rule.
- Assure: The next Semgrep CI run must show this exact occurrence suppressed while the rule remains enabled for all other files/components. No local Semgrep run was available.


## 2026-12-24 — Android manifest XML comment correction (ODRCA)
- Observe: Run #51588800261 failed Build APK, Unit tests, Android Lint, and Kover at `:app:processDebugMainManifest`; the manifest merger reported `Error parsing app/src/main/AndroidManifest.xml`.
- Diagnose / Root Cause: The rule-specific XML comment contained `--` inside the comment body. XML comments cannot contain `--`, making the manifest malformed. This single parse error caused the four job failures.
- Correct: Reworded only the comment to retain the exact `nosemgrep` rule ID and launcher-activity rationale without the illegal double-hyphen sequence. `android:exported` and the Semgrep rule remain unchanged.
- Assure: The Android manifest merger/build must validate this XML on the resulting commit. No local Gradle/Android SDK test was run.


## 2026-12-24 — Place rule-specific Semgrep suppression on the reported line (ODRCA)
- Observe: Semgrep job 159496627165 reported `java.android.security.exported_activity.exported_activity` at `app/src/main/AndroidManifest.xml:10`, specifically `android:name=".MainActivity"`. The previous suppression was above the separate opening `<activity` line, not immediately above the reported line.
- Diagnose / Root Cause: The finding's reported source line was line 10, while the nosemgrep comment preceded line 9's opening tag. Semgrep requires the annotation on the matching line or immediately preceding it, with no intervening lines.
- Correct: Kept the rationale in a separate XML comment, put the exact rule ID alone in the XML comment immediately before the finding, and placed `<activity android:name=".MainActivity"` on one line. XML remains well-formed; `android:exported="true"`, intent filters, and the Semgrep command/rule remain unchanged.
- Assure: Run the full GitHub Actions workflow on this commit. Acceptance requires Semgrep to report zero blocking findings and all other CI jobs to pass. Per user instruction, if any job fails, stop without another edit or retry. No local Android/Gradle/Semgrep tests were run.


## 2026-12-24 — MainActivity launch crash reproduction (ODRCA: Observe / Diagnose / Root Cause)
- Observe: User reported that the latest debug APK crashes immediately on an Infinix HOT 60i running Android 15. Inspected the PR #1 head and confirmed the application code calls `configureStatusBar()` before creating/setting the content view. Existing tests did not launch an Activity.
- Diagnose: Added Robolectric 4.15.1 (supports Android API 35) and `MainActivityLaunchTest`, configured for SDK 35. The test invokes `Robolectric.buildActivity(MainActivity::class.java).setup()`, which executes `MainActivity.onCreate()`. No production code was changed.
- Root-cause evidence from GitHub Actions run #51606305559, Unit tests job 159507161962:
  ```
  java.lang.NullPointerException: Cannot invoke "com.android.internal.policy.DecorView.getWindowInsetsController()" because "this.mDecor" is null
      at com.android.internal.policy.PhoneWindow.getInsetsController(PhoneWindow.java:4093)
      at com.massnsenbenhammada.minappai.MainActivity.configureStatusBar(MainActivity.kt:32)
      at com.massnsenbenhammada.minappai.MainActivity.onCreate(MainActivity.kt:17)
      at android.app.Activity.performCreate(Activity.java:9002)
      at android.app.Activity.performCreate(Activity.java:8980)
      at com.massnsenbenhammada.minappai.MainActivityLaunchTest.mainActivityLaunchesAndDisplaysFoundationMessage(MainActivityLaunchTest.kt:21)
  ```
- Root Cause: Accessing `window.insetsController` invokes the `PhoneWindow.getInsetsController()` getter while the window's `DecorView` (`mDecor`) has not yet been created. The null-safe call `?.setSystemBarsAppearance(...)` does not protect against an exception thrown by the getter itself. The Activity currently calls this before `setContentView`, which is the order reproduced by Robolectric.
- Proposed correction only (NOT applied; awaiting user approval): create and install the content view first with `setContentView(statusView)`, then call `configureStatusBar()`, then register/request the insets listener. This ensures the decor is created before reading `window.insetsController`. Keep the regression test and rerun it; then validate on the actual Infinix device because Robolectric is not a substitute for device testing.
- Diagnostic commits: `b3a3a190de1bb651414767367274f28353fcbe3e` (Robolectric test + dependency), `55d88b641ebb4492c8276f085cdb9a4cea8a7292` (full test exception output).
- CI run #51606305559 on `55d88b641ebb4492c8276f085cdb9a4cea8a7292`: Build APK PASS; Android Lint PASS; detekt PASS; ktlint PASS; Semgrep PASS; Secret scanning PASS; Unit tests FAIL (the intended launch-crash reproduction); Kover FAIL (the unit-test task also failed). Full run: https://github.com/massnsenbenhammada-ux/MiniApp-AI/actions/runs/51606305559.
- No production fix, merge, Phase 0 completion, or Phase 1 work was performed. PR #1 remains open and unmerged. Awaiting explicit user approval for the proposed correction.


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


## 2026-12-24 — Revert navigation-bar theme attempt and record known issue (ODRCA)
- Observe: PR #1 head was `2d65337f95c342be1664c098a197f69950495e1f`; CI run #51609639899 completed with 5/8 jobs passing and 3/8 failing (Unit tests, Kover coverage verification, Android Lint). The branch was still open and unmerged.
- Diagnose: the new theme attribute attempt introduced a Robolectric assertion mismatch (resolved boolean true is represented by `TypedValue.data == -1`, not `1`) and an Android Lint API-level complaint because `android:windowLightNavigationBar` was declared in unqualified `values` resources although it requires API 27.
- Correct: Revert commit `2d65337f95c342be1664c098a197f69950495e1f` by creating a new commit on top of it, restoring `themes.xml` and `MainActivityLaunchTest.kt` to their exact contents at parent `4596c3d760b24f17054e31ee3853b4f99acca8dc`. This preserves the original commit and all history. Record the user's reported white navigation icons as an open known issue in `docs/PROGRESS.md`; do not mark it complete and do not attempt another fix.
- Assure: the existing runtime light-navigation appearance request from `4596c3d760b24f17054e31ee3853b4f99acca8dc` remains. The next required evidence is a fresh complete 8-job CI run on the revert commit. Do not merge or mark Phase 0 tasks until all eight jobs pass on the exact final head. Phase 1 remains not started.
- Local Gradle/Android checks were not run in this environment.


## 2026-12-24 — Phase 0 approval and eight-gate CI verification (ODRCA)
- Observe: PR #1 head `6c4d11bfaf54d26d2346dd7436fdae90bfb14ab4`; GitHub Actions run #51610792686 completed successfully on this exact SHA.
- Assure/evidence: all eight required jobs passed: Unit tests, Kover coverage verification, Build APK, Secret scanning, ktlint, Android Lint, detekt, and Semgrep Community Edition. The build job uploaded the debug APK artifact. The app targets/compiles against API 35; the Gradle wrapper is 8.13 and the verified compatible plugin baseline is AGP 8.11.1 / Kotlin 2.2.21 / ktlint 14.2.0 / detekt 2.0.0-alpha.8 / Kover 0.9.11. Every CI job has a 30-minute timeout and action references are SHA-pinned.
- Approval: user explicitly authorized Phase 0 merge once all eight checks pass (2026-12-24).
- Correct/document: marked only the five Phase 0 tasks supported by repository evidence and the passing CI run as complete. Kept the phase pending merge until a fresh run on this documentation-updated PR head passes.
- Scope guard: PR #1 only; no Phase 1 work started. The Android 15 three-button navigation icon issue remains open and is not marked complete. No manual device verification is claimed. No local Gradle checks were run in this environment.
