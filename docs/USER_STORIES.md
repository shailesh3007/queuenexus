# User stories

See [requirements](REQUIREMENTS.md) for business rules and [open decisions](OPEN_QUESTIONS.md) for edge cases awaiting Stage 2.

| ID | Story | Given / When / Then | Traceability |
| --- | --- | --- | --- |
| US-01 | As a customer, I want to reserve a same-day arrival window and see my status. | **Given** a window with unused booking capacity, **when** I book it, **then** I receive a reference for my own status and see the conditional reservation terms. | FR-003, FR-009, BR-001 |
| US-02 | As a customer, I want to be served without a smartphone. | **Given** I arrive without a device, **when** reception registers me, **then** I receive a usable token and can be called by staff. | FR-004, NFR-006 |
| US-03 | As a receptionist, I want to record arrival and distinguish reservations from walk-ins. | **Given** a valid reservation arriving during the 10-minute early allowance, **when** I verify arrival, **then** the system records arrival and withholds reservation preference until the window starts. Early service eligibility remains open. | FR-004, BR-001 |
| US-04 | As a counter employee, I want to call a customer I can serve and see why they were selected. | **Given** an operational Counter 2 and a mix of checked-in tickets, **when** I request the next customer, **then** any assignment is for General Registration and includes a policy-consistent explanation. | FR-006, FR-010 |
| US-05 | As a counter employee, I want to handle an unanswered call. | **Given** a called ticket remains unanswered for two minutes, **when** its grace expires, **then** it is skipped and authorized staff can requeue it at the end of the applicable category if eligible. | FR-007, BR-005 |
| US-06 | As a supervisor, I want to correct an incorrect check-in or resolve an in-service ticket after a closure. | **Given** I have the required authority, **when** I resolve the exception, **then** the ticket has an explicit outcome and the audit records actor, action, and reason. | FR-008, FR-011 |
| US-07 | As a supervisor or authorized priority verifier, I want to approve an exceptional priority request. | **Given** a customer requests elevated priority, **when** I verify it, **then** the change is audited and future calls still obey compatibility and the fairness cap. A customer cannot grant their own priority. | FR-006, FR-011, BR-003, BR-004 |
| US-08 | As an establishment administrator, I want to define services and compatible counters. | **Given** the approved synthetic configuration, **when** Counter 1 is unavailable, **then** sample collection shows unavailable while registration can continue at Counter 2. The configuration workflow and administrator role mapping remain open. | FR-001, FR-008 |
