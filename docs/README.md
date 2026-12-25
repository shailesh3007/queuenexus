# QueueNexus documentation

Start with the [project README](../README.md). This index separates current implementation guidance from historical approved design and execution records. Stage 6 is documentation preparation; it does not close Test, Review, CI or public release.

| Reader | Current starting point | Deeper source |
| --- | --- | --- |
| Developer or judge | [Project guide](PROJECT_GUIDE.md), [evidence index](../evidence/README.md) | [Requirements](REQUIREMENTS.md), [MVP](MVP_SCOPE.md), [acceptance](ACCEPTANCE_CRITERIA.md), [owner decisions](../evidence/03-build/SAAS_OWNER_DECISIONS.md) |
| Architect | [Architecture and command diagrams](PROJECT_GUIDE.md#architecture) | [Design index](design/README.md), [transaction protocol](design/TRANSACTION_PROTOCOL.md), [tenant isolation](planning/SAAS_TENANT_ISOLATION_CONTRACT.md) |
| Database maintainer | [V20 schema catalog and read-only SQL](DATABASE_V20_REFERENCE.md), [physical constraints](DATABASE_V20_PHYSICAL_CONSTRAINTS.md) | [Migration source](../src/main/resources/db/migration/), [historical database design](design/DATABASE_DESIGN.md) |
| API integrator | [Current route inventory](API_V20_REFERENCE.md), [source-derived request/status details](API_V20_SOURCE_DETAILS.md), [response/error matrix](API_V20_CONTRACT_MATRIX.md) | [Detailed approved API contract](design/API_CONTRACT.md), controller DTOs under `src/main/java/io/queuenexus/web/api/` and `platform/` |
| Platform, tenant or service staff | [Role guide](ROLE_GUIDE.md) | [Manual acceptance checklist](design/MANUAL_ACCEPTANCE_CHECKLIST.md), [frontend workflows](design/FRONTEND_WORKFLOWS.md) |
| Operator | [Portable private package](../deploy/README.md), [setup limits and configuration](PROJECT_GUIDE.md#local-development-and-configuration) | [Private deployment runbook](design/DEPLOYMENT_RUNBOOK.md), [future Google Cloud plan](design/GOOGLE_CLOUD_DEPLOYMENT_PLAN.md), [operations](design/OPERATIONS_AND_RECOVERY.md), [SMTP](design/ENQUIRY_SMTP_CONFIGURATION.md) |
| Security reviewer | [Security boundary](PROJECT_GUIDE.md#security-and-privacy) | [Security design](design/SECURITY_DESIGN.md), [latest SD-04 assessment](../evidence/07-ship/PROMPT50_1_SECURITY_REMEDIATION.md), [release readiness](design/RELEASE_READINESS.md) |
| Tester | [Verification and limits](PROJECT_GUIDE.md#status-and-limitations) | [Stage 4 reconciliation](../evidence/04-test/PROMPT47_FINAL_RECONCILIATION.md), [test strategy](design/TEST_STRATEGY.md), [MT campaign](../evidence/04-test/UNIFIED_ACCEPTANCE_CAMPAIGN.md) |
| Presenter | [3–5 minute synthetic walkthrough](DEMO_SCRIPT.md) | [Evidence by stage](../evidence/README.md) |

The approved scheduling rules are in [scheduling](design/SCHEDULING_ENGINE.md), [lifecycle](design/LIFECYCLE_SPECIFICATION.md), [engineering decisions](design/ENGINEERING_DECISIONS.md) and [SaaS decisions](../evidence/03-build/SAAS_OWNER_DECISIONS.md). Earlier files retain their original decision/evidence dates; later implementation records do not retroactively change what was verified then. The [secondary research PDF](SECONDARY_RESEARCH_BRIEF.pdf) is preserved.
