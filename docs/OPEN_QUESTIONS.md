# Open questions for Stage 2

The owner approved D-01–D-06, P-01–P-09, C-01/C-02 and ED-01–ED-15. The original question IDs below now point to remaining clarification or engineering work. [Approved baseline](planning/APPROVED_REMAINING_DECISIONS.md) · [Remaining decisions](planning/REMAINING_DECISIONS.md)

| ID | Remaining work |
| --- | --- |
| OQ-01 | Session and grace defaults are approved. C-01 resolves confirmed grace during closing. Verify scheduler and finalization races. |
| OQ-02 | Very early same-session eligibility and once-only release are approved. Specify claim failure and recovery transitions. |
| OQ-03 | Shared capacity approximation and quota accounting are approved. Design inventory scope, consistency and release under concurrent changes. |
| OQ-04 | Bypass lifecycle and recovery gates are approved. Verify protection, freezing, resumed progress and voluntary/involuntary re-entry in fixtures. |
| OQ-05 | Category and mixed-mode service-head ordering are approved. C-02 settles cross-category age. Verify stable sequence and shared policy replay. |
| OQ-06 | Absence, held interruption and supervisor resolutions are approved. Specify exact state transitions, remedial representation and outage ordering. |
| OQ-07 | Role and retention defaults are approved. Define precise revocation and key/record cleanup dependencies. |
| OQ-08 | Same-origin UI, session and credential rules are approved. Verify approved exchange, cryptographic key/nonce lifecycle and conditional redelivery in implementation. |
| OQ-09 | Coordination protocol and isolation candidate are approved. Specify lock ordering inside groups, fingerprints and real MySQL proof. |
| OQ-10 | P0 stack is approved. S00 verified Java 21, Spring Boot 3.5.16, Connector/J 26.10.0 and the MySQL 8.4.13.1 package served by the configured 8.4.13 image tag. Flyway 11.7.2 reports a MySQL 8.4 compatibility warning. Confirm patched image provenance, host and runtime security, hosting, TLS and production operational configuration at release. |
| OQ-11 | Replay phases, policies, scenarios and metric requirements are approved. Validate generated same-time events, fixture schema and ED-11 utilization in the replay implementation. |

The owner confirmed December 31, 2026 and supplied the submission-form requirements. The owner authorized the accelerated calendar for S00. Confirm actual usable remaining time and the exact cutoff time/timezone. Re-estimate after S01. [Delivery baseline](planning/DELIVERY_BASELINE.md)
