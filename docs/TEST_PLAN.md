# MiniApp AI — Test Plan

## Automated unit/Robolectric tests
- Reject packages other than `org.telegram.messenger`.
- Require a WebView node and extract only its subtree.
- Extract text, class/type, and clickable state.
- Exclude editable/password nodes and sensitive labels; discard their descendants.
- Preserve repeated labels as separate UI elements.
- Enforce depth, node-count, and text-length bounds.
- Handle empty trees and missing text.
- Verify local history persistence, 20-record bound, status, and clear-history behavior.
- Verify MainActivity launches and exposes only the permission/settings/clear-history controls.
- Verify MainActivity launches, preserves its LinearLayout root and required controls, and presents the inspection history in a scrollable region.
- Verify semantic roles/intents/risk for Arabic, French, and English labels, including Récupérer/Récupérez (CLAIM_REWARD), Échanger (EXCHANGE + review-required), and shop/tasks/menu/reward-card/referral labels (NAVIGATE only when clickable).
- Verify non-clickable headings remain DISPLAY, non-clickable Go Back remains TEXT rather than being promoted to BUTTON, and evidence states whether Android marks an element clickable.
- Verify the history displays language and human-readable evidence, and labels confidence as an approximate heuristic rather than a statistical probability.
- Verify notification/service integration by code review and Android Lint; Robolectric cannot reproduce the system notification shade or real Telegram accessibility tree.

## Manual device validation required
On Infinix HOT 60i / Android 15 with the official Telegram app:
1. Record Telegram version and app build.
2. Grant notification permission and enable the explicitly disclosed AccessibilityService.
3. Open a permitted Telegram Mini App and keep it foregrounded.
4. Pull down notifications and tap “فحص الآن”.
5. Confirm only the Mini App WebView subtree appears; test a non-WebView Telegram screen and confirm it is rejected.
6. Confirm text, type, and clickable state; confirm password/editable/OTP/token/wallet/payment-like fields are absent.
7. Confirm the history is local, bounded, and clearable.
8. Perform repeated scans and verify there are no clicks, gestures, text entry, OCR, screenshots, or network uploads.

Do not claim real-device Telegram compatibility until these steps have been completed by the user.

### Phase 2 semantic validation on device
- Install the APK from the latest successful PR #5 CI run.
- Scan non-sensitive Mini Apps containing Arabic, French, and English controls.
- Compare each visible control with the recorded role, intent, risk, language, approximate score, and evidence.
- Include explicit action labels (Récupérer, Échanger, Go Back), clickable destination labels (shop, Tasks, Menu), and static headings (Shop, Tasks, Birds, Eggs, Warehouse).
- Record false positives, false negatives, and unknowns. Do not press controls during this read-only validation.
- Do not treat an unknown/static heading as an actionable target. Confirm that exchange remains review-required.

## Explicitly out of scope
OCR, screenshot capture, clicking, gestures, text input, Telegram bot launch, automatic background scans, other app packages, broader UI redesign, wallet/payment/ad/CAPTCHA handling.

## CI
Every PR must run Build APK, ktlint, detekt, Android Lint, unit tests, Kover, Semgrep Community Edition, and secret scanning. Report any unavailable local checks; CI evidence must match the exact final PR head.

## Future task-execution validation — approved scope, not implemented yet

These are required test areas for the future simple-task release and later updates. They are not evidence that execution exists in the current read-only build.

### Task understanding and capability preflight
- Correctly extract task goal, target, preconditions, dependencies, and expected completion evidence from supported synthetic task descriptions.
- Return supported / partially supported / unsupported / ambiguous / requires-user-action outcomes accurately.
- Refuse to act on ambiguous targets, inaccessible controls, unsupported app states, or missing permissions.
- Confirm that a UI click or navigation event alone never produces a completed-task result.

### Ordered Primary Task Apps and external dependencies
- Preserve the user's selected primary-app list and order.
- Process all safely actionable tasks in the current primary app before advancing.
- Do not discover or execute unrelated tasks in other apps.
- Open an external app only as a dependency of a current-primary-app task.
- Return to the originating app and verify its task state before continuing.
- Record blocked/unsupported tasks and ensure no task is silently dropped or retried indefinitely.
- Test app not installed, app launch failure, interrupted return, changed foreground app, and user cancellation.

### Simple task workflows (first task-execution release)
- Ad: genuine provider flow starts; wait for actual completion evidence; X or another close affordance is detected only when present and valid; no early close; missing close control, delayed ad, ad error, timeout, and app interruption fail safely; verify return and app/provider completion state before next ad.
- Telegram channel subscription: correct channel identity is confirmed; join result is verified; private/inaccessible channel or login/permission prompt is reported for user action; no unrelated membership changes.
- Mini App opening/navigation: only open the Mini App required by the current task; verify the intended destination and return path.
- Daily check-in/reward claim: verify the expected state/reward change; handle already-claimed, unavailable, cooldown, and network-error states without duplicate or false claims.

### Later complex and very complex updates
- YouTube channel identity, subscription state, video identity/playback requirements, and truthful completion checks.
- Website origin/URL validation, navigation failures, permissions, and form/action safety.
- Nested Mini App task decomposition, child-task scope inheritance, bounded recursion/depth, cycle detection, parent-state preservation, return-to-parent, and final parent verification.

### Abuse, privacy, and recovery
- Never simulate ad impressions, fabricate watch time/subscriptions/rewards, bypass CAPTCHA or platform/provider controls, or evade applicable terms.
- No purchase, sale, payment, wallet, transfer, or withdrawal workflows.
- Sensitive/consequential actions require explicit approval; unsupported or uncertain states fail closed.
- Verify logs contain only necessary sanitized task metadata and do not retain passwords, tokens, payment details, or unrelated personal content.
- Test bounded timeouts, retry limits, idempotency/duplicate prevention, interruption recovery, and honest partial/blocked reporting.
- Verify the observed clickable composite `Active ÉVÉNEMENT D'HIVER Collectez des flocons, échangez-les contre des prix` is NAVIGATE, while standalone `Active` remains ACTIVATE and the same non-clickable static card remains DISPLAY.
