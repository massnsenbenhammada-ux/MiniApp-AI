

## 2026-12-25 — Approved product scope documented: three task classes and ordered primary apps

- User decision: the long-term product is an assistant for understanding and carrying out tasks in Telegram Mini Apps, not a general buy/sell or financial transaction agent.
- Task taxonomy approved:
  1. Simple tasks are the first task-execution release: genuine ad viewing, Telegram channel subscriptions, opening another Mini App when required by a task, and other bounded simple tasks such as daily check-ins/reward claims.
  2. Complex tasks are deferred to later updates: YouTube channel subscriptions, video viewing, and website tasks.
  3. Very complex tasks are deferred to later updates: a task in a primary Mini App opens another Mini App and requires the agent to understand and execute child tasks there before returning to the parent.
- Primary-app rule approved: the user may select multiple primary apps and order them. The agent finishes or explicitly accounts for tasks in the current primary app before advancing to the next selected primary app. External apps/Mini Apps may be opened only as required sub-steps of a task owned by the current primary app; the agent then returns and verifies in the parent app.
- Workflow rule approved: understand task intent and required steps, inspect capability and safety, execute only supported steps, wait for genuine state transitions (for ads, an X close control is an example rather than a universal signal), verify completion independently, and report unsupported/ambiguous/blocked outcomes honestly.
- Safety: no fake ad impressions, early ad closure, verification bypass, fabricated rewards, purchases, sales, payments, wallet operations, transfers, or withdrawals. Do not claim task execution is implemented.
- ODRCA-Plus documentation-only risk assessment: changes are confined to project documentation. No Kotlin source, Gradle configuration, Android permissions, runtime behavior, persistence schema, or CI workflow is changed. Main risks are contradictory scope statements and accidentally treating future capabilities as implemented; mitigations are explicit current-vs-future labels, a single product-scope document, and preserving existing Phase 2 status.
- Verification: documentation consistency, diff review, and CI on the exact PR head are required. No local Gradle/Android runtime check is applicable to a documentation-only change; CI still must pass on the exact final head.
- This records approved product direction only. It does not start the first task-execution phase, change current Phase 2 completion status, or authorize merging the PR.
