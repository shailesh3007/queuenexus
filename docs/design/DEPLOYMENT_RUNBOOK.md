# Production deployment runbook

For a new checkout, begin with the [portable private deployment package](../../deploy/README.md). Some commands below preserve historical task-specific `/tmp` evidence paths and should not be copied into a new installation. Public release remains blocked by SD-04 and the later [release readiness record](RELEASE_READINESS.md).

This runbook prepares the approved single-instance QueueNexus modular monolith for a privately operated deployment. It does not authorize public deployment. Use synthetic data for the local release check. S06-01 maps to NFR-004/005/007/008, BR-007, AC-21/26/27 and T-19/20/22. See the [release readiness record](RELEASE_READINESS.md), [approved architecture](../planning/APPROVED_ARCHITECTURE_DECISIONS.md), [remaining decisions](../planning/APPROVED_REMAINING_DECISIONS.md) and [operations and recovery guide](OPERATIONS_AND_RECOVERY.md).

## Infrastructure estimate

The initial small-demo estimate is four CPU cores, 8 GiB RAM, 20 GiB of database storage plus separate encrypted backup capacity, and a Linux host with Docker Engine and Compose v2. Compose caps the application at 1.5 GiB, MySQL at 3 GiB and the Nginx ingress at 256 MiB. These are conservative starting allocations, not measured capacity or availability targets. Measure the intended synthetic workload and database growth before selecting production limits. Do not run multiple application instances.

Use one MySQL 8.4 InnoDB database with a persistent volume and one application container. Publish only Nginx on HTTPS. Nginx and the application share a dedicated ingress network. MySQL and the application share an internal-only database network. MySQL has no published port. The application has no published host port. The sample host bind defaults to loopback for local verification.

## Image and secret inputs

Build the application image from the repository's pinned Java 21 base manifests. Promote an application image by immutable registry digest after its build and scan are accepted. Set QUEUENEXUS_APP_IMAGE to the full image reference. Set QUEUENEXUS_MYSQL_IMAGE to the approved MySQL 8.4.13 image digest and QUEUENEXUS_INGRESS_IMAGE to a reviewed Nginx image with a digest. A tag by itself is mutable.

Prepare a host directory restricted to the deployment operator, such as /etc/queuenexus/secrets with mode 0700. Use individually readable secret files with no trailing newline where noted. Never commit these files or put secret values in a Compose environment file.

| Input | Source or format |
| --- | --- |
| QUEUENEXUS_DB_USER | Dedicated MySQL application account name. |
| QUEUENEXUS_DB_PASSWORD_FILE | Random application database password. Mounted read-only for both MySQL initialization and application config-tree import. |
| QUEUENEXUS_MYSQL_ROOT_PASSWORD_FILE | Random MySQL root password used by the database image and restricted maintenance commands. |
| QUEUENEXUS_DELIVERY_ACTIVE_KEY_FILE | Active key identifier, 1–48 letters, digits, underscore or hyphen, with no newline. |
| QUEUENEXUS_DELIVERY_KEYS_FILE | Comma-separated key-id:base64 entries. Each value decodes to 32 random bytes, key IDs are distinct, key material is distinct, and the active identifier is present. Include only retired keys needed for unexpired encrypted deliveries. |
| QUEUENEXUS_TLS_CERTIFICATE_FILE | TLS certificate chain file for the chosen ingress hostname. |
| QUEUENEXUS_TLS_PRIVATE_KEY_FILE | Matching private key, readable only by the deployment operator on the host. |
| QUEUENEXUS_HTTPS_BIND_ADDRESS | Local verification uses 127.0.0.1. A hosted listener requires the separately approved network boundary. |
| QUEUENEXUS_HTTPS_PORT | Local verification defaults to 8443; hosted deployments normally bind the approved HTTPS port. |

The Compose file mounts these files as container secrets. Spring imports only the application database and credential-delivery secrets from /run/secrets. MySQL receives password file inputs through the image's _FILE settings. The application runs with UID/GID 10001, a read-only root filesystem, a writable temporary filesystem and no Linux capabilities.

Production profile prod requires the external database values, disables demo bootstrap, uses Secure/HttpOnly/SameSite=Lax cookies, and ignores forwarded headers. Production does not create the first administrator. The owner must approve a controlled, attributable first-administrator provisioning procedure before deployment. Do not enable local/demo bootstrap or expose staff account creation publicly.

## Build, inspect and validate configuration

Run from the reviewed repository checkout. These commands use linux/amd64, matching the recorded local release platform. Supply immutable image references and secret-file paths from the deployment's restricted operator environment.

~~~sh
docker buildx build --platform linux/amd64 --tag queuenexus:release-candidate --load .
docker image inspect queuenexus:release-candidate
docker image inspect mysql:8.4.13
docker compose --env-file /etc/queuenexus/compose-paths.env -f compose.production.yaml config --quiet
~~~

Before promotion, scan the exact application, MySQL and ingress image digests with current vulnerability databases and preserve the scanner version, database timestamp, full results and applicability review. Record the locally built application image ID and any registry digest separately. A local build without a registry reference has no registry digest.

For an initial database, Compose starts MySQL and waits for its authenticated SQL health check before starting the application. Flyway applies versioned migrations and Hibernate validates the resulting schema. Do not edit an applied migration or use flyway clean. Readiness remains down until the application and database are ready. Nginx waits for application readiness before accepting traffic.

## HTTPS boundary and smoke checks

The Nginx ingress publishes TLS only. It accepts TLS 1.2 and 1.3, uses externally supplied certificate files, adds HSTS and common browser protections, and applies a 64 KiB request-body limit. Its access log records client address, time, HTTP method, status, response bytes and duration without request targets or referers. Do not put tracking or staff credentials in URLs. Keep error and application logs access controlled and apply the configured 14-day log rotation at the host collector.

The repository server block uses `server_name _` solely for the loopback candidate check. Before any hosted use, replace it with the owner-approved hostname and configure unmatched Host values to be rejected; the TLS certificate must cover that hostname. The local self-signed certificate and wildcard server name are not public deployment settings.

Nginx replaces client-supplied Forwarded and X-Forwarded-* values with its own single-hop values. The application retains server.forward-headers-strategy=none, so it does not treat forwarding headers as trusted transport or client identity. The app has no host-published listener. Only the Nginx and application containers share the ingress network, and MySQL is reachable only on the internal database network. Do not attach unrelated services to either network.

Because the app deliberately ignores forwarding metadata, Nginx rewrites absolute upstream `http` Location responses to `https` and the incoming request authority. This keeps authentication redirects on the TLS origin without enabling proxy-header trust in Spring. The production hostname and accepted Host policy still require owner selection and target-specific ingress configuration.

Start the configured stack with docker compose --env-file /etc/queuenexus/compose-paths.env -f compose.production.yaml up -d. Verify that only the ingress service publishes a host port, both MySQL and the app publish none, MySQL is healthy, app readiness is healthy, and Nginx configuration is valid. From an approved client on the intended network, verify TLS certificate identity, /actuator/health/liveness, /actuator/health/readiness, staff sign-in, a role-limited staff request, a synthetic anonymous booking, private credential delivery, CSRF rejection and enforcement, and no-store headers on private responses. Verify unsupported Actuator endpoints are denied. Inspect edge and application logs for credentials and request targets. Send a synthetic forwarded-header spoof test through HTTPS and confirm that only ingress-generated headers reach the application boundary.

Restart the application container after creating a synthetic booking. Confirm its durable state remains available and replay rules remain authoritative. Do not call physical service during a database lock or use a restart as a business recovery action.

## Backup, restore and recovery

Before a release or database maintenance, pause new intake through the approved operator procedure and create an encrypted off-host backup. Keep a checksum, database image identity, application image digest and timestamp alongside the backup. A persistent volume alone is not a backup.

For MySQL, use a consistent logical export while write traffic is quiesced or use a storage-level snapshot procedure that has been validated for MySQL. Restore a copy into a separate isolated MySQL instance, then verify schema version, establishment configuration, bookings, uniqueness, audit, outcomes, active assignments, recovery state and readiness. Never validate a restore by overwriting the live volume.

During a database outage, readiness must fail and failed writes must not be reported as successful. Follow facility manual operating procedures, record actual events under the authorized reconciliation protocol, and keep the operational reconciliation hold until an authorized supervisor has reconciled and verified the offline facts. Preserve unresolved incidents and audit history.

Credential delivery key rotation retains only distinct retired keys required to decrypt unexpired envelopes. After restoring database state or nonce allocator state, configure fresh delivery key material before accepting issuance. Never restore an old key and resume issuance against a restored nonce cursor.

## Upgrade and rollback

Record current application and database image digests and complete a verified backup. Pull and inspect the new images before the maintenance window. Start MySQL, wait for its SQL health check, then start the application and monitor Flyway and readiness. Recheck the HTTPS smoke cases before reopening intake.

Rolling back the application image does not reverse database migrations. Roll back the application only when the previous binary is known to be compatible with the migrated schema. If a migration is incompatible, stop writes, retain the reconciliation hold, restore the verified pre-upgrade backup into an isolated target, validate it, and plan a controlled cutover. Do not improvise down migrations or delete migration history.

## Troubleshooting and cleanup

Use docker compose ps, docker compose logs --tail=100 app mysql ingress, Nginx configuration testing, TLS certificate inspection and readiness results to diagnose startup. Do not include passwords, key contents, cookies, query strings or customer credentials in support bundles. Keep raw database exports encrypted and out of Git.

For local verification, stop only the task's named Compose project with docker compose --env-file /tmp/queuenexus-prompt33/compose.env -f compose.production.yaml down. Preserve the database volume when you need its test state. Delete it only after verifying the Compose project and volume identity and only when the synthetic test is complete. Do not use global prune commands.

## Release acceptance checklist

- [ ] Branch, commit and complete candidate paths are reviewed and match the approved release candidate.
- [ ] Exact application, MySQL and ingress image IDs, platforms and registry digests are recorded.
- [ ] Current vulnerability scans cover the exact images and dependency findings, with no unresolved critical blocker.
- [ ] Maven unit/integration evidence, the 80% core scheduling line threshold, migration checks, replay checks and exact CI evidence pass.
- [ ] HTTPS ingress, request limits, log policy, forwarded-header boundary and private MySQL network are verified.
- [ ] External secrets and controlled first-administrator provisioning are approved and tested.
- [ ] Authenticated/anonymous smoke checks, restart and isolated restore drill pass.
- [ ] Backup, recovery hold, maintenance window, rollback compatibility and operator ownership are accepted.
- [ ] Hosting, domain, exposure, certificate lifecycle and public deployment receive separate owner authorization.

## Owner decisions before Prompt 34

The owner must select and approve the hosting environment, hostname and public network boundary; certificate issuance and renewal ownership; secret manager and rotation responsibility; first-administrator creation; backup location, retention, restore objective and downtime; operational coverage and migration maintenance window; and the registry, image provenance/signing policy and CI evidence to use for the exact release candidate. This prompt does not choose a provider, purchase resources, publish an image or authorize public deployment.

### Prompt 33C image-selection hold

Do not substitute a new MySQL image digest in the deployment environment yet. The [current candidate assessment](IMAGE_CANDIDATE_ASSESSMENT_33C.md) found that Docker Library 8.4.13.1 retains two Critical findings, while Oracle's supported 8.4.13.1 Community Server image has 88 High rows with reported fixes. Neither candidate is accepted under the release policy. If a different official image is approved later, verify its environment-variable and secret-file behavior, entrypoint, persistent-volume ownership, logical restore from the previous image, V1–V13 validation, application operations and backup/rollback plan before changing this runbook's image reference. Application rollback never reverses database migrations.

### Prompt 33C-A/33D freeze and local check

SD-06–SD-10 supersede the proposed image replacement path above: keep the existing pinned Java, MySQL 8.4.13 and Nginx images as the local assessment candidate. The [Prompt 33D record](INTEGRATED_VERIFICATION_33D.md) verifies the frozen stack, 17 loopback browser checks, application restart and an isolated logical restore. The public deployment gate remains blocked by the two unresolved MySQL Critical rows and pending High/Unknown dispositions; the owner has not approved exceptions. Do not interpret the successful local verification as permission to publish or expose the stack.

For this single-instance stack, an app restart returned HTTP 502 for approximately ten seconds before readiness recovered. Allow for a maintenance window and verify health after each restart. The local restore used a separate disposable schema, a byte-matched logical re-export, V13 application startup and decryption of retained synthetic delivery records; it does not establish a target-host recovery objective. Keep the previously documented reconciliation hold and fresh active delivery key requirement for any real restore.
