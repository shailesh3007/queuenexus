# Public enquiry SMTP configuration (35E)

The public enquiry endpoint is disabled unless `QUEUENEXUS_ENQUIRY_ENABLED`
is explicitly set to `true`. It sends to the fixed QueueNexus business inbox
only. Do not put mail credentials in source control, Compose YAML, application
properties or this document.

Use the optional production overlay with protected external files:

```text
QUEUENEXUS_ENQUIRY_ENABLED=true
QUEUENEXUS_SMTP_USERNAME_FILE=/protected/path/to/smtp-username
QUEUENEXUS_SMTP_PASSWORD_FILE=/protected/path/to/smtp-password
```

Then include `compose.production-enquiry.yaml` alongside
`compose.production.yaml`. The protected files are mounted as Spring configtree
entries `spring.mail.username` and `spring.mail.password`; no credential values
are copied into the application environment. The base production Compose file
does not require these files and leaves delivery disabled.

The approved Gmail transport uses `smtp.gmail.com:587`, SMTP authentication,
required STARTTLS and normal certificate/hostname validation. The application
rejects delivery when these settings, trust validation or bounded timeout
requirements are weakened. Connection, read and write timeouts are bounded. The recipient and subject are server controlled;
the validated business email is Reply-To. There are no automatic retries or
visitor confirmation messages. Main application readiness does not depend on
SMTP. A sanitized delivery failure directs the visitor to the approved direct
email contact. Automated tests use a fake `JavaMailSender`; live Gmail delivery
has not been tested.

Abuse protection is bounded at two layers: the existing Nginx ingress limits
requests by the actual socket peer address to five per minute with a burst of
three, and the application keeps a bounded coarse backstop per ingress peer.
The application does not trust `X-Forwarded-For` or other visitor-controlled
address headers. The Nginx limit is the visitor-level control when deployed
behind the approved ingress; throttling returns a small RFC 9457 problem
response with `Cache-Control: no-store`.
