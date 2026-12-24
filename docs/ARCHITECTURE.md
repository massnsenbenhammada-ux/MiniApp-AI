# MiniApp AI — Architecture (V1)

## Approved Phase 1 reduced scope (2026-12-24)
- Inspect only the official Telegram Android package `org.telegram.messenger`.
- The AccessibilityService configuration is package-filtered; the runtime independently checks the active root package.
- Each scan is explicitly initiated by the user through the “فحص الآن” action in the app's notification. The notification permission is requested at runtime on Android 13+.
- A scan is accepted only when the active Telegram accessibility tree contains a WebView node. Only that WebView subtree is traversed.
- The only persisted element fields are visible text (or content description fallback), class/type, and clickable state.
- Editable/password nodes and nodes identified by sensitive labels or resource IDs are discarded with their subtrees.
- A maximum depth, node count, and text length bound traversal and storage. History is local-only, limited to 20 scans, and clearable.

## Important platform limitation
Android's public Accessibility API does not provide a universal, cryptographically reliable “this is a Telegram Mini App” flag. The official Telegram package plus a visible WebView subtree is a conservative gate, but could also match another Telegram WebView surface. The implementation fails closed when either condition is absent. Manual testing must confirm the actual Telegram Mini App tree exposed on the target device; do not claim Mini App exclusivity beyond this gate until verified.

## Minimal architecture
- **Activity:** requests notification permission, opens Android Accessibility settings, and displays the bounded local history with a clear action.
- **Notification:** ongoing low-importance notification with a single explicit scan action.
- **Broadcast receiver:** forwards the action only to the in-process AccessibilityService instance.
- **Accessibility adapter:** reads the active root only after a user action; it never performs actions on the target UI.
- **Policy:** validates package/WebView presence, excludes sensitive subtrees, and bounds output.
- **Data:** private SharedPreferences; no network upload, screenshots, credentials, or raw accessibility-tree export.

## Data contract
Each stored element contains exactly:
- `text`: visible non-sensitive text, or content description when text is absent.
- `type`: accessibility class name.
- `clickable`: whether Android marks the element clickable.

No bounds, view IDs, input contents, window titles, account identifiers, or other metadata are persisted. View IDs are read transiently only to detect sensitive controls.

## Safety boundaries
- Read-only: no `ACTION_CLICK`, gesture dispatch, text entry, global action, or target-app intent.
- The AccessibilityService observes only the official Telegram package and does not retain event payloads.
- The scan is user-triggered from the notification; a missing service, non-Telegram root, or missing WebView yields a status message and no scan record.
- No OCR, screenshots, network requests, bot launch, ad/CAPTCHA handling, wallet/payment inspection, or background automation.
- Accessibility data can be incomplete in WebViews; inaccessible nodes are reported as unavailable rather than guessed.

## Android lifecycle
The user explicitly enables the AccessibilityService in Android Settings. Android/OEM lifecycle and notification permission settings may affect availability. The notification action is not a foreground-service guarantee; scan execution rechecks the active root after the notification shade closes and fails closed if Telegram is not active.

## Privacy
History is local, private to the app, bounded to 20 records, and clearable. Editable/password/sensitive-labelled subtrees are discarded before persistence. No screenshots, raw tree dumps, or account secrets are uploaded. Test fixtures are synthetic.
