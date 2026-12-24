# Detailed engineering design

**Historical Stage 2 design index.** The approved product baseline is [D-01–D-06](../planning/APPROVED_ARCHITECTURE_DECISIONS.md), [P-01–P-09](../planning/APPROVED_REMAINING_DECISIONS.md), and [C-01/C-02](../planning/APPROVED_CONFLICT_RESOLUTIONS.md). ED-01–ED-15 were owner-approved; later V20 implementation and SA-D1–SA-D121 decisions are recorded separately. Read the [current project guide](../PROJECT_GUIDE.md), [V20 schema](../DATABASE_V20_REFERENCE.md), [current API route inventory](../API_V20_REFERENCE.md) and [release status](RELEASE_READINESS.md) before applying an older design example. This file preserves design provenance rather than claiming implementation remains pending. [Engineering decisions](ENGINEERING_DECISIONS.md) · [Implementation backlog](../planning/IMPLEMENTATION_BACKLOG.md)

1. [Architecture](ARCHITECTURE.md), [data model](DATABASE_DESIGN.md) and [lifecycle](LIFECYCLE_SPECIFICATION.md).
2. [Scheduling](SCHEDULING_ENGINE.md) and [transaction protocol](TRANSACTION_PROTOCOL.md).
3. [API](API_CONTRACT.md), [security and retry credentials](SECURITY_DESIGN.md), and [same-origin workflow](FRONTEND_WORKFLOWS.md).
4. [Operations, deployment and recovery](OPERATIONS_AND_RECOVERY.md), [portable private package](../../deploy/README.md), [future Google Cloud plan](GOOGLE_CLOUD_DEPLOYMENT_PLAN.md), [replay and metrics](REPLAY_DESIGN.md), and [verification](TEST_STRATEGY.md).

Security owns the retry and encrypted delivery contract. Operations combines deployability, audit, restart and retention because their validation relies on the same data and key lifecycle. Lifecycle owns command names and transitions, transactions own atomic execution, and API maps those commands to actor-facing operations. This avoids repeating rules in UI and transport.

Review the [remaining decisions](../planning/REMAINING_DECISIONS.md) and [cross-design review](ENGINEERING_DECISIONS.md) before approving implementation.
