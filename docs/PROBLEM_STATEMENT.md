# Problem statement

Establishments that combine appointments and walk-ins must decide who can be served next when arrivals, priority, and counter availability change. An unchecked-in booking can leave a compatible counter idle if the booking holds capacity. A strict priority policy can repeatedly displace an older ticket. A single global queue can obscure service compatibility, and poorly managed closure or retry handling can leave staff unsure whether a ticket was assigned.

| Problem | Affected stakeholders | Evidence or discovery status |
| --- | --- | --- |
| Uncertain waits, abandonment, limited visibility | Customers, establishment owners | The brief summarizes survey and observational evidence. The size of the problem at a target site is unknown. |
| Registration friction and phone dependence | Customers, receptionists | The brief discusses digital registration bottlenecks and interest in virtual queues. Assisted workflow demand and staffing cost remain unmeasured. |
| Absent bookings and ghost reservations | Customers, receptionists | Proposed operating scenarios. Site frequency and booking-quota abuse remain unmeasured. |
| Urgency, repeated overtaking, incompatible counters, closures | Customers, service staff, supervisors | Design cases for the demonstration. Emergency escalation remains a facility responsibility. |
| Duplicate allocation, infrastructure failure, unauthorized changes, tenant isolation | Staff, administrators, customers | Engineering and operational risks to test or address within the release boundary. |
| Booking fees and cash-on-arrival handling | Customers, establishment operators | Proposed requirements with unvalidated demand. Payment work is deferred beyond P0. |

The brief combines vendor surveys with field studies from different settings. Use its findings to motivate status visibility and low-friction check-in, and use synthetic replay to evaluate the proposed scheduling rules. [Secondary research brief](SECONDARY_RESEARCH_BRIEF.pdf), [research limitations](research/RESEARCH_LIMITATIONS.md).

QueueNexus is being developed to demonstrate how one configurable policy handles these trade-offs and how staff can explain the outcome. [Product vision](PRODUCT_VISION.md), [acceptance criteria](ACCEPTANCE_CRITERIA.md).
