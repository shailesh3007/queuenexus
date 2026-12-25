# QueueNexus competition evidence

These records distinguish owner decisions, Codex-assisted work, independent tool results and actual acceptance observations. The eight stages are the project workflow, not a claim that all competition requirements were independently verified. Protected scan JSON, backups, images and credentials remain outside this repository.

| Stage | Objective and representative work | Canonical evidence | Status and remaining gate |
| --- | --- | --- | --- |
| 01 Understand | Problem, user stories, synthetic research limits and MVP scope. | [Summary](01-understand/STAGE_SUMMARY.md), [prompts](01-understand/CODEX_PROMPTS.md), [requirements](../docs/REQUIREMENTS.md). | Completed; do not invent interviews or market adoption. |
| 02 Plan | Architecture, engineering, policy and acceptance decisions. | [Summary](02-plan/STAGE_SUMMARY.md), [approved decisions](../docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md), [design verification](../docs/planning/FINAL_DESIGN_VERIFICATION.md). | Completed/approved baseline; later SaaS decisions apply. |
| 03 Build | Java 21 modular monolith, V1–V20 schema and SaaS implementation. | [Summary](03-build/STAGE_SUMMARY.md), [owner decisions through SA-D121](03-build/SAAS_OWNER_DECISIONS.md), [usage](03-build/CODEX_USAGE.md). | Build stage completed historically; current worktree has later uncommitted changes. |
| 04 Test | Real-MySQL, browser, replay, MT and owner-manual reconciliation. | [Summary](04-test/STAGE_SUMMARY.md), [Prompt 47 ledger](04-test/PROMPT47_FINAL_RECONCILIATION.md), [MT campaign](04-test/UNIFIED_ACCEPTANCE_CAMPAIGN.md). | Substantial evidence; formal manual, committed CI, integrated and security gates open. |
| 05 Review | Consolidated code/security review and narrow presentation remediation. | [Prompt 47 review](05-review/PROMPT47_CONSOLIDATED_REVIEW.md), [Prompt 47.1 execution](05-review/PROMPT47_1_TARGETED_REMEDIATION.md). | Findings recorded; formal closure pending. |
| 06 Document | README, current architecture/API/schema/user/ops guidance, evidence and demo. | [Prompt 48 report](06-document/PROMPT48_DOCUMENTATION_REPORT.md), [Prompt 51 record](08-automate/PROMPT51_FINAL_REPOSITORY_READINESS.md), [docs index](../docs/README.md). | 91-route source matrix and V20 constraints checked; independent Mermaid rendering, exhaustive service errors and owner signoff remain. |
| 07 Ship | Release candidate, deployability, exact security and final smoke. | [Release readiness](../docs/design/RELEASE_READINESS.md), [Prompt 51 manifest](07-ship/PROMPT51_CANDIDATE_MANIFEST.json), [SD-04 assessment](../docs/design/RELEASE_SECURITY_ASSESSMENT.md). | New dirty-tree app scan has zero Critical/High; **SD-04 blocked** by unresolved Oracle/Nginx Highs and final gates. No public deployment. |
| 08 Automate | Java 21 GitHub Actions and guarded private deployment/backup/restore automation. | [CI workflow](../.github/workflows/s00-ci.yml), [Prompt 51 execution](08-automate/PROMPT51_FINAL_REPOSITORY_READINESS.md), [operator guide](../deploy/README.md). | Local full suite, Oracle init/restore/rollback and gate behavior checked; remote committed CI and formal automation acceptance pending. |

The previously reported 216/216 Java, 69/69 browser/print, 24/24 replay and 33/33 MT case results belong to documented baselines. Prompt 47.1 later ran focused checks on a different inactive candidate; do not add the counts or present them as current committed GitHub CI. Owner-reported manual results remain owner-reported. [Codex contribution account](06-document/PROMPT48_DOCUMENTATION_REPORT.md#codex-contribution-and-provenance) links representative work without invented model/token/time metrics.

Prompt 51 separately ran a new complete **66-unit/150-real-Oracle-MySQL** local suite on the dirty repository source and assessed its exact rebuilt application image. These are local results, not committed CI; historical replay, MT and browser evidence was reused only where change impact allowed. Formal owner manual acceptance is paused. Protected raw scan, backup and logs remain outside public Git.


## December 24 final delivery verification

- [Committed CI and independent Mermaid review](06-document/COMMITTED_CI_AND_MERMAID_REVIEW.md)
- [SA-D122 password API remediation](05-review/SA-D122_PASSWORD_API_ERROR_CONTRACT.md)
- [Canonical SaaS owner decisions](03-build/SAAS_OWNER_DECISIONS.md)
- [V20 service-level API error reference](../docs/API_V20_SERVICE_ERRORS.md)

The original committed verification passed 216 automated tests and
the 96.34% core line coverage gate. Independent Mermaid rendering
passed all 20 diagrams after one targeted documentation correction.

SA-D122 subsequently passed focused RED-GREEN regression verification.
Full committed CI verification is still required for the new candidate.

Manual acceptance remains paused. Public deployment remains blocked
by SD-04. The owner environment remains unchanged.

## Prompt 52 — Final infrastructure remediation

- [Infrastructure remediation and compatibility](07-ship/PROMPT52_INFRASTRUCTURE_REMEDIATION.md)
- [Permanent release integration](08-automate/PROMPT52_RELEASE_INTEGRATION.md)

ChatGPT-assisted and owner-executed work, distinct from
the original Codex implementation campaign.
