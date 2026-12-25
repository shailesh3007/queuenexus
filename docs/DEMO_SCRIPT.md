# Synthetic competition walkthrough

**Approximate 3–5 minute narration plan; not executed in Prompt 48.** Use only prepared synthetic records and redacted screens. Do not show private credentials, owner accounts or protected configuration.

| Time | Show and say |
| --- | --- |
| 0:00–0:30 | Explain the customer problem: uncertain waits, early/late arrival, walk-in conflicts and missed calls. Introduce QueueNexus as an industry-neutral, arrival-aware orchestration platform. |
| 0:30–1:00 | Show a DRAFT business, separate entitlement, 15-permission ceiling and service/counter configuration. Explain that a tenant slug routes to a workspace but does not grant access. |
| 1:00–1:40 | In a synthetic portal, choose service/date and an arrival window or sequence session. Confirm one booking, hide private receipt values, and explain that capacity is authoritative at commit. |
| 1:40–2:20 | At reception, verify physical arrival and check in to receive a queue token; mention phone-free walk-ins. |
| 2:20–3:00 | At a compatible counter, Call Next, show the policy reason and bounded overtaking, then start/complete service. The operator performs physical service outside the transaction. |
| 3:00–3:35 | Show a prepared missed-turn return or interruption reconciliation state. State that recovery requires current eligibility and authorization; do not improvise a live time boundary. |
| 3:35–4:15 | Show tenant-scoped reports/audit and explain scoped credentials, exact-proof recovery, CSRF, current grants and durable outcomes. |
| 4:15–5:00 | Show the Java 21 modular monolith/MySQL/Nginx diagram and evidence index. Describe Codex-assisted planning, implementation, diagnosis and documentation with owner decisions and independent tools separately attributed. Disclose that manual/CI/final release gates and SD-04 remain open; there is no approved public deployment. |

Optional longer demonstration: compare FIFO and arrival-aware policy replay using the recorded canonical suite; configure a synthetic salon or photography studio; show cancellation/replacement, counter outage hold and tenant isolation. Do not claim the illustrative businesses were manually exercised. [Role guide](ROLE_GUIDE.md) · [Evidence index](../evidence/README.md) · [Current status](design/RELEASE_READINESS.md).

## Private reproducible package while SD-04 is open

This is a **preparation checklist**, not a record of an owner demonstration or manual acceptance. The repository-based inactive candidate is identified in the [Prompt 51 manifest](../evidence/07-ship/PROMPT51_CANDIDATE_MANIFEST.json); it was built from an uncommitted worktree and is not a signed release. Use the [portable private operator guide](../deploy/README.md) with a new project name, loopback port and freshly generated synthetic secrets. Keep SMTP disabled. Never reuse the `qn441` owner project, its database, credentials, TLS files or volume. The package includes the [project guide](PROJECT_GUIDE.md), [role guide](ROLE_GUIDE.md), [91-route API map](API_V20_REFERENCE.md), [V20 database reference](DATABASE_V20_REFERENCE.md), [testing evidence](../evidence/04-test/PROMPT47_FINAL_RECONCILIATION.md) and [Codex provenance](../evidence/06-document/PROMPT48_DOCUMENTATION_REPORT.md#codex-contribution-and-provenance).

For a recording, prepare an isolated synthetic fixture and review every visible screen for credentials, customer fields and operator configuration before capture. The script above is narration guidance; it does not claim that each optional branch was demonstrated. A private recording has no live public URL. The owner must verify the challenge's current submission form, cutoff and whether a runnable private release meets its official rules; the owner-supplied requirements are summarized in [the delivery baseline](planning/DELIVERY_BASELINE.md). Public deployment still requires SD-04 and all independent release gates.
