# Stage 2 decision log

| Kind | Record |
| --- | --- |
| Original Task 01 Codex recommendations | Half-open eligibility, static quotas, per-ticket fairness, serialized dispatch, explicit lifecycle, durable scoped repeat safety. The Task 01 assessment also registered D-07–D-13. |
| Owner approval and revisions | D-01–D-06 approved with two booking modes, linked replacements and on-site recovery, protected precedence and per-service gates, pessimistic MySQL coordination, expanded lifecycle and authority, separate credentials and durable outcomes. [Full approved decisions](../../docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md) |
| Owner evidence | One firsthand clinic observation informed sequence booking and missed-turn recovery. [Research note](../../docs/research/RESEARCH_LIMITATIONS.md) |
| Task 02 Codex findings | Ordering, accounting, correction, outage and credential contracts still need decisions. Revised scope is high risk for the one-month schedule. [Reconciliation](../../docs/planning/REQUIREMENTS_RECONCILIATION.md) |
| Task 02 historical proposal status | P-01–P-09 were proposals at that point. P1 and P2 enhancements remain outside mandatory workflow. [Remaining decisions](../../docs/planning/REMAINING_DECISIONS.md) |

[Actual prompts](CODEX_PROMPTS.md) · [Historical Stage 1 decision log](../01-understand/DECISION_LOG.md)

## Task 03 owner decisions and Task 04 reconciliation

The owner approved P-01–P-09 and supplied the governing text in [Official Codex Prompt 06](CODEX_PROMPTS.md#official-codex-prompt-06--task-04). This supersedes the pending proposal status above. Task 04 recorded the refinements to D-01–D-06, preserved the release scope and identified C-01 (session and grace) and C-02 (cross-category age) for human clarification. No new resolution was selected. [Approved baseline](../../docs/planning/APPROVED_REMAINING_DECISIONS.md) · [Remaining decisions](../../docs/planning/REMAINING_DECISIONS.md)

## Task 05 · Official Codex Prompt 07

The owner approved C-01 controlled closing with preventive inventory validation and C-02 age based on the valid eligibility episode. Task 05 reconciled those approvals without removing P0. Schema, transaction, API, security, replay and test decisions are proposed engineering choices awaiting review. No new product blocker was identified. [Approved C decisions](../../docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md) · [Engineering decisions](../../docs/design/ENGINEERING_DECISIONS.md)

## Task 07 · Official Codex Prompt 08

The owner explicitly approved ED-01–ED-15 and supplied refinements. This supersedes the Task 05 proposed status. Technical validation remains pending. The owner also declared 37 effort days and 148 productive hours. Codex retained the 148-hour build/release estimate, removed completed human engineering review from future work and estimated two hours for remaining finalization. No verified submission deadline or implementation authorization was supplied. [Approvals](../../docs/design/ENGINEERING_DECISIONS.md) · [Verification](../../docs/planning/FINAL_DESIGN_VERIFICATION.md)

## Task 08 · Revised Official Codex Prompt 09

The owner accepted Prompt 08 and authorized Stage 2 documentation finalization, one commit and a normal push to origin/main. The owner confirmed December 31, 2026 and supplied the submission-form requirements. This supersedes the prior 37-day calendar assumption and earlier unexecuted Prompt 09. P0 and all approved decisions and release gates remain intact. The 148-hour implementation forecast remains provisional, and the 135-hour optimization goal remains unvalidated. Increased daily availability, exact cutoff and accelerated calendar still require confirmation. Stage 3 is not authorized. [Delivery baseline](../../docs/planning/DELIVERY_BASELINE.md)
