# MiniApp-AI — Approved Product Scope

**Decision date:** 2026-12-25  
**Status:** Approved product direction; future execution capabilities are not yet implemented.

## 1. Product purpose

MiniApp-AI is a personal Android agent that understands tasks presented inside Telegram Mini Apps and, when technically possible, permitted, safe, and verifiable, carries them out on the user's behalf. It is not a general-purpose shopping, buying, selling, payment, or financial-transaction agent.

The current repository implementation is still a read-only inspector/semantic-understanding foundation. This document defines the approved target direction; it does not claim that the future task-execution engine exists or authorize a new implementation phase.

## 2. Task complexity taxonomy

### Class 1 — Simple tasks: first task-execution release

Initial supported task families should focus on:
- Watching an advertisement through the genuine ad-provider flow.
- Waiting for the advertisement's valid completion state and closing it only when the provider exposes a permitted close action. An **X** is one possible close affordance, not a hard-coded universal requirement.
- Verifying that the ad/task/reward state was actually registered before moving to another ad.
- Subscribing to a Telegram channel explicitly required by the current task.
- Opening another Mini App only when it is a required step of the task currently being handled.
- Bounded simple actions such as daily check-in, collecting a clearly identified reward, or moving to the next available task when its meaning and outcome are clear.

The first execution release should be limited to this class. A task is not simple merely because it has a button; the agent must understand the goal, target, preconditions, and success evidence.

### Class 2 — Complex external tasks: later update

Deferred task families include:
- Subscribing to YouTube channels.
- Watching YouTube videos where the task requires a genuine viewing condition.
- Opening websites and completing bounded tasks on them.

These tasks require separate feasibility, platform-policy, account-consent, navigation, and verification work before implementation.

### Class 3 — Very complex nested tasks: later update

A task in a primary Mini App may require the agent to:
1. open another Mini App;
2. understand the child Mini App's task list and task instructions;
3. execute supported child tasks (which may themselves resemble Class 1 tasks);
4. return to the originating Mini App; and
5. verify that the parent task registered completion.

This is nested task orchestration, not merely opening a link. It requires bounded decomposition, parent/child state tracking, cycle detection, and recovery. It is deferred until the simple-task engine is stable.

## 3. Multiple ordered Primary Task Apps

The user may select **multiple Primary Task Apps** and define their order.

Rules:
- Every selected app is an approved source of primary tasks.
- The agent works on one current primary app at a time.
- It processes the safely actionable tasks in that app before advancing to the next app in the user's configured order.
- It does not leave the current primary app to search for unrelated tasks in another app.
- It may open another app or Mini App when that is a necessary sub-step of a task belonging to the current primary app.
- After the external step, it returns to the originating primary app and verifies whether the task was registered.
- Before advancing, it records tasks that are completed, partially completed, blocked, unsupported, ambiguous, failed, or awaiting user action. It must not silently abandon a task or wait forever on it.
- It never adds, reorders, or substitutes primary apps without the user's direction.

## 4. Understand the workflow, not just the button

For each task, the agent must identify:
- the user's/task provider's goal;
- the intended target and its identity;
- prerequisites and required permissions;
- the expected sequence of states;
- external apps or dependencies, if any;
- trustworthy evidence that proves completion;
- safe timeout, retry, stop, and recovery conditions.

Execution must be a task-specific state machine. It must not repeatedly tap a control without observing the resulting state.

### Example: genuine ad-view workflow

1. Identify the ad task and its start control.
2. Confirm that the ad provider's normal presentation flow can be used.
3. Start the ad and verify that it actually opened.
4. Wait for genuine completion evidence or the provider's valid close state.
5. Detect the close affordance actually shown (for example, an X when available) and use it only when closing is permitted.
6. Verify return to the originating Mini App.
7. Verify that the app/provider registered the view or reward.
8. Only then continue to the next ad.

The agent must not close early, fake a view, synthesize watch time, bypass ad verification, or claim an unconfirmed reward. If it cannot recognize the valid completion/close state, it stops safely after a bounded wait and reports the limitation.

## 5. Capability and honesty gate

Before any task action, the agent checks whether:
- it understands the task sufficiently;
- the target app and target element are accessible;
- the required action is supported by Android and the target app;
- the necessary permission/account state is available;
- the action is within user-authorized scope and applicable platform/provider rules;
- completion can be verified.

The result must be one of:
- **Supported:** can execute and verify.
- **Partially supported:** can complete independent safe steps, but some steps are unavailable.
- **Unsupported:** lacks the technical capability or permission.
- **Ambiguous:** task/target/result is unclear and needs clarification.
- **Requires user action:** login, permission, confirmation, or an unavailable interaction is needed.

A tap, navigation event, or disappearance of a button is not by itself proof of success. The agent reports exactly what happened and what remains.

## 6. Safety and exclusions

- No buying, selling, payments, wallet operations, transfers, withdrawals, or other financial transactions.
- No fake ad impressions, fabricated viewing time, false subscriptions, false rewards, or verification bypass.
- No CAPTCHA bypass or evasion of platform/provider controls.
- Respect applicable platform, app, and ad-provider terms and technical restrictions.
- Channel subscriptions are performed only when explicitly required by a task the user authorized. Do not unsubscribe or undo memberships unless separately requested.
- Sensitive or consequential actions require explicit approval.
- Ambiguous targets, inaccessible UI, missing completion evidence, and unexpected screen states fail safely.
- Minimize accessibility data collection; never capture or retain passwords, tokens, payment data, wallet secrets, or unrelated personal content.

## 7. Staged delivery

| Stage | Scope | Delivery intent |
|---|---|---|
| Current foundation | Read-only Telegram Mini App inspection and evidence-based semantic interpretation | Existing implementation; does not execute tasks |
| First task-execution release | Class 1 simple tasks + multiple ordered Primary Task Apps + capability checks + workflow verification | Highest priority future release |
| Later update | Class 2 YouTube and website tasks | Deferred until feasibility and policy review |
| Later advanced update | Class 3 nested Mini App task workflows | Deferred until the simple workflow engine is reliable |

Each stage requires its own explicit authorization, architecture and risk review, acceptance criteria, tests, CI on the exact final PR head, and real-device validation. Approval of this product direction is not approval to start the next development phase or merge any pull request.

## 8. Target architecture capabilities

The future architecture should separate:
- Primary App Queue / Scope Manager.
- Task Understanding and Complexity Classification.
- Capability and Safety Gate.
- Task Workflow Intelligence Engine.
- Narrowly scoped platform/app executors.
- Parent/child task orchestration for Class 3.
- Result Verification Engine.
- Task Journal, recovery, and user-facing reporting.

The current read-only implementation remains the safety baseline until each future capability is separately designed, implemented, and validated.
