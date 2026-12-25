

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
