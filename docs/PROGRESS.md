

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
