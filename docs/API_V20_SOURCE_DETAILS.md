# V20 controller-declared API details

This is a **source-derived** supplement to the [route inventory](API_V20_REFERENCE.md). It records declared body DTOs, path/query/header fields, controller return types and literal success statuses from the committed source at `cdbd716a97d22f672a86fe9da6995c04a0eb58cb`. Runtime-specific branches, validation rules inside services, authorization grants and all possible error codes still require controller/service/handler review. A `?` is an explicit documentation gap, not an inferred success. This is not an OpenAPI schema or runtime contract test.

| Method | Route | Body DTO | Path/query/header declarations | Declared return type | Literal success status | Source |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/platform/api/v1/clients` | — | — | `ResponseEntity<?>` | `200` | `PlatformApi.java:23` |
| `GET` | `/platform/api/v1/clients/{id}` | — | `PathVariable:id` | `ResponseEntity<?>` | `200` | `PlatformApi.java:24` |
| `GET` | `/platform/api/v1/audit` | — | — | `ResponseEntity<?>` | `200` | `PlatformApi.java:25` |
| `POST` | `/platform/api/v1/clients` | `PlatformClients.Create` | `RequestHeader:key` | `ResponseEntity<?>` | `201` | `PlatformApi.java:26` |
| `POST` | `/platform/api/v1/clients/{id}/entitlement` | `PlatformClients.Change` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<?>` | `200` | `PlatformApi.java:27` |
| `POST` | `/platform/api/v1/clients/{id}/lifecycle` | `PlatformClients.Change` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<?>` | `200` | `PlatformApi.java:28` |
| `GET` | `/platform/api/v1/clients/{id}/ceiling` | — | `PathVariable:id` | `ResponseEntity<?>` | `200` | `PlatformApi.java:29` |
| `POST` | `/platform/api/v1/clients/{id}/ceiling` | `PlatformClients.Ceiling` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<?>` | `200` | `PlatformApi.java:30` |
| `POST` | `/platform/api/v1/clients/{id}/admin` | `PlatformClients.InitialAdmin` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<?>` | `201` | `PlatformApi.java:31` |
| `GET` | `/platform/api/v1/clients/{id}/featured` | — | `PathVariable:id` | `ResponseEntity<?>` | `200` | `PlatformApi.java:32` |
| `POST` | `/platform/api/v1/clients/{id}/featured` | `PlatformClients.FeaturedChange` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<?>` | `200` | `PlatformApi.java:33` |
| `POST` | `/platform/api/v1/account/password` | `PasswordChange` | — | `ResponseEntity<?>` | `200` | `PlatformApi.java:34` |
| `POST` | `/api/v1/staff/account/password` | `Change` | — | `ResponseEntity<?>` | `200` | `AccountPasswordApi.java:34` |
| `POST` | `/api/v1/staff/admin/accounts/{id}/password-reset` | `Reset` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<?>` | `200` | `AccountPasswordApi.java:46` |
| `GET` | `/api/v1/catalog/customer-policy` | — | — | `ResponseEntity<CustomerCapturePolicy.Policy>` | `200` | `BookingApi.java:115` |
| `GET` | `/api/v1/catalog/services` | — | — | `ResponseEntity<List<WindowInventory.CatalogService>>` | `200` | `BookingApi.java:121` |
| `GET` | `/api/v1/catalog/services/{service}/sessions` | — | `PathVariable:service; RequestParam:date` | `List<WindowInventory.Session>` | `200 (MVC default)` | `BookingApi.java:128` |
| `POST` | `/api/v1/customer/context` | — | `CookieValue:cookie` | `ResponseEntity<Map<String, String>>` | `200` | `BookingApi.java:134` |
| `GET` | `/api/v1/catalog/sessions/{id}/availability` | — | `PathVariable:id; RequestParam:serviceCode; RequestParam:date; CookieValue:cookie` | `ResponseEntity<List<WindowInventory.Option>>` | `200` | `BookingApi.java:151` |
| `POST` | `/api/v1/bookings` | `Book` | `RequestHeader:key; CookieValue:cookie` | `ResponseEntity<DeliveryResponse>` | `receipt.httpStatus()` | `BookingApi.java:161` |
| `POST` | `/api/v1/staff/bookings` | `Assisted` | `RequestParam:printable; RequestHeader:key` | `ResponseEntity<?>` | `receipt.httpStatus()` | `BookingApi.java:172` |
| `GET` | `/api/v1/bookings/{id}` | — | `PathVariable:id; CookieValue:cookie` | `ResponseEntity<LinkedBookingStatus>` | `200` | `BookingApi.java:192` |
| `GET` | `/api/v1/customer/visits` | — | `CookieValue:cookie` | `ResponseEntity<WorkspaceQueries.CustomerVisits>` | `200` | `BookingApi.java:203` |
| `GET` | `/api/v1/bookings/{id}/replacement-options` | — | `PathVariable:id; RequestParam:date; CookieValue:cookie` | `ResponseEntity<BookingService.ReplacementOptions>` | `200` | `BookingApi.java:211` |
| `POST` | `/api/v1/bookings/{id}/replace` | `Book` | `PathVariable:id; RequestHeader:key; CookieValue:cookie` | `ResponseEntity<DeliveryResponse>` | `receipt.httpStatus()` | `BookingApi.java:219` |
| `POST` | `/api/v1/bookings/{id}/decline` | Optional `Decline` | `PathVariable:id; RequestHeader:key; CookieValue:cookie` | `ResponseEntity<BookingService.Status>` | `200` | `BookingApi.java:232` |
| `POST` | `/api/v1/bookings/{id}/cancel` | Optional `Cancel` | `PathVariable:id; RequestHeader:key; CookieValue:cookie` | `ResponseEntity<BookingService.Status>` | `200` | `BookingApi.java:242` |
| `POST` | `/api/v1/staff/bookings/{id}/cancel` | `Cancel` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<BookingService.Status>` | `200` | `BookingApi.java:252` |
| `POST` | `/api/v1/customer/credentials/exchange` | `Exchange` | `CookieValue:cookie` | `ResponseEntity<CustomerAuthority.Access>` | `200` | `BookingApi.java:265` |
| `POST` | `/api/v1/customer/credentials/{id}/replace` | `Replace` | `PathVariable:id; RequestHeader:key; CookieValue:cookie` | `ResponseEntity<DeliveryResponse>` | `receipt.httpStatus()` | `BookingApi.java:275` |
| `POST` | `/api/v1/public/enquiries` | `Enquiry` | — | `ResponseEntity<Map<String, String>>` | `200` | `PublicEnquiryApi.java:64` |
| `POST` | `/api/v1/staff/bookings/{id}/check-in` | `AdmissionRequest` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<TicketResponse>` | `201` | `QueueApi.java:121` |
| `POST` | `/api/v1/staff/bookings/{id}/verify-early` | `AdmissionRequest` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<EarlyVerification>` | `200` | `QueueApi.java:128` |
| `POST` | `/api/v1/staff/bookings/{id}/convert-early` | `ConversionRequest` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<TicketResponse>` | `201` | `QueueApi.java:135` |
| `POST` | `/api/v1/staff/bookings/{id}/admit-late` | `AdmissionRequest` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<TicketResponse>` | `201` | `QueueApi.java:143` |
| `GET` | `/api/v1/staff/tickets/lookup` | — | `RequestParam:date; RequestParam:displayNumber` | `ResponseEntity<WorkspaceQueries.ReceptionTicket>` | `200` | `QueueApi.java:150` |
| `POST` | `/api/v1/staff/tickets/{id}/return` | `VerifiedPresence` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<TicketStatus>` | `200` | `QueueApi.java:157` |
| `POST` | `/api/v1/staff/tickets/{id}/absence` | `VerifiedPresence` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<TicketStatus>` | `200` | `QueueApi.java:164` |
| `POST` | `/api/v1/staff/tickets/{id}/withdraw` | `Withdrawal` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<TicketStatus>` | `200` | `QueueApi.java:171` |
| `POST` | `/api/v1/staff/corrections` | `RemedyRequest` | `RequestHeader:key` | `ResponseEntity<TicketStatus>` | `200` | `QueueApi.java:178` |
| `POST` | `/api/v1/staff/corrections/{id}` | `VerifiedCorrection` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<TicketStatus>` | `200` | `QueueApi.java:186` |
| `GET` | `/api/v1/staff/sessions` | — | `RequestParam:date` | `ResponseEntity<List<SessionStatus>>` | `200` | `QueueApi.java:195` |
| `POST` | `/api/v1/staff/sessions/{id}/finalize` | `Finalization` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<SessionStatus>` | `200` | `QueueApi.java:201` |
| `GET` | `/api/v1/staff/sessions/{id}/unserved-candidates` | — | `PathVariable:id` | `ResponseEntity<List<TicketStatus>>` | `200` | `QueueApi.java:208` |
| `POST` | `/api/v1/staff/sessions/{id}/resolve-unserved` | `Unserved` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<SessionStatus>` | `200` | `QueueApi.java:214` |
| `POST` | `/api/v1/staff/walk-ins` | `AdmissionRequest` | `RequestParam:printable; RequestHeader:key` | `ResponseEntity<?>` | `201` | `QueueApi.java:222` |
| `GET` | `/api/v1/tickets/{id}` | — | `PathVariable:id; CookieValue:cookie` | `ResponseEntity<PrivateTicket>` | `200` | `QueueApi.java:234` |
| `POST` | `/api/v1/staff/tickets/{id}/priority` | `PriorityRequest` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<TicketStatus>` | `200` | `QueueApi.java:243` |
| `POST` | `/api/v1/staff/counters/{id}/call-next` | Optional `EmptyCall` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<CallResult>` | `200` | `QueueApi.java:251` |
| `POST` | `/api/v1/staff/counters/{id}/early-call` | Optional `EmptyCall` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<CallResult>` | `200` | `QueueApi.java:258` |
| `POST` | `/api/v1/staff/counters/{id}/state` | `CounterChange` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<CounterStatus>` | `200` | `QueueApi.java:265` |
| `POST` | `/api/v1/staff/assignments/{id}/interrupt` | `Disruption` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<AssignmentStatus>` | `200` | `QueueApi.java:273` |
| `POST` | `/api/v1/staff/assignments/{id}/release` | `Disruption` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<AssignmentStatus>` | `200` | `QueueApi.java:280` |
| `POST` | `/api/v1/staff/assignments/{id}/resolve` | `InterruptionResolution` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<AssignmentStatus>` | `200` | `QueueApi.java:287` |
| `POST` | `/api/v1/staff/dispatch/coordinated` | `CoordinateRequest` | `RequestHeader:key` | `ResponseEntity<List<CoordinatedCall>>` | `200` | `QueueApi.java:295` |
| `POST` | `/api/v1/staff/assignments/{id}/start` | `Transition` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<AssignmentStatus>` | `200` | `QueueApi.java:302` |
| `POST` | `/api/v1/staff/assignments/{id}/complete` | `Transition` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<AssignmentStatus>` | `200` | `QueueApi.java:309` |
| `GET` | `/api/v1/staff/admin/customer-policy` | — | — | `ResponseEntity<CustomerCapturePolicy.Policy>` | `200` | `StaffOperationsApi.java:112` |
| `POST` | `/api/v1/staff/admin/customer-policy` | `CustomerCapturePolicy.Change` | `RequestHeader:key` | `ResponseEntity<CustomerCapturePolicy.Policy>` | `200` | `StaffOperationsApi.java:118` |
| `POST` | `/api/v1/staff/credentials/recovery` | `CredentialRecovery` | `RequestHeader:key` | `ResponseEntity<AssistedCredentialReceipt>` | `200` | `StaffOperationsApi.java:125` |
| `GET` | `/api/v1/staff/admin/retention` | — | — | `ResponseEntity<RetentionMaintenance.Counts>` | `200` | `StaffOperationsApi.java:139` |
| `POST` | `/api/v1/staff/admin/provision` | `Provision` | `RequestHeader:key` | `ResponseEntity<StaffAdministration.Provisioned>` | `201` | `StaffOperationsApi.java:145` |
| `GET` | `/api/v1/staff/admin/config` | — | — | `ResponseEntity<StaffAdministration.ConfigState>` | `200` | `StaffOperationsApi.java:153` |
| `GET` | `/api/v1/staff/admin/profile` | — | — | `ResponseEntity<StaffAdministration.Profile>` | `200` | `StaffOperationsApi.java:159` |
| `POST` | `/api/v1/staff/admin/profile` | `ProfileChange` | `RequestHeader:key` | `ResponseEntity<StaffAdministration.Profile>` | `200` | `StaffOperationsApi.java:165` |
| `POST` | `/api/v1/staff/admin/permissions` | `PermissionChange` | `RequestHeader:key` | `ResponseEntity<StaffAdministration.PermissionResult>` | `200` | `StaffOperationsApi.java:172` |
| `GET` | `/api/v1/staff/admin/services` | — | — | `ResponseEntity<List<StaffAdministration.ServiceView>>` | `200` | `StaffOperationsApi.java:179` |
| `POST` | `/api/v1/staff/admin/services` | `ServiceChange` | `RequestHeader:key` | `ResponseEntity<StaffAdministration.ServiceResult>` | `200` | `StaffOperationsApi.java:183` |
| `GET` | `/api/v1/staff/admin/counters` | — | — | `ResponseEntity<List<StaffAdministration.CounterView>>` | `200` | `StaffOperationsApi.java:190` |
| `POST` | `/api/v1/staff/admin/counters` | `CounterChange` | `RequestHeader:key` | `ResponseEntity<StaffAdministration.CounterResult>` | `200` | `StaffOperationsApi.java:194` |
| `GET` | `/api/v1/staff/admin/staff` | — | — | `ResponseEntity<List<StaffAdministration.StaffView>>` | `200` | `StaffOperationsApi.java:201` |
| `GET` | `/api/v1/staff/admin/capabilities` | — | — | `ResponseEntity<List<String>>` | `200` | `StaffOperationsApi.java:205` |
| `GET` | `/api/v1/staff/admin/reports` | — | `RequestParam:from; RequestParam:through` | `ResponseEntity<StaffAdministration.AdminReport>` | `200` | `StaffOperationsApi.java:209` |
| `GET` | `/api/v1/staff/admin/inventory` | — | `RequestParam:from; RequestParam:through` | `ResponseEntity<List<StaffAdministration.InventoryView>>` | `200` | `StaffOperationsApi.java:215` |
| `POST` | `/api/v1/staff/admin/sessions` | `SessionChange` | `RequestHeader:key` | `ResponseEntity<StaffAdministration.SessionResult>` | `201` | `StaffOperationsApi.java:221` |
| `POST` | `/api/v1/staff/admin/inventory` | `InventoryChange` | `RequestHeader:key` | `ResponseEntity<StaffAdministration.InventoryResult>` | `200` | `StaffOperationsApi.java:238` |
| `POST` | `/api/v1/staff/admin/config` | `Configuration` | `RequestHeader:key` | `ResponseEntity<StaffAdministration.ConfigState>` | `200` | `StaffOperationsApi.java:245` |
| `POST` | `/api/v1/staff/admin/retention` | `Verification` | `RequestHeader:key` | `ResponseEntity<RetentionMaintenance.Counts>` | `200` | `StaffOperationsApi.java:254` |
| `GET` | `/api/v1/staff/incidents/current` | — | — | `ResponseEntity<OfflineReconciliation.Hold>` | `200` | `StaffOperationsApi.java:263` |
| `POST` | `/api/v1/staff/incidents` | `Declaration` | `RequestHeader:key` | `ResponseEntity<OfflineReconciliation.Hold>` | `201` | `StaffOperationsApi.java:269` |
| `POST` | `/api/v1/staff/incidents/{id}/observe` | `Observation` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<OfflineReconciliation.Recorded>` | `200` | `StaffOperationsApi.java:276` |
| `POST` | `/api/v1/staff/incidents/{id}/resolve` | `Verification` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<OfflineReconciliation.Released>` | `200` | `StaffOperationsApi.java:285` |
| `POST` | `/api/v1/staff/admin/accounts/{id}/access` | `StaffChange` | `PathVariable:id; RequestHeader:key` | `ResponseEntity<StaffAdministration.Result>` | `200` | `StaffOperationsApi.java:292` |
| `GET` | `/api/v1/staff/admin/audit` | — | — | `ResponseEntity<List<StaffAdministration.AuditEntry>>` | `200` | `StaffOperationsApi.java:301` |
| `GET` | `/api/v1/staff/operations/audit` | — | — | `ResponseEntity<List<StaffAdministration.AuditEntry>>` | `200` | `StaffOperationsApi.java:307` |
| `GET` | `/api/v1/catalog/calendar` | — | — | `ResponseEntity<WindowInventory.Calendar>` | `200` | `WorkspaceApi.java:35` |
| `GET` | `/api/v1/staff/bookings/availability` | — | `RequestParam:sessionId; RequestParam:serviceCode; RequestParam:date` | `ResponseEntity<List<WindowInventory.Option>>` | `200` | `WorkspaceApi.java:40` |
| `GET` | `/api/v1/staff/bookings/lookup` | — | `RequestParam:reference` | `ResponseEntity<WorkspaceQueries.ReceptionBooking>` | `200` | `WorkspaceApi.java:48` |
| `GET` | `/api/v1/staff/dashboard` | — | `RequestParam:counter` | `ResponseEntity<WorkspaceQueries.Dashboard>` | `200` | `WorkspaceApi.java:59` |
| `PUT` | `/api/v1/staff/admin/sessions/{sessionId}` | `SessionChange` | `PathVariable:sessionId; RequestHeader:key` | `ResponseEntity<StaffAdministration.SessionResult>` | `200` | `StaffOperationsApi.java:229` |
| `POST` | `/api/v1/staff/admin/sessions/{sessionId}` | `SessionChange` | `PathVariable:sessionId; RequestHeader:key` | `ResponseEntity<StaffAdministration.SessionResult>` | `200` | `StaffOperationsApi.java:229` |

**Coverage:** 91 controller route rows; body DTO and status fields above are literal/source-derived, not separately exercised here.

## Controller-local request record declarations

Record components below preserve validation annotations. Requiredness can also arise from service validation, so an unannotated component must not be assumed optional. Nested DTO types and domain enums require their source declarations.

- `PlatformApi.java.PasswordChange`: `String currentPassword,String newPassword,String confirmPassword`
- `AccountPasswordApi.java.Change`: `@NotBlank String currentPassword,@NotBlank String newPassword, @NotBlank String confirmPassword`
- `AccountPasswordApi.java.Reset`: `@NotBlank String temporaryPassword,@NotBlank String confirmPassword`
- `BookingApi.java.Book`: `@NotNull UUID sessionId, @NotNull UUID inventoryId, @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,32}") String serviceCode, @NotNull LocalDate businessDate, Long customerPolicyVersion, CustomerCapturePolicy.Data customer`
- `BookingApi.java.Assisted`: `@NotNull @Valid Book booking, @NotNull UUID recipientReference, boolean verifiedPresent, boolean anonymousCustomer`
- `BookingApi.java.Cancel`: `CancellationReason reason`
- `BookingApi.java.Exchange`: `@NotNull @Pattern(regexp = "[A-Za-z0-9_-]{43}") String secret, @NotNull Scope scope`
- `BookingApi.java.Replace`: `@NotNull UUID expectedCredentialId, @NotNull Scope scope, @NotNull ReplacementReason reason`
- `BookingApi.java.DeliveryResponse`: `UUID bookingId, String bookingReference, String status, Instant deadline, UUID credentialId, String credentialDelivery, Credentials delivery, Long displayNumber`
- `BookingApi.java.LinkedBookingStatus`: `@JsonUnwrapped BookingService.Status booking, UUID ticketId, String service, LocalDate date, Instant start, Instant end, Instant early, boolean manage, WorkspaceQueries.TicketView ticket, boolean lateArrivalWindowOpen, boolean mayReplace, boolean capacityReduced, String mode`
- `BookingApi.java.Decline`: ``
- `QueueApi.java.AdmissionRequest`: `@NotNull UUID sessionId, @NotNull LocalDate businessDate, @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,32}") String serviceCode, boolean verifiedPresent, Long customerPolicyVersion, io.queuenexus.identity.customer.CustomerCapturePolicy.Data customer`
- `QueueApi.java.ConversionRequest`: `@NotNull UUID sessionId, @NotNull LocalDate businessDate, @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,32}") String serviceCode, boolean verifiedPresent, boolean consent`
- `QueueApi.java.CoordinateRequest`: `@NotEmpty List<@NotNull UUID> counterIds`
- `QueueApi.java.RemedyRequest`: `@NotNull CorrectionAction action, @NotNull UUID reservationId, @NotNull UUID expectedTicketId, boolean verifiedPresent, @NotNull RemedyReason reason`
- `QueueApi.java.Withdrawal`: `boolean consent`
- `QueueApi.java.VerifiedPresence`: `boolean verified`
- `QueueApi.java.EmptyCall`: ``
- `QueueApi.java.Transition`: `@NotNull ExpectedState expectedState`
- `QueueApi.java.CounterChange`: `@NotNull CounterMode expectedState, @NotNull CounterMode state, @NotNull DisruptionReason reason`
- `QueueApi.java.Disruption`: `@NotNull DisruptionReason reason`
- `QueueApi.java.InterruptionResolution`: `@NotNull Resolution resolution, @NotNull DisruptionReason reason, boolean verified, Instant actualCompletion`
- `QueueApi.java.VerifiedCorrection`: `@NotNull CorrectionKind reason, boolean verified, UUID assignmentId, UUID destinationSessionId, @Pattern(regexp = "[A-Za-z0-9_-]{1,32}") String destinationService`
- `QueueApi.java.Finalization`: `@NotNull SessionReason reason`
- `QueueApi.java.Unserved`: `@NotNull UUID ticketId, @NotNull SessionReason reason`
- `QueueApi.java.PriorityRequest`: `@NotNull PriorityAction action, @NotNull PriorityReason reason`
- `QueueApi.java.TicketResponse`: `UUID ticketId, long displayNumber, String status, Credentials delivery`
- `QueueApi.java.PrivateTicket`: `UUID ticketId, long displayNumber, String status, String service, LocalDate date, String counter, boolean capacityReduced`
- `StaffOperationsApi.java.Provision`: `@NotBlank @Size(max = 100) String username, @NotBlank @Size(max = 72) String password, @NotNull StaffRole role`
- `StaffOperationsApi.java.Configuration`: `Mode policy, UUID counterId, @Size(max = 100) String counterLabel, @NotNull @PositiveOrZero Long expectedVersion`
- `StaffOperationsApi.java.ProfileChange`: `@Size(max=100) String name, String primaryColor, String accentColor, boolean updateBranding, @NotNull @PositiveOrZero Long expectedVersion`
- `StaffOperationsApi.java.PermissionChange`: `@NotNull UUID staffId, @NotBlank String permission, boolean grant`
- `StaffOperationsApi.java.ServiceChange`: `UUID id, String code, String label, Integer durationMinutes, Boolean enabled, @NotNull @PositiveOrZero Long expectedVersion`
- `StaffOperationsApi.java.CounterChange`: `@NotBlank String action, UUID counterId, String code, String label, UUID serviceId, @NotNull @PositiveOrZero Long expectedVersion`
- `StaffOperationsApi.java.SessionService`: `UUID serviceId, io.queuenexus.policy.DispatchPolicy.BookingMode mode, Integer arrivalWindowMinutes, Integer bookingCutoffMinutesBeforeSlot, Instant sequenceBookingCutoff, Instant sequenceAdmissionCutoff`
- `StaffOperationsApi.java.SessionStaffing`: `UUID counterId, Instant startsAt, Instant endsAt`
- `StaffOperationsApi.java.SessionChange`: `@NotNull java.time.LocalDate businessDate, @NotNull Instant opensAt, @NotNull Instant scheduledEndAt, @NotNull Instant graceSupportUntil, Instant ordinaryCutoffAt, Instant lateRecoveryCutoffAt, int reservationPercent, int walkInPercent, int bufferPercent, List<UUID> counterIds, @Size(max=100) List<SessionStaffing> staffedIntervals, @NotNull @Size(min=1,max=100) List<SessionService> services, @NotNull @PositiveOrZero Long expectedVersion`
- `StaffOperationsApi.java.InventoryChange`: `@NotNull UUID inventoryId, @PositiveOrZero Integer unitCapacity, Boolean suspended, @NotNull @PositiveOrZero Long expectedVersion`
- `StaffOperationsApi.java.StaffChange`: `@NotNull StaffAdministration.Action action, @NotNull StaffAdministration.Reason reason, StaffRole role, UUID counterId`
- `StaffOperationsApi.java.Declaration`: `@NotNull HoldReason reason`
- `StaffOperationsApi.java.Observation`: `@NotBlank String reference, UUID ticketId, UUID counterId, @NotNull Instant observedAt, @NotNull EventOutcome outcome, @NotNull EventReason reason, String resolvesReference`
- `StaffOperationsApi.java.Verification`: `@NotNull Boolean verified`
- `StaffOperationsApi.java.CredentialRecovery`: `@NotNull @Pattern(regexp="RESERVATION&#124;TICKET") String targetKind, @NotNull UUID visitId, @NotNull UUID proofCredentialId, @NotBlank @Size(min=43,max=43) @Pattern(regexp="[A-Za-z0-9_-]{43}") String privateCredential, @NotNull Scope replacementScope, @NotNull ReplacementReason reason, @NotNull Boolean customerRequested, @NotNull Boolean confirmed`

**Record declarations:** 43 across mapped controller files. For non-local body DTOs, follow the qualified Java type in the route table. Error handling is described in [API_CONTRACT](design/API_CONTRACT.md) and `ApiProblems.java`; per-route exhaustive status/code mapping remains a release documentation gap.

See [focused service-error review](API_V20_SERVICE_ERRORS.md) for controller-to-service conditions and remaining limitations.
