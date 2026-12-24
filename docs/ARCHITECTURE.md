# MiniApp AI — Architecture (V1)

## Scope
V1 is a foreground, user-supervised Android app. Its first executable capability is a read-only screen inspector. It opens no bot automatically until the user configures an explicitly permitted bot. It performs no clicks in the inspector milestone.

## Minimal architecture
- **Presentation (MVVM):** Activity/Compose or Views UI, ViewModel, service status, inspection history.
- **Accessibility adapter:** Android AccessibilityService receives system events and obtains the active accessibility root when available.
- **Domain:** platform-independent models and extraction/redaction rules.
- **Data:** bounded local inspection log; no account credentials, tokens, password contents, wallet/payment data, or unrelated personal content.

## Inspection data
A sanitized element record may contain: package/window identifier, class name, content description, visible non-sensitive text, bounds, clickable/enabled/visible flags, and tree depth. Values from password or sensitive editable fields are never retained. Apply node-count and traversal-depth limits.

## Safety boundaries
- Read-only in Phase 1: no ACTION_CLICK, gestures, text input, or global actions.
- Fail closed on missing root, stale nodes, duplicate/ambiguous targets, or uncertain state.
- Do not inspect prohibited bots or flows. No ad clicking, CAPTCHA bypass, wallet/payment access, or automation concealment.
- Accessibility data is incomplete by design in some WebView/Mini App surfaces; record limitations rather than guessing.

## OCR and image processing
Accessibility is primary. OCR is deferred until device evidence demonstrates a real gap. If Arabic OCR is required, evaluate Tesseract Android integration and Arabic traineddata provenance before adding a dependency. OpenCV is not included unless a concrete requirement justifies it. No local LLM in V1.

## Android lifecycle
The app runs in the foreground. AccessibilityService is enabled explicitly by the user in Android Settings and remains subject to Android lifecycle and OEM battery policies. Do not promise reliable hidden/background control.

## Privacy
Inspection logs are local, bounded, clearable, and redacted. Do not upload screenshots or accessibility trees. Test fixtures must be synthetic or sanitized.
