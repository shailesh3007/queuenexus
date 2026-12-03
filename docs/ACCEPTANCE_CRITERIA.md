# Acceptance criteria

These are proposed competition-readiness targets. Results are pending. See [requirements](REQUIREMENTS.md) and [open questions](OPEN_QUESTIONS.md).

| ID | Target | Verification scenario |
| --- | --- | --- |
| AC-01 | Zero unchecked-in reservation dispatches | Hold a live unarrived reservation while an eligible walk-in waits. Dispatch the walk-in when a compatible counter is available. |
| AC-02 | Zero assignments to incompatible or paused counters | Exercise both synthetic services and pause each counter during dispatch attempts. |
| AC-03 | Zero duplicate tokens in concurrency tests | Register multiple arrivals simultaneously and retry an applicable request after its response is lost. |
| AC-04 | Zero conflicting active counter or ticket assignments | Request dispatch concurrently from multiple counters and from the same counter. Verify neither counter nor ticket receives conflicting active assignments. |
| AC-05 | Zero successful unauthorized priority changes | Attempt changes as a customer and as staff without the required permission. |
| AC-06 | Maximum two eligible bypasses under the approved fairness rule | Mix verified and reservation preference while an older ordinary ticket stays eligible. Verify shared counting and precedence at the next compatible dispatch after the limit. Cover overlapping counters after semantics are resolved. |
| AC-07 | Every dispatch has a recorded, policy-consistent explanation | Check explanations for compatibility, category, FIFO, and precedence when each affects the choice. |
| AC-08 | Identical replay inputs produce deterministic scheduling results | Repeat the same snapshot, event order, workload, and policy settings. Compare assignment order and reasons. |
| AC-09 | Committed state survives application restart | Restart after committed check-in and dispatch. Check for consistent ticket and counter state and safe continuation. |
| AC-10 | Registration can be completed without a smartphone | Register a customer at reception, provide a token, and call it through the staff workflow. |
| AC-11 | Provisional staff-assisted token issuance target of 30 seconds after sign-in | With the operator already signed in, time from initiating registration to token issuance. Record conditions and observed times. |
| AC-12 | Every successful sensitive override records actor, action, and reason | Verify priority, correct check-in, and recover tickets using authorized accounts. Verify audit records and reject unauthorized corrections. |
| AC-13 | Lifecycle and exception behavior follows applicable rules | Skip an unanswered call after two minutes. Exercise authorized requeue, counter closure recovery, explicit in-service resolution, and service unavailability when all compatible counters are down. |
| AC-14 | Reservation admission, check-in, expiry, and cancellation follow policy | Exercise per-service/window quota, concurrent last-slot bookings, early verification and delayed preference, on-time and grace acceptance, late walk-in registration, automatic expiry, and quota release on cancellation. Final boundary assertions depend on Stage 2 decisions. |

Critical failures include a lost success response followed by a retry, a restart during a queue operation, concurrent calls for the same eligible customer, a counter closing after call or service start, and unauthorized corrections or attempts to view another ticket. Verify observable state, audit trail where applicable, and the permitted next action.

## Scheduling comparison

Compare QueueNexus with first-come, first-served among checked-in customers eligible for the available counter. Keep workload, eligibility inputs, service durations, counter capabilities and disruptions, event ordering, and measurement horizon identical. Define the FIFO key and measurement conventions before running comparisons. Record policy settings and workload inputs so the run can be repeated.

Include mixed reservations and walk-ins, verified priority bursts, reservation no-shows, counter closures, different service durations, and overlapping capabilities. Report:

- Mean, median, and 90th-percentile waiting time from check-in to service start, overall and by customer category.
- Longest outstanding wait and number of remaining unserved tickets at the horizon. Report unserved tickets separately so served-only wait statistics remain interpretable.
- Counter utilization, idle compatible capacity, throughput, and fairness policy violations. Use common definitions across policies, including how closures affect utilization and when idle capacity is counted.

A separate comparison against a policy that holds capacity for absent reservations may quantify the effect of those holds. Report negative outcomes and trade-offs by cohort and scenario. FIFO can outperform QueueNexus on individual measures.
