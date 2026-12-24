# MiniApp AI — Test Plan

## Unit tests
Use JUnit and MockK for platform-independent extraction, redaction, traversal limits, state transitions, and future decision logic. Kover target: at least 80% for decision logic once that module exists.

## Android tests
Use Robolectric for suitable Android component behavior and instrumentation/UI tests on an emulator or device. AccessibilityService behavior and Telegram WebView exposure require real Android validation; Robolectric alone is not sufficient.

## Fixtures
Store synthetic or sanitized accessibility-tree fixtures and screenshots. Never commit real usernames, account identifiers, authentication data, payment/wallet data, or private messages.

## Phase 1 cases
- Empty accessibility root and null root.
- Node with missing text/description.
- Duplicate labels and repeated nodes.
- Deep and oversized trees (depth/node limits).
- Password and sensitive editable fields are excluded/redacted.
- Service disabled, interrupted, or stopped.
- Active window/package changes.
- No click, gesture, text-entry, or global action is invoked.

## Failure scenarios
- Network loss (inspector should remain read-only and report no network dependency).
- UI structure changes.
- Accessibility service stop/restart.
- Missing or duplicate target.
- Stale node or inaccessible WebView subtree.
- App backgrounded or process reclaimed.

## Manual device validation
On the stated Infinix HOT 60i / Android 15:
1. Record exact device model, OS build, Telegram version, and app build.
2. Enable the service explicitly and inspect a permitted test screen.
3. Confirm observed accessibility tree coverage and document inaccessible regions.
4. Perform 20 read-only inspections without interaction.
5. Measure memory and battery over a defined session.
6. Verify clear-history and sensitive-data redaction.

## CI
Every PR should run build, ktlint, detekt, Android Lint, unit tests, Kover, CodeQL, secret scanning, and dependency checks. Report tools not configured or not available; do not represent skipped checks as passing.
