# QueueNexus competition evidence

These records distinguish owner decisions, Codex-assisted work, independent tool results and actual acceptance observations. The eight stages are the project workflow, not a claim that all competition requirements were independently verified. Protected scan JSON, backups, images and credentials remain outside this repository.

| Stage | Objective and representative work | Canonical evidence | Status and remaining gate |
| --- | --- | --- | --- |
| 01 Understand | Problem, user stories, synthetic research limits and MVP scope. | [Summary](01-understand/STAGE_SUMMARY.md), [prompts](01-understand/CODEX_PROMPTS.md), [requirements](../docs/REQUIREMENTS.md). | Completed; do not invent interviews or market adoption. |
| 02 Plan | Architecture, engineering, policy and acceptance decisions. | [Summary](02-plan/STAGE_SUMMARY.md), [approved decisions](../docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md), [design verification](../docs/planning/FINAL_DESIGN_VERIFICATION.md). | Completed/approved baseline; later SaaS decisions apply. |
| 03 Build | Java 21 modular monolith, V1–V20 schema and SaaS implementation. | [Summary](03-build/STAGE_SUMMARY.md), [owner decisions through SA-D135](03-build/SAAS_OWNER_DECISIONS.md), [usage](03-build/CODEX_USAGE.md). | PR #14 merged; no Prompt 52.7 application feature change. |
| 04 Test | Real-MySQL, browser, replay, MT and owner-manual reconciliation. | [Summary](04-test/STAGE_SUMMARY.md), [Prompt 47 ledger](04-test/PROMPT47_FINAL_RECONCILIATION.md), [MT campaign](04-test/UNIFIED_ACCEPTANCE_CAMPAIGN.md). | CI #32 passed 66 unit/150 integration; private final-stack smoke passed, formal owner acceptance pending. |
| 05 Review | Consolidated code/security review and narrow presentation remediation. | [Prompt 47 review](05-review/PROMPT47_CONSOLIDATED_REVIEW.md), [Prompt 47.1 execution](05-review/PROMPT47_1_TARGETED_REMEDIATION.md). | Findings recorded; formal closure pending. |
| 06 Document | README, current architecture/API/schema/user/ops guidance, evidence and demo. | [Committed CI and Mermaid review](06-document/COMMITTED_CI_AND_MERMAID_REVIEW.md), [service errors](../docs/API_V20_SERVICE_ERRORS.md), [docs index](../docs/README.md). | Independent Mermaid rendering passed 20 diagrams; owner final documentation/signoff remains separate. |
| 07 Ship | Release artifact, deployability, exact security and final smoke. | [Prompt 52.7 reconciliation](07-ship/PROMPT52_7_RELEASE_VERIFICATION.md), [exact CI manifest](07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json), [security assessment](../docs/design/RELEASE_SECURITY_ASSESSMENT.md). | CI #32 automated SD-04 passed exact app/runtime/MySQL/Nginx; final-stack smoke, residual Medium/Low review, owner/public authority remain. No public deployment. |
| 08 Automate | Java 21 GitHub Actions and guarded private deployment/backup/restore automation. | [CI workflow](../.github/workflows/s00-ci.yml), [Prompt 52.7 preparation](08-automate/PROMPT52_7_RUNNABLE_AND_CLOUD_PREPARATION.md), [operator guide](../deploy/README.md). | Remote PR #32 and main #33 jobs passed; exact CI bundle is offline-verified, private RC smoke passed, cloud pending. |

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

## Prompt 52.7 — Exact CI artifact and runnable fallback

- [Artifact provenance, security limits and release verification](07-ship/PROMPT52_7_RELEASE_VERIFICATION.md)
- [Exact workflow #32 manifest](07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json)
- [Private runnable and cloud preparation](08-automate/PROMPT52_7_RUNNABLE_AND_CLOUD_PREPARATION.md)

New Codex work verified the complete downloaded CI ZIP, prepared guarded private image loading and documented a conditional Google Cloud path. Docker Desktop was unavailable for final-stack runtime smoke; owner manual acceptance and public deployment authority remain separate. Earlier owner-executed infrastructure remediation is attributed above, without double-counting it as new Codex execution.

## Prompt 52.8 · Current private release status

The exact selected CI32 stack passed isolated initialization, trusted HTTPS, assisted reservation through service completion, password error handling and restart persistence. The [runtime record](07-ship/PROMPT52_8_EXECUTION.md) supersedes the earlier daemon limitation. The [handoff](08-automate/PROMPT52_8_HANDOFF.md) keeps residual security review, manual acceptance, redistribution, billing and public activation with the owner.

## Prompt 53 PDF preparation · December 26

Use one entry per actual input event with its stage, source, revision, excerpt, output and observed result. Deduplicate repeated copies across ledgers, including the repeated Stage 1 assessment. Treat summaries, follow-ups and revisions according to their original labels. No total unique prompt count is asserted. Keep private session exports out of the PDF.

| Stage | Evidence available to quote or summarize after review | PDF gap |
| --- | --- | --- |
| Understand | [Verbatim prompts](01-understand/CODEX_PROMPTS.md), [Codex activities](01-understand/CODEX_USAGE.md), [decisions](01-understand/DECISION_LOG.md). Repository inspection and requirements critique. | Mark synthetic research and owner judgment. |
| Plan | [Tasks](02-plan/CODEX_PROMPTS.md), [tool record](02-plan/CODEX_USAGE.md), approved architecture in stage table. | Attach one reviewed tradeoff and owner outcome. |
| Build | [Build prompts](03-build/CODEX_PROMPTS.md), [usage](03-build/CODEX_USAGE.md), [decisions through SA-D141](03-build/SAAS_OWNER_DECISIONS.md). Java, Maven, Bash, Docker, MySQL and browser work. | Select a prompt, attributable response and tested change together. |
| Test | [Test prompts](04-test/CODEX_PROMPTS.md), [execution](04-test/CODEX_USAGE.md), [replay check](04-test/T06A2_FRESH_BUILD_AND_AUTOMATED_TESTING.md). | Separate historical assertions, CI and owner observations. |
| Review | Prompt 47 and 47.1 reports above and [SA-D122](05-review/SA-D122_PASSWORD_API_ERROR_CONTRACT.md). | Label owner-run RED/GREEN separately. Obtain redacted original exchange if available. |
| Document | [Prompt record](06-document/CODEX_PROMPTS.md), [usage](06-document/CODEX_USAGE.md) and independent Mermaid results above. | Include one rendered diagram and source linkage. |
| Ship | [Owner remediation](07-ship/PROMPT52_INFRASTRUCTURE_REMEDIATION.md), [Codex verification](07-ship/PROMPT52_8_EXECUTION.md), CI32 manifest. | Attach reviewed private demonstration evidence and owner distribution decision. |
| Automate | [Owner integration](08-automate/PROMPT52_RELEASE_INTEGRATION.md), CI workflow and [operator evidence](08-automate/PROMPT52_8_HANDOFF.md). | Capture sanitized CI job and restore excerpts with artifact identifiers. |

Historical Codex ledgers document original implementation and tool-assisted verification. Owner-run ChatGPT assistance includes SA-D122 and hardened infrastructure integration. GitHub Actions supplied the 66/150 and coverage results. New Codex 52.7 reconciled archives, 52.8 exercised the stack, and 52.9 verified extraction, restore and fresh intelligence. These activities share a baseline. Treat implementation summaries as summaries. Obtain the owner's redacted verbatim prompts/responses where a stage lacks paired originals. Stage 3 usage includes GPT-6 and GPT-6.2-sol labels for specific historical entries. Earlier stages explicitly mark identification limits. Carry only individually evidenced model and effort labels. Verified campaign-wide reasoning effort, input/output token ledger, cost and elapsed effort are unavailable. Tools actually used include local shell, Git, Python, Docker Compose, Trivy, browser tooling and documentation research. Keep owner terminal operations and CI execution separately credited.

### Scheduling comparison for the PDF

Show [eight synthetic fixtures × three policies](../docs/design/REPLAY_RESULTS.md) with the [contract](../docs/planning/REPLAY_CONTRACT.md). All 24 historical comparisons matched across US-English forward and Turkish reverse. S03 ordinary P90 was 9/59/29 minutes for FIFO/Strict Priority/Arrival-Aware Fair with n=2 each. S08 closing left 2/3/3 ordinary arrivals unstarted. Show the tradeoff, denominators, unfinished counts and original fixture limitations. Production effects remain unmeasured.

### Manual evidence retained under SA-D138

[Prompt 47](04-test/PROMPT47_FINAL_RECONCILIATION.md) preserves 20 owner-reported observations and [Prompt 47.1](05-review/PROMPT47_1_TARGETED_REMEDIATION.md) covers focused presentation corrections. AC-11 remains owner-reported under 30 seconds without a stopwatch value. Formal closure still needs MA-01 capacity, cutoff, duplicate and maximum negatives, MA-05 duplicate/invalid arrival, MA-06/07/09 fairness, MA-08 priority/audit, MA-10 boundary, MA-11 counter denial, MA-13 pause/resume, MA-15 corrections/closing, MA-16 outage, MA-17/18 role/configuration, MA-19/20 formal restart and remaining customer and SaaS cases including MA-CX-01–03 and MA-B02. Retain individual [checklist](../docs/design/MANUAL_ACCEPTANCE_CHECKLIST.md) marks. MAN-023 follows SA-D106. MAN-045/047–049 need precise observations. Clean install and restore supply automation evidence only.
