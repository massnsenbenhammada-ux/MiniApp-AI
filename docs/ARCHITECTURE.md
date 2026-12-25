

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
