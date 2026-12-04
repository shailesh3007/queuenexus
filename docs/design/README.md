# Detailed engineering design

**Stage 2 Task 07 · Engineering approvals consolidated. Implementation and technical verification remain pending.** The approved product baseline is [D-01–D-06](../planning/APPROVED_ARCHITECTURE_DECISIONS.md), [P-01–P-09](../planning/APPROVED_REMAINING_DECISIONS.md), and [C-01/C-02](../planning/APPROVED_CONFLICT_RESOLUTIONS.md). ED-01–ED-15 are owner-approved, with scope and evidence detailed in the [final verification report](../planning/FINAL_DESIGN_VERIFICATION.md). The design describes future implementation. [Engineering decisions](ENGINEERING_DECISIONS.md) · [Implementation backlog](../planning/IMPLEMENTATION_BACKLOG.md)

1. [Architecture](ARCHITECTURE.md), [data model](DATABASE_DESIGN.md) and [lifecycle](LIFECYCLE_SPECIFICATION.md).
2. [Scheduling](SCHEDULING_ENGINE.md) and [transaction protocol](TRANSACTION_PROTOCOL.md).
3. [API](API_CONTRACT.md), [security and retry credentials](SECURITY_DESIGN.md), and [same-origin workflow](FRONTEND_WORKFLOWS.md).
4. [Operations, deployment and recovery](OPERATIONS_AND_RECOVERY.md), [replay and metrics](REPLAY_DESIGN.md), and [verification](TEST_STRATEGY.md).

Security owns the retry and encrypted delivery contract. Operations combines deployability, audit, restart and retention because their validation relies on the same data and key lifecycle. Lifecycle owns command names and transitions, transactions own atomic execution, and API maps those commands to actor-facing operations. This avoids repeating rules in UI and transport.

Review the [remaining decisions](../planning/REMAINING_DECISIONS.md) and [cross-design review](ENGINEERING_DECISIONS.md) before approving implementation.
