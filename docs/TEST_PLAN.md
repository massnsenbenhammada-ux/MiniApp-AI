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

## Explicitly out of scope
OCR, screenshot capture, clicking, gestures, text input, Telegram bot launch, automatic background scans, other app packages, UI redesign, wallet/payment/ad/CAPTCHA handling.

## CI
Every PR must run Build APK, ktlint, detekt, Android Lint, unit tests, Kover, Semgrep Community Edition, and secret scanning. Report any unavailable local checks; CI evidence must match the exact final PR head.
