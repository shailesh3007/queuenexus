# Risk register

Likelihood and impact are preliminary qualitative judgments for the one-month demo. See [open questions](OPEN_QUESTIONS.md) and [acceptance criteria](ACCEPTANCE_CRITERIA.md) for follow-up.

| ID | Area and exposure | Likelihood | Impact | Mitigation | Residual risk |
| --- | --- | --- | --- | --- | --- |
| R-01 | Business · Customers may find conditional reservation preference weak or perceive overtakes as unfair. | Medium | High | State the booking promise, explain dispatch, and report outcomes by cohort. | Acceptance and willingness to pay remain unvalidated. |
| R-02 | Business · Differentiation may overlap competitors. | Medium | Medium | Demonstrate policy behavior directly and maintain evidence labels. | Feature parity is unknown. |
| R-03 | Operational · Fake reservations can exhaust booking quota. | Medium | Medium | Limit quota, release cancelled slots, expire unclaimed bookings, and keep these bookings out of live dispatch. | Quota abuse before expiry remains possible. |
| R-04 | Technical · Simultaneous calls or retries can duplicate tokens or assignments. | High | High | Define uniqueness and retry semantics and exercise concurrent dispatch and lost responses. | Untested contention patterns remain possible. |
| R-05 | Technical · Counter overlaps or concurrent events may cause unfair bypass counts or inefficient routing. | High | High | Settle fairness and ordering semantics and replay overlaps, closures, and priority bursts. | Sustained overload still creates long waits. |
| R-06 | Operational · Failure during a call or check-in can leave state uncertain. | Medium | High | Test application restart and define explicit staff recovery and resolution. | Longer outages require facility fallback. |
| R-07 | Security · Unauthorized priority, status enumeration, or data leakage through logs. | Medium | High | Enforce server-side authority, minimize exposed fields, use opaque references, and audit sensitive actions. | A leaked reference can still expose status within its scope. Cross-tenant risks must be tested before shared deployment. |
| R-08 | Adoption · Check-in adds reception work or excludes phone-free customers. | Medium | High | Time assisted flows and demonstrate a phone-free visit. | Adoption and field timing remain unmeasured. |
| R-09 | Delivery · P1 work consumes time needed for P0 hardening and demo evidence. | High | High | Gate enhancements on stable P0 and review progress against the delivery sequence. | A late blocker can still compress validation time. |
| R-10 | Safety and privacy · Demo input or staff priorities could be misunderstood as clinical information or triage. | Low | High | Use synthetic labels and data, generic verification, and explicit facility emergency escalation. | Viewers may still need the boundary explained. |
| R-11 | Legal and branding · Name clearance is incomplete. | Unknown | Medium | Document competition approval and revisit clearance before public commercialization. | Trademark and domain availability are unconfirmed. |
