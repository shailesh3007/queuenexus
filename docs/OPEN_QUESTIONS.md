# Open questions for Stage 2

Approved defaults are in [requirements](REQUIREMENTS.md). Each question below needs a decision or evaluation. Candidate tools and design choices remain provisional.

| ID | Decision needed | Why it matters |
| --- | --- | --- |
| OQ-01 | Define the establishment time zone, business-day cutoffs, exact inclusion at early/window/grace boundaries, and ordering if expiry and check-in occur together. Can unstarted preference persist beyond grace once check-in succeeds? | Determines admission, expiry, and boundary tests. |
| OQ-02 | Can an early checked-in customer be served as ordinary before window start, or do they become eligible at window start? If served as ordinary, what FIFO timestamp applies? | Arrival confirmation and reservation preference are distinct from dispatch eligibility. |
| OQ-03 | How are quotas calculated per service/window, including shared counter capacity, counter changes, and bookings spanning an overlapping demand period? What abuse controls are in scope, and can a cancelled slot be reused at any point? | Prevents overpromising and clarifies concurrent booking tests. |
| OQ-04 | In simultaneous or overlapping counter dispatch, how are opportunities ordered and bypasses attributed? Count one or several older candidates per assignment? How do category changes, temporary ineligibility, recovery, and requeue affect accumulated bypasses? | Required to enforce a single consistent cap. |
| OQ-05 | What timestamp defines FIFO and ticket age? What stable tie-breaker orders equal timestamps or multiple protected tickets, and how are counters selected when several are available? | Determinism and fairness must cover concurrent events. |
| OQ-06 | Which state transitions and corrections are allowed? Define call timeout start, simultaneous return and skip, requeue eligibility and order, displayed state during closure, and who resolves called or in-service tickets. | Prevents duplicate work and clarifies staff recovery. |
| OQ-07 | Who can verify priority, what reasons are acceptable, what does an administrator control, and which roles may see audit details? Evaluate session-based authentication, JWT, or another mechanism and Spring Security. | Establishes role authority, session handling, and audit privacy. |
| OQ-08 | Which frontend approach best fits the basic dashboard and customer view? What status fields, polling cadence, and reference lifetime are appropriate? | Controls delivery cost and data exposure. SSE remains P1. |
| OQ-09 | Define token uniqueness scope, idempotent request coverage and lifetime, expected test concurrency, and transactional recovery behavior. | Establishes meaningful concurrency and fault checks. |
| OQ-10 | Evaluate Spring Data JPA, Flyway, JUnit 5, Mockito, Testcontainers, OpenAPI, and k6 against actual needs. Evaluate SSE, measured Redis use, and Razorpay Test Mode only within P1. | Dependencies and detailed design await Stage 2 or enhancement review. |
| OQ-11 | Define replay sampling and cohort assignment for customers who change category, event tie ordering, percentile convention, and utilization and idle-capacity denominators. | Ensures policy comparisons remain reproducible and interpretable. |
