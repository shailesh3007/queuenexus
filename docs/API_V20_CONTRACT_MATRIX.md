# V20 API response and error reference

This is a **static source reconciliation** for the V20 controller set at `cdbd716a97d22f672a86fe9da6995c04a0eb58cb`. It joins the [91-route source inventory](API_V20_SOURCE_DETAILS.md) with record fields and controller-local error branches. `*` means an annotation directly requires a field; unmarked fields may still be required by service rules. These rows are not 91 independently executed HTTP tests. Service-dependent failures and container/security-filter responses are described below and are not claimed exhaustive.

| Method | Route | Body model | Path/query/header | Response model / fields | Success | Direct controller errors |
| --- | --- | --- | --- | --- | --- | --- |
| GET | /platform/api/v1/clients | — | — | List<PlatformClients.Client> [id, code, name, slug, zone, policy, lifecycle, entitlement] | 200 | — |
| GET | /platform/api/v1/clients/{id} | — | PathVariable:id | PlatformClients.Client [id, code, name, slug, zone, policy, lifecycle, entitlement] | 200 | — |
| GET | /platform/api/v1/audit | — | — | List<PlatformClients.Audit> [id, actorId, action, targetKind, targetId, reason, recordedAt] | 200 | — |
| POST | /platform/api/v1/clients | PlatformClients.Create [code, name, slug, zone, policy] | RequestHeader:key | PlatformClients.Client [id, code, name, slug, zone, policy, lifecycle, entitlement] | 201 | — |
| POST | /platform/api/v1/clients/{id}/entitlement | PlatformClients.Change [state] | PathVariable:id; RequestHeader:key | PlatformClients.Client [id, code, name, slug, zone, policy, lifecycle, entitlement] | 200 | — |
| POST | /platform/api/v1/clients/{id}/lifecycle | PlatformClients.Change [state] | PathVariable:id; RequestHeader:key | PlatformClients.Client [id, code, name, slug, zone, policy, lifecycle, entitlement] | 200 | — |
| GET | /platform/api/v1/clients/{id}/ceiling | — | PathVariable:id | PlatformClients.Ceiling [permissions] | 200 | — |
| POST | /platform/api/v1/clients/{id}/ceiling | PlatformClients.Ceiling [permissions] | PathVariable:id; RequestHeader:key | PlatformClients.Ceiling [permissions] | 200 | — |
| POST | /platform/api/v1/clients/{id}/admin | PlatformClients.InitialAdmin [username, password, permissions] | PathVariable:id; RequestHeader:key | PlatformClients.AdminCreated [staffId, username] | 201 | — |
| GET | /platform/api/v1/clients/{id}/featured | — | PathVariable:id | PlatformClients.Featured [clientId, state, industry, description, website, consentRecorded, displayOrder] | 200 | — |
| POST | /platform/api/v1/clients/{id}/featured | PlatformClients.FeaturedChange [publish, withdrawConsent, industry, description, website, consentReference, consentAt, displayOrder] | PathVariable:id; RequestHeader:key | PlatformClients.Featured [clientId, state, industry, description, website, consentRecorded, displayOrder] | 200 | — |
| POST | /platform/api/v1/account/password | PasswordChange [currentPassword, newPassword, confirmPassword] | — | PasswordManagement.Changed [outcome] | 200 | 403 ACCESS_DENIED |
| POST | /api/v1/staff/account/password | Change [currentPassword*, newPassword*, confirmPassword*] | — | PasswordManagement.Changed [outcome] | 200 | 403 ACCESS_DENIED |
| POST | /api/v1/staff/admin/accounts/{id}/password-reset | Reset [temporaryPassword*, confirmPassword*] | PathVariable:id; RequestHeader:key | PasswordManagement.Reset [staffId, mustChangePassword] | 200 | 403 ACCESS_DENIED |
| GET | /api/v1/catalog/customer-policy | — | — | CustomerCapturePolicy.Policy [version, fullName, mobile, dateOfBirth, gender, email, address, visitComments, anonymousAssistedBooking, privacyNoticeVersion, retentionDays] | 200 | — |
| GET | /api/v1/catalog/services | — | — | List<WindowInventory.CatalogService> [code, label] | 200 | — |
| GET | /api/v1/catalog/services/{service}/sessions | — | PathVariable:service; RequestParam:date | List<WindowInventory.Session> [id, date, opensAt, scheduledEndAt, mode, capacityReduced] | 200 (MVC default) | — |
| POST | /api/v1/customer/context | — | CookieValue:cookie | Map<String,String> [outcome] | 200 | — |
| GET | /api/v1/catalog/sessions/{id}/availability | — | PathVariable:id; RequestParam:serviceCode; RequestParam:date; CookieValue:cookie | List<WindowInventory.Option> [inventoryId, start, end, cutoff, deadline] | 200 | — |
| POST | /api/v1/bookings | Book [sessionId*, inventoryId*, serviceCode*, businessDate*, customerPolicyVersion, customer] | RequestHeader:key; CookieValue:cookie | DeliveryResponse [bookingId, bookingReference, status, deadline, credentialId, credentialDelivery, delivery, displayNumber] | receipt.httpStatus() | — |
| POST | /api/v1/staff/bookings | Assisted [booking*, recipientReference*, verifiedPresent, anonymousCustomer] | RequestParam:printable; RequestHeader:key | BookingApi.DeliveryResponse or text/html when printable=true [bookingId, bookingReference, status, deadline, credentialId, credentialDelivery, delivery, displayNumber] | receipt.httpStatus() | — |
| GET | /api/v1/bookings/{id} | — | PathVariable:id; CookieValue:cookie | LinkedBookingStatus [id, bookingReference, status, claimDeadline, nextAction, displayNumber, ticketId, service, date, start, end, early, manage, ticket, lateArrivalWindowOpen, mayReplace, capacityReduced, mode] | 200 | — |
| GET | /api/v1/customer/visits | — | CookieValue:cookie | WorkspaceQueries.CustomerVisits [allowance, visits] | 200 | — |
| GET | /api/v1/bookings/{id}/replacement-options | — | PathVariable:id; RequestParam:date; CookieValue:cookie | BookingService.ReplacementOptions [serviceCode, sessions] | 200 | — |
| POST | /api/v1/bookings/{id}/replace | Book [sessionId*, inventoryId*, serviceCode*, businessDate*, customerPolicyVersion, customer] | PathVariable:id; RequestHeader:key; CookieValue:cookie | DeliveryResponse [bookingId, bookingReference, status, deadline, credentialId, credentialDelivery, delivery, displayNumber] | receipt.httpStatus() | — |
| POST | /api/v1/bookings/{id}/decline | Optional Decline [] | PathVariable:id; RequestHeader:key; CookieValue:cookie | BookingService.Status [id, bookingReference, status, claimDeadline, nextAction, displayNumber] | 200 | — |
| POST | /api/v1/bookings/{id}/cancel | Optional Cancel [reason] | PathVariable:id; RequestHeader:key; CookieValue:cookie | BookingService.Status [id, bookingReference, status, claimDeadline, nextAction, displayNumber] | 200 | — |
| POST | /api/v1/staff/bookings/{id}/cancel | Cancel [reason] | PathVariable:id; RequestHeader:key | BookingService.Status [id, bookingReference, status, claimDeadline, nextAction, displayNumber] | 200 | 400 VALIDATION_FAILED |
| POST | /api/v1/customer/credentials/exchange | Exchange [secret*, scope*] | CookieValue:cookie | CustomerAuthority.Access [scope, bookingId, ticketId] | 200 | — |
| POST | /api/v1/customer/credentials/{id}/replace | Replace [expectedCredentialId*, scope*, reason*] | PathVariable:id; RequestHeader:key; CookieValue:cookie | DeliveryResponse [bookingId, bookingReference, status, deadline, credentialId, credentialDelivery, delivery, displayNumber] | receipt.httpStatus() | 400 VALIDATION_FAILED, 401 AUTHENTICATION_REQUIRED |
| POST | /api/v1/public/enquiries | Enquiry [fullName*, businessName*, email*, industry*, description*, consent*, contactNumber, location, dailyVisitors, bookingPreference, honeypot] | — | Map<String,String> [outcome] | 200 | 400 VALIDATION_FAILED, 503 ENQUIRY_DELIVERY_UNAVAILABLE |
| POST | /api/v1/staff/bookings/{id}/check-in | AdmissionRequest [sessionId*, businessDate*, serviceCode*, verifiedPresent, customerPolicyVersion, customer] | PathVariable:id; RequestHeader:key | TicketResponse [ticketId, displayNumber, status, delivery] | 201 | — |
| POST | /api/v1/staff/bookings/{id}/verify-early | AdmissionRequest [sessionId*, businessDate*, serviceCode*, verifiedPresent, customerPolicyVersion, customer] | PathVariable:id; RequestHeader:key | EarlyVerification [reservationId, verifiedAt] | 200 | — |
| POST | /api/v1/staff/bookings/{id}/convert-early | ConversionRequest [sessionId*, businessDate*, serviceCode*, verifiedPresent, consent] | PathVariable:id; RequestHeader:key | TicketResponse [ticketId, displayNumber, status, delivery] | 201 | — |
| POST | /api/v1/staff/bookings/{id}/admit-late | AdmissionRequest [sessionId*, businessDate*, serviceCode*, verifiedPresent, customerPolicyVersion, customer] | PathVariable:id; RequestHeader:key | TicketResponse [ticketId, displayNumber, status, delivery] | 201 | — |
| GET | /api/v1/staff/tickets/lookup | — | RequestParam:date; RequestParam:displayNumber | WorkspaceQueries.ReceptionTicket [id, displayNumber, status] | 200 | — |
| POST | /api/v1/staff/tickets/{id}/return | VerifiedPresence [verified] | PathVariable:id; RequestHeader:key | TicketStatus [ticketId, displayNumber, status] | 200 | — |
| POST | /api/v1/staff/tickets/{id}/absence | VerifiedPresence [verified] | PathVariable:id; RequestHeader:key | TicketStatus [ticketId, displayNumber, status] | 200 | — |
| POST | /api/v1/staff/tickets/{id}/withdraw | Withdrawal [consent] | PathVariable:id; RequestHeader:key | TicketStatus [ticketId, displayNumber, status] | 200 | — |
| POST | /api/v1/staff/corrections | RemedyRequest [action*, reservationId*, expectedTicketId*, verifiedPresent, reason*] | RequestHeader:key | TicketStatus [ticketId, displayNumber, status] | 200 | — |
| POST | /api/v1/staff/corrections/{id} | VerifiedCorrection [reason*, verified, assignmentId, destinationSessionId, destinationService] | PathVariable:id; RequestHeader:key | TicketStatus [ticketId, displayNumber, status] | 200 | — |
| GET | /api/v1/staff/sessions | — | RequestParam:date | List<SessionStatus> [sessionId, businessDate, opensAt, scheduledEndAt, phase, finalizedAt, entitlements, unresolvedTickets, activeAssignments, activeAlternatives, reconciliationHold] | 200 | — |
| POST | /api/v1/staff/sessions/{id}/finalize | Finalization [reason*] | PathVariable:id; RequestHeader:key | SessionStatus [sessionId, businessDate, opensAt, scheduledEndAt, phase, finalizedAt, entitlements, unresolvedTickets, activeAssignments, activeAlternatives, reconciliationHold] | 200 | — |
| GET | /api/v1/staff/sessions/{id}/unserved-candidates | — | PathVariable:id | List<TicketStatus> [ticketId, displayNumber, status] | 200 | — |
| POST | /api/v1/staff/sessions/{id}/resolve-unserved | Unserved [ticketId*, reason*] | PathVariable:id; RequestHeader:key | SessionStatus [sessionId, businessDate, opensAt, scheduledEndAt, phase, finalizedAt, entitlements, unresolvedTickets, activeAssignments, activeAlternatives, reconciliationHold] | 200 | — |
| POST | /api/v1/staff/walk-ins | AdmissionRequest [sessionId*, businessDate*, serviceCode*, verifiedPresent, customerPolicyVersion, customer] | RequestParam:printable; RequestHeader:key | QueueApi.TicketResponse or text/html when printable=true [ticketId, displayNumber, status, delivery] | 201 | — |
| GET | /api/v1/tickets/{id} | — | PathVariable:id; CookieValue:cookie | PrivateTicket [ticketId, displayNumber, status, service, date, counter, capacityReduced] | 200 | — |
| POST | /api/v1/staff/tickets/{id}/priority | PriorityRequest [action*, reason*] | PathVariable:id; RequestHeader:key | TicketStatus [ticketId, displayNumber, status] | 200 | — |
| POST | /api/v1/staff/counters/{id}/call-next | Optional EmptyCall [] | PathVariable:id; RequestHeader:key | CallResult [outcome, assignment] | 200 | — |
| POST | /api/v1/staff/counters/{id}/early-call | Optional EmptyCall [] | PathVariable:id; RequestHeader:key | CallResult [outcome, assignment] | 200 | — |
| POST | /api/v1/staff/counters/{id}/state | CounterChange [expectedState*, state*, reason*] | PathVariable:id; RequestHeader:key | CounterStatus [counterId, operational, occupancy] | 200 | — |
| POST | /api/v1/staff/assignments/{id}/interrupt | Disruption [reason*] | PathVariable:id; RequestHeader:key | AssignmentStatus [assignmentId, counterId, ticketId, displayNumber, status, startBefore] | 200 | — |
| POST | /api/v1/staff/assignments/{id}/release | Disruption [reason*] | PathVariable:id; RequestHeader:key | AssignmentStatus [assignmentId, counterId, ticketId, displayNumber, status, startBefore] | 200 | — |
| POST | /api/v1/staff/assignments/{id}/resolve | InterruptionResolution [resolution*, reason*, verified, actualCompletion] | PathVariable:id; RequestHeader:key | AssignmentStatus [assignmentId, counterId, ticketId, displayNumber, status, startBefore] | 200 | — |
| POST | /api/v1/staff/dispatch/coordinated | CoordinateRequest [counterIds*] | RequestHeader:key | List<CoordinatedCall> [counterId, outcome, assignment] | 200 | — |
| POST | /api/v1/staff/assignments/{id}/start | Transition [expectedState*] | PathVariable:id; RequestHeader:key | AssignmentStatus [assignmentId, counterId, ticketId, displayNumber, status, startBefore] | 200 | — |
| POST | /api/v1/staff/assignments/{id}/complete | Transition [expectedState*] | PathVariable:id; RequestHeader:key | AssignmentStatus [assignmentId, counterId, ticketId, displayNumber, status, startBefore] | 200 | — |
| GET | /api/v1/staff/admin/customer-policy | — | — | CustomerCapturePolicy.Policy [version, fullName, mobile, dateOfBirth, gender, email, address, visitComments, anonymousAssistedBooking, privacyNoticeVersion, retentionDays] | 200 | — |
| POST | /api/v1/staff/admin/customer-policy | CustomerCapturePolicy.Change [expectedVersion, fullName, mobile, dateOfBirth, gender, email, address, visitComments, anonymousAssistedBooking, privacyNoticeVersion, retentionDays] | RequestHeader:key | CustomerCapturePolicy.Policy [version, fullName, mobile, dateOfBirth, gender, email, address, visitComments, anonymousAssistedBooking, privacyNoticeVersion, retentionDays] | 200 | — |
| POST | /api/v1/staff/credentials/recovery | CredentialRecovery [targetKind*, visitId*, proofCredentialId*, privateCredential*, replacementScope*, reason*, customerRequested*, confirmed*] | RequestHeader:key | AssistedCredentialReceipt [visitId, targetKind, credentialId, scope, delivery, httpStatus] | 200 | 401 AUTHENTICATION_REQUIRED |
| GET | /api/v1/staff/admin/retention | — | — | RetentionMaintenance.Counts [deliveries, outcomes, standaloneTickets, retiredVisitAudit, terminalReservationsForReview, auditForReview, protectedByHold, limit, customerProfilesForErasure, commentsOnlyVisitsForErasure] | 200 | — |
| POST | /api/v1/staff/admin/provision | Provision [username*, password*, role*] | RequestHeader:key | StaffAdministration.Provisioned [staffId, role] | 201 | — |
| GET | /api/v1/staff/admin/config | — | — | StaffAdministration.ConfigState [version, policy] | 200 | — |
| GET | /api/v1/staff/admin/profile | — | — | StaffAdministration.Profile [name, slug, zone, primaryColor, accentColor, version] | 200 | — |
| POST | /api/v1/staff/admin/profile | ProfileChange [name, primaryColor, accentColor, updateBranding, expectedVersion*] | RequestHeader:key | StaffAdministration.Profile [name, slug, zone, primaryColor, accentColor, version] | 200 | — |
| POST | /api/v1/staff/admin/permissions | PermissionChange [staffId*, permission*, grant] | RequestHeader:key | StaffAdministration.PermissionResult [staffId, permission, granted] | 200 | — |
| GET | /api/v1/staff/admin/services | — | — | List<StaffAdministration.ServiceView> [id, code, label, durationMinutes, enabled] | 200 | — |
| POST | /api/v1/staff/admin/services | ServiceChange [id, code, label, durationMinutes, enabled, expectedVersion*] | RequestHeader:key | StaffAdministration.ServiceResult [service, version] | 200 | — |
| GET | /api/v1/staff/admin/counters | — | — | List<StaffAdministration.CounterView> [id, code, label, compatibleServices] | 200 | — |
| POST | /api/v1/staff/admin/counters | CounterChange [action*, counterId, code, label, serviceId, expectedVersion*] | RequestHeader:key | StaffAdministration.CounterResult [counterId, version] | 200 | — |
| GET | /api/v1/staff/admin/staff | — | — | List<StaffAdministration.StaffView> [id, username, enabled, roles] | 200 | — |
| GET | /api/v1/staff/admin/capabilities | — | — | List<String> | 200 | — |
| GET | /api/v1/staff/admin/reports | — | RequestParam:from; RequestParam:through | StaffAdministration.AdminReport [from, through, sessions, reservations, tickets] | 200 | — |
| GET | /api/v1/staff/admin/inventory | — | RequestParam:from; RequestParam:through | List<StaffAdministration.InventoryView> [sessionId, inventoryId, service, mode, arrivalWindowMinutes, startsAt, endsAt, bookingCutoff, claimDeadline, unitCapacity, usedUnits, suspended] | 200 | — |
| POST | /api/v1/staff/admin/sessions | SessionChange [businessDate*, opensAt*, scheduledEndAt*, graceSupportUntil*, ordinaryCutoffAt, lateRecoveryCutoffAt, reservationPercent, walkInPercent, bufferPercent, counterIds, staffedIntervals, services*, expectedVersion*] | RequestHeader:key | StaffAdministration.SessionResult [sessionId, version, inventoryRows] | 201 | — |
| POST | /api/v1/staff/admin/inventory | InventoryChange [inventoryId*, unitCapacity, suspended, expectedVersion*] | RequestHeader:key | StaffAdministration.InventoryResult [inventoryId, unitCapacity, usedUnits, suspended, version] | 200 | — |
| POST | /api/v1/staff/admin/config | Configuration [policy, counterId, counterLabel, expectedVersion*] | RequestHeader:key | StaffAdministration.ConfigState [version, policy] | 200 | — |
| POST | /api/v1/staff/admin/retention | Verification [verified*] | RequestHeader:key | RetentionMaintenance.Counts [deliveries, outcomes, standaloneTickets, retiredVisitAudit, terminalReservationsForReview, auditForReview, protectedByHold, limit, customerProfilesForErasure, commentsOnlyVisitsForErasure] | 200 | 409 INVALID_STATE_TRANSITION |
| GET | /api/v1/staff/incidents/current | — | — | OfflineReconciliation.Hold [incidentId, reason, openedAt, awaitingDeclaration, activeAssignments, unverifiedAssignments, unresolvedReferences] | 200 | — |
| POST | /api/v1/staff/incidents | Declaration [reason*] | RequestHeader:key | OfflineReconciliation.Hold [incidentId, reason, openedAt, awaitingDeclaration, activeAssignments, unverifiedAssignments, unresolvedReferences] | 201 | — |
| POST | /api/v1/staff/incidents/{id}/observe | Observation [reference*, ticketId, counterId, observedAt*, outcome*, reason*, resolvesReference] | PathVariable:id; RequestHeader:key | OfflineReconciliation.Recorded [observationId, outcome, observedAt, recordedAt] | 200 | — |
| POST | /api/v1/staff/incidents/{id}/resolve | Verification [verified*] | PathVariable:id; RequestHeader:key | OfflineReconciliation.Released [incidentId, resolvedAt] | 200 | — |
| POST | /api/v1/staff/admin/accounts/{id}/access | StaffChange [action*, reason*, role, counterId] | PathVariable:id; RequestHeader:key | StaffAdministration.Result [staffId, action, enabled] | 200 | — |
| GET | /api/v1/staff/admin/audit | — | — | List<StaffAdministration.AuditEntry> [id, recordedAt, action, reason, actorRole, targetKind, targetId, correlationId, operationId] | 200 | — |
| GET | /api/v1/staff/operations/audit | — | — | List<StaffAdministration.AuditEntry> [id, recordedAt, action, reason, actorRole, targetKind, targetId, correlationId, operationId] | 200 | — |
| GET | /api/v1/catalog/calendar | — | — | WindowInventory.Calendar [firstDate, lastDate, zone] | 200 | — |
| GET | /api/v1/staff/bookings/availability | — | RequestParam:sessionId; RequestParam:serviceCode; RequestParam:date | List<WindowInventory.Option> [inventoryId, start, end, cutoff, deadline] | 200 | — |
| GET | /api/v1/staff/bookings/lookup | — | RequestParam:reference | WorkspaceQueries.ReceptionBooking [id, sessionId, serviceCode, service, businessDate, status, early, deadline, veryEarly, earlyVerified, mayConvert, mayAdmitLate] | 200 | 400 VALIDATION_FAILED |
| GET | /api/v1/staff/dashboard | — | RequestParam:counter | WorkspaceQueries.Dashboard [policy, counters, assignment, lastOutcome, lastDispatchReason, mayCall, mayServe, mayManageCounter, mayResolve, lastServed] | 200 | — |
| PUT | /api/v1/staff/admin/sessions/{sessionId} | SessionChange [businessDate*, opensAt*, scheduledEndAt*, graceSupportUntil*, ordinaryCutoffAt, lateRecoveryCutoffAt, reservationPercent, walkInPercent, bufferPercent, counterIds, staffedIntervals, services*, expectedVersion*] | PathVariable:sessionId; RequestHeader:key | StaffAdministration.SessionResult [sessionId, version, inventoryRows] | 200 | — |
| POST | /api/v1/staff/admin/sessions/{sessionId} | SessionChange [businessDate*, opensAt*, scheduledEndAt*, graceSupportUntil*, ordinaryCutoffAt, lateRecoveryCutoffAt, reservationPercent, walkInPercent, bufferPercent, counterIds, staffedIntervals, services*, expectedVersion*] | PathVariable:sessionId; RequestHeader:key | StaffAdministration.SessionResult [sessionId, version, inventoryRows] | 200 | — |

## Shared response and error contract

Successful DTO fields are listed above where a unique Java record declaration was found. `Map<String,String>` customer context returns `outcome=CONTEXT_READY`; public enquiry returns `outcome=SUBMITTED`. The two printable staff commands return a private HTML receipt instead of JSON when `printable=true`. Dynamic `ResponseEntity<?>` platform commands return the service record shown; all are private and no-store. `GET` endpoints and mutation handlers may invoke deeper service validation, so a missing direct error in the table does **not** promise success.

For its explicitly listed controller types, `BookingErrors` converts request-binding and body errors to `400 VALIDATION_FAILED`, `BusinessProblem` to its declared status/code, transient database failures to `503 SERVICE_UNAVAILABLE`, and otherwise unexpected runtime errors to `500 INTERNAL_ERROR`. `ApiProblems` emits RFC 9457 JSON with `type`, `title`, `status`, safe `detail`, stable `code` and `correlationId`; it sets no-store and a known `Retry-After` for 429/503. Platform and tenant authentication filters can reject before a controller executes; unknown or foreign tenant/resource lookups are denied. Session-backed mutations require CSRF. `AccountPasswordApi` is included in the advice allowlist following SA-D122. Focused RED-GREEN regression verified the staff password API error contract for the tested validation and authorization failures. Durable business mutations with `Idempotency-Key` require a random UUID, current authorization before replay, and retain conflict semantics. See [API contract](design/API_CONTRACT.md), [tenant authorization](planning/SAAS_AUTHORIZATION_AND_CONFIGURATION.md) and the actual service method for operation-specific state rules.

## Literal business code catalog

The following status/code pairs occur literally in production source. They are a source inventory, **not** a claim that every code applies to every route or that dynamic paths are exhausted.

| Status | Code | Source files |
| --- | --- | --- |
| 400 | `VALIDATION_FAILED` | BookingApi.java, BookingService.java, CustomerCapturePolicy.java, PasswordManagement.java, PasswordPolicy.java, PlatformClients.java, PublicEnquiryApi.java, QueueService.java, StaffAdministration.java, WindowInventory.java, WorkspaceApi.java |
| 401 | `AUTHENTICATION_REQUIRED` | BookingApi.java, CustomerAuthority.java, StaffOperationsApi.java |
| 403 | `ACCESS_DENIED` | BusinessProblem.java |
| 404 | `RESOURCE_NOT_FOUND` | BusinessProblem.java |
| 409 | `ACTIVE_BOOKING_LIMIT_REACHED` | BookingService.java |
| 409 | `BOOKING_QUOTA_EXHAUSTED` | QuotaLedger.java, WindowInventory.java |
| 409 | `BOOKING_WINDOW_CLOSED` | WindowInventory.java |
| 409 | `COUNTER_NOT_IDLE` | QueueService.java |
| 409 | `COUNTER_UNAVAILABLE` | QueueService.java |
| 409 | `CREDENTIAL_VERSION_CONFLICT` | BookingService.java, CustomerAuthority.java |
| 409 | `CUSTOMER_POLICY_CHANGED` | CustomerCapturePolicy.java |
| 409 | `DUPLICATE_SERVICE_DATE` | BookingService.java |
| 409 | `IDEMPOTENCY_KEY_CONFLICT` | BookingService.java, CommandRecords.java, PlatformClients.java, QueueService.java, StaffAdministration.java |
| 409 | `IDEMPOTENCY_KEY_EXPIRED` | PlatformClients.java |
| 409 | `INVALID_STATE_TRANSITION` | BookingService.java, OfflineReconciliation.java, PlatformClients.java, QueueService.java, QueueStore.java, StaffAdministration.java, StaffOperationsApi.java, VisitChains.java |
| 409 | `RECONCILIATION_REQUIRED` | ReconciliationGate.java |
| 409 | `RESERVATION_ALREADY_CLAIMED` | QueueService.java |
| 409 | `RESERVATION_EXPIRED` | BookingService.java, QueueService.java |
| 429 | `RATE_LIMIT_EXCEEDED` | BookingThrottle.java, PasswordManagement.java, PublicEnquiryThrottle.java |
| 503 | `ENQUIRY_DELIVERY_UNAVAILABLE` | PublicEnquiryApi.java, PublicEnquiryThrottle.java |
| 503 | `SERVICE_UNAVAILABLE` | BusinessProblem.java |

See the [focused service-error review](API_V20_SERVICE_ERRORS.md) for confirmed conditions, response variants and remaining uncertainties.

**Boundary:** response fields of non-record or conditional branches, per-route service-level validation/status reachability, and runtime behavior beyond the cited tests require focused contract review before claiming a machine-readable complete API contract. Do not infer undocumented behavior from this static inventory.
