# SA-D122 — Staff Password API Error-Contract Correction

Date: 2026-12-24
Decision: Owner approved
Baseline: cdbd716a97d22f672a86fe9da6995c04a0eb58cb
Disposition: Remediated; focused regression passed

## Defect

AccountPasswordApi was absent from the BookingErrors
RestControllerAdvice assignableTypes allowlist.

BusinessProblem exceptions could escape the intended
RFC 9457 API exception handler.

## Affected endpoints

- POST /api/v1/staff/account/password
- POST /api/v1/staff/admin/accounts/{id}/password-reset

## Approved correction

Add AccountPasswordApi.class to the existing
BookingErrors controller allowlist.

No business rules, authorization grants, dependencies,
database migrations or password storage changes.

## RED regression

Test: TwoTenantConfigurationWorkflowIT
Finished: 2026-12-24T16:57:56+05:30
Maven duration: 41.451 seconds

Tests: 1
Failures: 0
Errors: 1
Skipped: 0

Result: BUILD FAILURE — intentional defect reproduction.

The mismatched password confirmation produced an
unhandled BusinessProblem wrapped in ServletException.

Relevant execution path:

- AccountPasswordApi.change
- PasswordManagement.staffChange
- PasswordPolicy.requireNew

## GREEN regression

Test: TwoTenantConfigurationWorkflowIT
Finished: 2026-12-24T17:02:49+05:30
Maven duration: 43.575 seconds
Test duration: 33.20 seconds

Tests: 1
Failures: 0
Errors: 0
Skipped: 0

Result: BUILD SUCCESS.

Regression assertions cover:

- Mismatched confirmation: 400 VALIDATION_FAILED.
- Incorrect current password: 403 ACCESS_DENIED.
- Missing required field: 400 VALIDATION_FAILED.
- Administrator self-reset: 403 ACCESS_DENIED.
- RFC 9457 content type and stable problem codes.
- No-store response header and correlation ID.
- Existing successful password change and login.
- Both tenant configuration workflows.

## Evidence boundaries

The focused test extended an existing JUnit test method.
It does not increase the total test count.

The previous committed 216/216 verification remains
historical evidence for its original commit.

Mandatory full CI verification is required for the
new committed candidate.

Raw test logs containing synthetic credentials and
session tokens are excluded from public evidence.

Datadog telemetry warnings did not prevent verification.

No Codex execution or owner deployment changes were
required.

SD-04 infrastructure security clearance remains blocked.
