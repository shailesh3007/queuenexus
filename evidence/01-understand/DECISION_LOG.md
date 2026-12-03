# Stage 1 decision log

| Topic | Original proposal | Codex assessment | Approved owner decision |
| --- | --- | --- | --- |
| Target | Serve clinics, diagnostic centres, banks, retail, and other appointment-based sites. | Demonstrate one diagnostic-centre front desk with two counters and services. | Generic engine with one synthetic diagnostic centre and explicitly configured service capabilities. |
| Reservations | Balance remote bookings and walk-ins and manage no-shows. | Use a same-day window, verify arrival, cap bookings, and protect compatible capacity. | Adopt a 30-minute window plus 10 minutes early check-in and 10 minutes late grace. Preference starts at the window opening. Expire unclaimed bookings and release unused quota on cancellation. |
| Priority and fairness | Configurable priorities, urgency, and starvation prevention. | Use one verified priority class and bounded overtaking. Handle emergencies outside scheduling. | Verified priority, on-time reservation, and normal walk-in ranks with FIFO within equivalent categories and a shared two-overtake cap. Keep emergency escalation with the facility. |
| Exceptions | Handle closures, skipped customers, and manual corrections. | Define recovery transitions and who can correct them. | Two-minute missed-call grace, authorized requeue at category end if eligible, paused counter exclusion, controlled closure recovery, explicit resolution of in-service tickets, and supervisor correction with audit. |
| Visibility and evidence | Real-time tracking, ETA, explanation, and simulation. | Keep basic status and a repeatable scripted comparison in P0. | Basic interfaces, opaque-reference status, explainable dispatch, scripted comparison, automated tests, reproducible Docker deployment, and GitHub Actions quality checks in P0. |
| Stack and delivery | Java 21, Spring Boot, Maven, MySQL, Redis, Docker, and GitHub Actions. | Defer extra infrastructure and optional UI until the core proves stable. | Modular monolith, Docker Compose, and incremental Redis if justified. Detailed architecture and frontend remain open. |

P1 contains Redis, SSE, basic ETA, QR, public display, cash recording, Razorpay sandbox, and interactive simulation. P2 contains multi-tenant expansion and the other roadmap items in [MVP scope](../../docs/MVP_SCOPE.md). Scope was reduced to preserve time for one developer to deliver and test queue integrity, fairness, and recovery within one month.

Owner approval covers preliminary secondary research for competition development and synthetic demonstration data. Remaining policy and technical choices are recorded in [open questions](../../docs/OPEN_QUESTIONS.md). See the [prompt record](CODEX_PROMPTS.md) for the source approvals.

## Finalization approval

The owner approved the Stage 1 documentation and confirmed the renamed PDF. The PDF bytes match the previously reviewed brief. The latest instruction authorizes a local commit and reserves the push for the owner. Stage 2 remains pending. [Prompt record](CODEX_PROMPTS.md)
