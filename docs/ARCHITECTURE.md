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

## Approved future product direction — task automation (2026-12-25)

The read-only inspector described above is the **current implemented technical baseline**. The following is the approved product direction for future, separately authorized development; it is not a claim that task execution exists today.

See [PRODUCT_SCOPE.md](PRODUCT_SCOPE.md) for the authoritative product scope and task taxonomy.

### Task classes

1. **Simple tasks — first task-execution release:** watch a legitimate in-app ad through its normal provider flow; wait for a genuine completion/close state (an X close control is one possible UI signal, not a universal rule); close only when permitted; verify return and task/reward state; subscribe to a Telegram channel when explicitly required by the task; open another Mini App only as a required step of the current task; perform similarly bounded daily check-ins or reward claims when the target and outcome are clear.
2. **Complex external tasks — later update:** subscribe to YouTube channels, watch YouTube videos, and open/use websites for bounded tasks. These may require an external app or browser and must remain subordinate to the current primary-app task.
3. **Very complex nested tasks — later update:** a task in a primary Mini App opens another Mini App and requires the agent to understand and execute one or more tasks inside that child Mini App, potentially including the simple task types above, then return to the parent and verify completion.

### Multiple ordered Primary Task Apps

- The user may select **more than one** Primary Task App and set their order.
- The agent processes the available tasks in the current primary app first.
- It may open a non-primary external app or another Mini App only when that is a necessary step of a task belonging to the current primary app.
- After the current app's tasks have been completed, safely attempted, or explicitly recorded as blocked/unsupported/awaiting user input, the agent advances to the next user-selected primary app in the configured order.
- It must not independently search for unrelated tasks in other apps or silently add apps to the user's primary-app list.
- After an external dependency step, it returns to the originating primary app and verifies whether that app registered the result.

### Task understanding and workflow execution

Future execution must be state- and evidence-driven, not blind repeated tapping. For each task, the agent must:
1. identify the task goal, target, preconditions, expected completion evidence, and any external dependency;
2. inspect whether the current screen and target are actually accessible and unambiguous;
3. check capability, permissions, app availability, platform/provider constraints, and safety before acting;
4. select or construct a task-specific workflow with explicit states, waits, timeouts, and recovery paths;
5. verify the result using a trustworthy UI/provider/app signal before marking the task complete;
6. report completed, partially completed, blocked, unsupported, ambiguous, or failed outcomes honestly.

For ad viewing, the workflow must use the provider's genuine presentation and completion flow. It waits for valid completion evidence and then uses the close affordance the ad actually exposes (for example, an X when available). It must not close early, fabricate an impression, bypass ad verification, or claim a reward that the app/provider did not confirm. If the close control or completion evidence cannot be identified safely, it waits within a bounded timeout and then reports the limitation.

### Capability gate and safety boundaries

- A task is executable only when the agent can understand its goal, identify the relevant target, perform the required interaction through supported means, and verify the outcome.
- Outcomes of the preflight are: supported, partially supported, unsupported, ambiguous/needs clarification, or requires user action/permission.
- Partial work may proceed only when remaining steps are independent and safe; blocked steps must be recorded and reported.
- Never invent success. A tap or screen transition alone is not proof of task completion.
- No buying, selling, payments, wallet operations, transfers, withdrawals, or other financial transactions are part of the approved task scope.
- No CAPTCHA bypass, fake ad views, fabricated subscriptions/views, evasion of platform/provider controls, or actions that violate applicable platform or provider rules.
- Account membership changes such as channel subscriptions must be within the task the user authorized; do not unsubscribe or undo memberships unless separately requested.
- Sensitive or consequential actions require an explicit approval gate; ambiguous targets or states fail closed.

### Architecture direction for future phases

The target design should separate:
- **Primary App Queue / Scope Manager:** user-selected ordered primary apps and current-app ownership.
- **Task Understanding & Classification:** parse task instructions, targets, dependencies, and complexity.
- **Capability & Safety Gate:** decide whether the task can be performed safely and verified.
- **Task Workflow Engine:** state machine for task-specific steps, waits, timeouts, retry limits, and recovery.
- **Platform Executors:** narrowly scoped adapters for Telegram channel membership, ad-provider flows, app navigation, and later YouTube/browser tasks.
- **Result Verification:** independent confirmation of task state/reward in the originating Mini App.
- **Task Journal & Reporter:** durable per-step outcomes and honest user-facing status.

Do not implement these components as part of a documentation-only change. Each execution capability requires its own approved phase, platform feasibility review, threat/privacy review, automated regression coverage, and real-device validation.


## Semantic knowledge base

The approved Phase 2 semantic-knowledge-base design, data contract, external-resource licensing policy, offline/privacy requirements, rollout increments, and acceptance criteria are specified in [SEMANTIC_KNOWLEDGE_BASE.md](SEMANTIC_KNOWLEDGE_BASE.md). This is a design decision only; no external lexical corpus is bundled and no runtime behavior changes until the relevant implementation PR is reviewed and validated.
