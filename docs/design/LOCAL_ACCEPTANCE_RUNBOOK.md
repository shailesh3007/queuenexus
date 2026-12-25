# Private local acceptance runbook

This runbook records a historical owner-private environment. For a separate synthetic checkout, use the [portable private package](../../deploy/README.md); do not reuse owner paths, credentials, volumes or ports.

## Purpose and boundary

This runbook operates the persistent synthetic QueueNexus acceptance stack for manual owner testing. It is reachable only at **https://localhost:18473**; Compose binds Nginx to `127.0.0.1`. It is not public hosting, and it does not clear the deployment security gate. The app, MySQL and Nginx versions and approved SD-06–SD-10 technology freeze remain unchanged. MySQL 8.4.13 still has the unresolved Critical findings recorded in [release security assessment](RELEASE_SECURITY_ASSESSMENT.md); do not expose this stack beyond loopback.

## Current candidate

- Active application: `queuenexus:prompt34d-candidate`, linux/amd64, image ID `sha256:780236532a98bd25c6e912695e2cc2faed1ccf6b383ffc0f23f31c8865636001`, runtime user `10001:10001`; packaged JAR SHA-256 `c935b7a7926068262131514da679ff0c73418b893f52185cd3af80a930c451d3`.
- Previous rollback application: `queuenexus:prompt34c-candidate`, image ID `sha256:9691367a079fe64eeadc014201f9817f484593fc63112dbb4a21037d5e79aaa8`; it remains available locally.
- MySQL: `mysql:8.4.13@sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5`; image ID `sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a`.
- Nginx: `nginx:stable-alpine@sha256:f0727776f9401cbf050049551a438f4a5343b007220b14c9432af54a0bb9a849`; image ID `sha256:4e1344beeb5325f610d40944e24a9cdfda2854969343779710cd8bfab9b5b09b`.
- Compose project: `queuenexus-local-acceptance`; persistent database volume: `queuenexus-local-acceptance_mysql-data`.
- Local configuration, secret files, credentials and self-signed TLS key/certificate are in `$HOME/.local/share/queuenexus/local-acceptance` with directory mode 0700 and file mode 0600. None belongs in Git.

### Prompt 34C.1 app-only activation

The owner authorized and completed an app-only update on 2026-12-14. MySQL and Nginx container identities were unchanged; the persistent volume remains `queuenexus-local-acceptance_mysql-data`. Pre- and post-update aggregate queries matched: one anonymous context, two reservations, both active and unclaimed (one Collection and one Registration on 2026-12-15); Flyway V1–V13 history matched exactly. The app still mounts the same file-backed DB password and versioned delivery-key files. Nginx still mounts the same local TLS certificate/private key and binds only to `127.0.0.1:18473`.

The protected external Compose env file still names the prior app image. Therefore, whenever a future `compose up` may recreate the app, pass the active image override shown below; ordinary `compose stop`/`start` operates on the already-created candidate container. This override changes no secret paths and recreates only the app service. Never add `down -v` or recreate MySQL for an application update.

```sh
QUEUENEXUS_APP_IMAGE=queuenexus:prompt34c-candidate docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml up -d --no-deps --wait app
curl --fail --silent --show-error --cacert $HOME/.local/share/queuenexus/local-acceptance/https-certificate.pem https://localhost:18473/actuator/health/readiness
docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml ps
```

If readiness or a required owner smoke check fails, roll back only the app by running the same Compose command with `QUEUENEXUS_APP_IMAGE=queuenexus:prompt33b-candidate`. Confirm the tag resolves to the recorded rollback image ID before rollback. The app rollback does not reverse database migrations; this candidate adds no migration. MySQL, its named volume, Nginx, TLS files and delivery keys are not changed by either app-only command.

The MySQL network is internal. The application has no published host port. Only Nginx is published, on `127.0.0.1:18473`. The app uses the `prod` profile, a read-only root filesystem, UID/GID 10001, mounted file-backed database and credential-delivery secrets, readiness-gated startup, and the existing pinned Nginx ingress. MySQL state survives container recreation in the named volume.

## Browser certificate and access credentials

Open `https://localhost:18473`. The local certificate is self-signed. Verify its fingerprint locally with:

```sh
openssl x509 -in $HOME/.local/share/queuenexus/local-acceptance/https-certificate.pem -noout -sha256 -fingerprint -subject -ext subjectAltName
```

For a browser that blocks an exception, import that certificate only into a dedicated browser profile's local certificate store after comparing the fingerprint. Do not disable TLS validation, install it into the operating-system trust store, or reuse it for another hostname. Its 365-day expiry is not automated; regenerate and reconfigure it only during an owner-managed maintenance window.

The generated local administrator, receptionist, counter operator and supervisor usernames/passwords are stored in `$HOME/.local/share/queuenexus/local-acceptance/owner-credentials.txt` (mode 0600). The owner can read it from a local terminal, for example `less $HOME/.local/share/queuenexus/local-acceptance/owner-credentials.txt`. Do not paste its contents into chat, tickets, logs, screenshots or Git. These are synthetic demo accounts. Change or reprovision them through supported staff administration if shared with another tester.

The initial centre and seven days of synthetic 09:00–13:00 and 16:00–19:00 availability were seeded through the existing `local` bootstrap profile, which is disabled in the running production-profile service. No bookings or lifecycle smoke-test records were created. The centre is `Synthetic Diagnostic Centre`, with General Registration and Blood Sample Collection; C1 supports both and C2 supports General Registration. Availability and session boundaries follow the configured Asia/Kolkata zone. Operators and supervisors were provisioned through the authenticated, CSRF-protected administrator API, with required audit records.

## Operate the persistent stack

Run commands from the repository root. The external environment file contains paths and pinned image references, not secret values.

```sh
QUEUENEXUS_APP_IMAGE=queuenexus:prompt34d-candidate docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml up -d --wait
docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml ps
docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml logs --tail=100 app mysql ingress
docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml stop
docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml start
```

`stop` preserves the containers and data; `start` resumes them. `restart` also preserves data, but an application restart can cause a brief HTTPS 502 while readiness returns; wait for all services to become healthy before resuming work. `up -d --wait` checks health after a restart or after containers have been recreated. Logs are access controlled but should still be reviewed before sharing; never share raw logs without checking for sensitive data.

To roll back the current Prompt 34D app only, after confirming the rollback tag still resolves to image ID `sha256:9691367a079fe64eeadc014201f9817f484593fc63112dbb4a21037d5e79aaa8`, run:

```sh
QUEUENEXUS_APP_IMAGE=queuenexus:prompt34c-candidate docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml up -d --no-deps --wait app
```

Then verify HTTPS readiness and all three service health states. This command recreates only the app service; it does not reverse migrations. Prompt 34D introduced no migration. Do not use `down`, `down -v`, or a stack-wide restart for an app-only rollback.

To stop and remove only the project containers and networks while preserving the named database volume, use the same Compose arguments with `down` (omit `-v`). Do not use `docker system prune`, `docker volume prune`, or broad cleanup commands.

### Explicit synthetic-data reset (destructive; owner action only)

This checkpoint did not reset or delete data. If the owner later explicitly wants a clean acceptance database, first capture any needed synthetic evidence and verify the project name and volume identity, then run this project-scoped destructive command. This permanently deletes `queuenexus-local-acceptance_mysql-data`; do not run it as routine cleanup.

```sh
docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml down -v
docker --context desktop-linux compose --env-file $HOME/.local/share/queuenexus/local-acceptance/compose.env -p queuenexus-local-acceptance -f compose.production.yaml up -d --wait
bash $HOME/.local/share/queuenexus/local-acceptance/bootstrap-synthetic-demo.sh
```

The bootstrap helper is stored outside the repository at mode 0700. It reads the already protected owner credentials file, performs a removable one-off app bootstrap attached to the existing project database network, and removes that one-off container after startup. It does not change the production service's disabled bootstrap setting.

Bootstrap creates only the administrator and receptionist accounts. After a reset, sign in as the administrator and reprovision the counter operator and supervisor through the same authorized API path described in the checklist; use new generated passwords and update the protected owner credentials file. Do not restore those accounts with SQL.

The only supported bootstrap entry point is the app's existing `local` profile with `QUEUENEXUS_BOOTSTRAP_ENABLED=true`; it seeds the generic synthetic configuration, optional sessions when `QUEUENEXUS_BOOKING_SEED=true`, and administrator/receptionist accounts. The production service must remain on profile `prod` with bootstrap disabled. Do not add accounts or queue state through SQL.

### Prompt 34C.1 deployment record · 2026-12-14

The authorized app-only update completed using the image override shown above. The active app container is `2f826e6659d24bf7a17a6f558fc0309634d7bfecce17f32b1432947ae97e8653`; it runs the exact candidate image recorded above as UID 10001, is healthy, uses the `prod` profile, and publishes no host port. MySQL container `21291c8c4edc8a9bb24db86ab0cd304d3be43b520fd55008aa35b93c1212f7eb` and ingress container `4adccce4ac76865a2da0812c34b7a8c2a797a920abbbb54ab28234a1bf017c4d` retained their prior identities and image IDs. The MySQL named volume identity and its before/after inspect record are unchanged.

The private before/after aggregate query outputs are byte-identical: one anonymous context, two reservations, both confirmed/active/unclaimed, one each for Collection and Registration on 2026-12-15. Successful Flyway versions 1–13 are byte-identical before and after. HTTPS probes with certificate verification returned 200 for `/`, `/book`, readiness, liveness and `/assets/journey.js`; `/actuator/env` returned 404. An initial probe used the wrong static-asset path and returned 404; the template-confirmed path above returned 200. No Maven suite or owner manual acceptance was run for this app-only switch. The 18-path Prompt 34C candidate manifest was verified before this runbook's deployment record was appended; this runbook hash therefore intentionally differs from that pre-deployment manifest.

### Prompt 34D.1 deployment record · 2026-12-14

The owner authorized an app-only update to Customer Experience V2. The explicit override selected `queuenexus:prompt34d-candidate`; its local linux/amd64 image ID is `sha256:780236532a98bd25c6e912695e2cc2faed1ccf6b383ffc0f23f31c8865636001`. The running JAR at `/app/queuenexus.jar` hashes to `c935b7a7926068262131514da679ff0c73418b893f52185cd3af80a930c451d3`, and the app runs as UID/GID 10001. Prompt 34C image `sha256:9691367a079fe64eeadc014201f9817f484593fc63112dbb4a21037d5e79aaa8` remains locally available as the rollback target.

The app container was recreated and became healthy. MySQL container `21291c8c4edc8a9bb24db86ab0cd304d3be43b520fd55008aa35b93c1212f7eb` and Nginx container `4adccce4ac76865a2da0812c34b7a8c2a797a920abbbb54ab28234a1bf017c4d` retained their exact identities and image IDs. The named volume `queuenexus-local-acceptance_mysql-data` retained the same driver, mountpoint and creation timestamp. App file-backed DB and delivery-key mounts and ingress TLS mounts remain attached to their original protected files. Ingress remains bound only to `127.0.0.1:18473`; MySQL and the app publish no host ports.

Private anonymized before/after aggregate files are byte-identical. They record one anonymous context; two confirmed reservations and one cancelled reservation (one cancelled Collection on 2026-12-14; confirmed Collection and Registration on 2026-12-15); three active credentials per scope; four staff accounts; 11 business-audit rows; six operation outcomes; three credential deliveries; and successful Flyway versions V1–V13. No IDs, credentials, cookies or secret values are recorded. No booking, credential, account, audit or idempotency row changed during this update.

Certificate-validated HTTPS returned 200 for `/`, `/book`, `/my-visits`, `/access`, `/staff/login`, `/assets/journey.css`, `/assets/journey.js`, readiness and liveness; `/actuator/env` returned 404. A no-context My Visits API request and unauthenticated private booking request returned 401; these checks verify access boundaries only and do not claim authenticated access to an existing visit. `/my-visits` and `/access` carry `Cache-Control: no-store, private`; the My Visits API carries `no-store`. CSP retained `script-src 'self'` and other self-only restrictions while allowing `data:` only for images; HSTS remained present. No browser automation or owner manual acceptance was performed, and no full Maven suite was rerun. The Prompt 34D 40-path manifest remains unchanged as historical evidence; activation documentation is later and separately fingerprinted under `/tmp/queuenexus-prompt34d1/`.

## Readiness and operational notes

Compose health checks passed for MySQL SQL connectivity, application readiness (including database), and Nginx configuration. Fresh V1–V13 Flyway migrations completed and the production app started with Hibernate validation. `/actuator/health/readiness` is available through the ingress; `/actuator/env` returned 404. Staff pages require authentication. Use only synthetic data. A local browser smoke check is not a backup/restore exercise, a public security assessment or formal manual acceptance.

Manual acceptance steps are in [MANUAL_ACCEPTANCE_CHECKLIST.md](MANUAL_ACCEPTANCE_CHECKLIST.md). All owner-executed results are initially **NOT RUN**.

## Prompt 35B isolated candidate routing

The private persistent acceptance stack still serves its existing V13 application. For a separately authorized tenant-aware V17 candidate, use /t/<approved-slug>/ for a tenant and / for the platform homepage. Staff login, My Visits and booking URLs are beneath the tenant prefix. Never use the persistent V13 volume for a rehearsal or connect the older application to a migrated copy. See [migration startup](../planning/SAAS_MIGRATION_PROPOSAL.md).


### 35B.2 authenticated compatibility checks

A tenant-aware sample started on the separately verified V17 restore with
identical compiled resource bytes. Direct private HTTP exercised migrated
staff sign-in and session rotation, workspace, configuration, audit, logout,
and access denial after logout. Original customer VIEW authority still
exchanged and permitted status and My Visits with management denied. The
same journeys passed after restart. A second disposable tenant fixture
also verified foreign staff and customer denial. Cryptographic recovery of
historical envelopes was an independent controlled check, and expired
envelopes remained denied at current time. This does not extend authority
or alter historical credential expiry. No persistent stack action was taken.
# 35C.2 V18 boundary

V18 introduces platform grant provenance, private operation outcomes and
optional branding colors. Configure a distinct protected platform fingerprint
keyring before enabling platform bootstrap. This is not authorization to update
the persistent acceptance stack. Restore a protected pre-migration backup after
partial MySQL DDL failure; do not blindly retry or automatically repair Flyway.
