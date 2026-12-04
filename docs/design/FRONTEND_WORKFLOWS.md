# Same-origin frontend workflow

Proposed Thymeleaf, Bootstrap 5 and vanilla JavaScript screens for FR-009/010/017. Use shared application services from MVC form handlers or versioned REST; no duplicated business logic in view/controller. [API](API_CONTRACT.md) · [Security](SECURITY_DESIGN.md)

| Page | Actor and operations | Interaction |
| --- | --- | --- |
| `/book` | Public/context, catalog, availability, BOOK | Choose service/session and option, show cutoff and status. Availability is advisory. Preserve operation key on lost response and refresh availability after quota conflict. |
| `/booking/{id}` | Scoped view/manage, private status, CANCEL, REPLACE, DECLINE | Show approved arrival terms and missed status. Scope management buttons independently of view. Render controlled replacement choices, opt out and revalidate on confirmation. |
| `/access`, `/ticket/{id}` | Anonymous context and valid scoped credentials | Secure POST credential exchange. One-time display panel offers permitted recovery instructions. Show own token, status and disruption without exposing another customer. |
| `/staff/login` | Staff login/logout | Credentials POST with CSRF, rotate session, generic login failure and no browser password echoes. |
| `/staff/reception` | R | WALK, staff BOOK, CLAIM, VERIFY_EARLY, LATE, RETURN, ABSENCE, CONVERT, WITHDRAW, authorized CALL. Highlight late deadlines and verified presence. Offer printed or verbally communicated display number for assisted visits. |
| `/staff/counters/{id}` | R/O scoped; S oversight | CALL, EARLY on a verified opportunity, O START/COMPLETE/INTERRUPT, authorized mode changes. Show held work and safe recovery. Reception never sees default start/complete controls. |
| `/staff/operations` | S | COORDINATE, PRIORITY, RELEASE/RESOLVE, CORRECT/REMEDY, incident workflow, UNSERVED and FINALIZE. Require structured reason and confirmation for sensitive state changes. |
| `/staff/audit`, `/staff/admin` | S/A scoped, A configuration and roles | Minimal audit and configuration views. Version forms, show validation errors, preserve last administrator and avoid accidental active-session changes. |

Server validation and authorization are decisive. Provide inline errors for validation, a refresh-and-retry path after state conflict, and an unavailable indicator for transient failure. Disable controls while submitting, retain the same operation key for the same intent, and do not issue a new key after an ambiguous response. Authorized OPEN idle no-selection is a normal result, while occupied or unavailable is a state conflict. Show no eligible customer without presenting a retryable transport error. Browser interaction keeps scoped secrets out of query strings, localStorage, navigation links and cached pages. Secure cookies and CSRF tokens accompany same-origin requests. Use escaped text and no third-party scripts for sensitive pages.

Poll own customer status every 10 seconds by default, staff status every five. Pause or reduce in hidden tabs, use bounded failure backoff, show last successful refresh/staleness and stop customer polling at terminal state. Polling never allocates tokens, calls customers, reconciles deadlines or rotates credentials. A stale display cannot authorize a command. Keep polling and presentation polish behind first usable workflow and correctness verification.
