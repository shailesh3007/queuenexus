# Private deployment preparation

## Exact CI-scanned runnable package · workflow #32

This section supersedes the older Prompt 49/51 candidate examples below for a **new synthetic private run**. Workflow [#32](https://github.com/shailesh3007/queuenexus/actions/runs/51844538734) passed Java verification and the SD-04 automated scan on December 25, 2026. Its release ZIP is a complete local-image download, **not** a published registry image or authorization for public deployment. The [exact manifest](../evidence/07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json) distinguishes the PR head from the later merge commit and records both Docker-reported image/index IDs and the config digests inside the archives. Do not rebuild these three images for this path.

The downloaded `security-cleared-release-images.zip` is about 492 MiB. Confirm its SHA-256 is `d29cfdc8d1ca0465712ac59987a27d3d0a0e4ce25c0b221620e85dfcf5106ada` (the GitHub artifact digest for run #32), then verify its internal archives. Use a new restricted directory; preserve the original ZIP and manifest. The ZIP and any loaded images must stay outside public Git. If the download is absent, sign in to the workflow run page, download the named **run #32** artifact, and compare the GitHub artifact digest before use. The authenticated API endpoint is `https://api.github.com/repos/shailesh3007/queuenexus/actions/artifacts/17872136492/zip`; an owner-managed GitHub token is required for direct API download. Do not put a token in command history or repository files. The older `verification.zip` and `verification-main.zip` in Downloads are not run #32 evidence.

```sh
set -eu
export COMPOSE_DISABLE_ENV_FILE=1
release_zip=/protected/path/security-cleared-release-images.zip
test "$(sha256sum "$release_zip" | cut -d ' ' -f 1)" = d29cfdc8d1ca0465712ac59987a27d3d0a0e4ce25c0b221620e85dfcf5106ada
release_dir=$(mktemp -d /tmp/qn52-release.XXXXXX)
chmod 700 "$release_dir"
unzip -q "$release_zip" -d "$release_dir"
(cd "$release_dir" && sha256sum -c release-archives.sha256)
```

The expected inner SHA-256 values are in the manifest. The `summary.json`, `docker-image-ids.txt` and database metadata must match that manifest. Before `docker load`, check that the three local `ci-release-assessment` tags do not already name unrelated images. If they do, use a fresh isolated Docker daemon or stop for owner review; do not overwrite an owner tag. Once a daemon is available, load **only the verified archives**:

```sh
docker info >/dev/null
python3 -S - "$release_dir" <<'PYTHON'
import json, pathlib, subprocess, sys
manifest = json.loads(pathlib.Path("evidence/07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json").read_text())
missing = []
for name in ("app", "mysql", "nginx"):
    row = manifest["images"][name]
    tag = row["tag"]
    ids = subprocess.check_output(["docker", "image", "ls", "--no-trunc", "--quiet", tag], text=True).split()
    if not ids:
        missing.append(name)
    elif not set(ids) <= {row["docker_image_id"], row["config_digest"]}:
        raise SystemExit("Conflicting local release tag. Use an isolated daemon.")
for name in missing:
    subprocess.run(["docker", "load", "-i", str(pathlib.Path(sys.argv[1]) / (name + ".tar"))], check=True)
PYTHON
test ! -e .env.qn52release || exit 1
cp -n .env.ci32.example .env.qn52release
chmod 600 .env.qn52release
python3 -S deploy/prepare_synthetic.py .local-secrets/qn52release
ops() {
  python3 -S deploy/ops.py --project qn52release --env-file .env.qn52release --release-manifest evidence/07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json "$@"
}
dc() {
  docker compose --env-file .env.qn52release -p qn52release -f compose.production.yaml -f compose.production-keys.yaml -f compose.oracle-private.yaml "$@"
}
ops validate
dc -f compose.bootstrap.yaml up -d --wait --wait-timeout 240 --no-build --pull never
dc exec -T mysql sh -ec 'MYSQL_PWD=$(cat /run/secrets/mysql_db_password) exec mysql --protocol=TCP -h 127.0.0.1 -u "$MYSQL_USER" queuenexus -Nse "SELECT COUNT(*) FROM platform_admin_account; SELECT COUNT(*),MAX(CAST(version AS UNSIGNED)),SUM(success=0) FROM flyway_schema_history"'
# Expect one admin and 20 / 20 / 0. Stop here on any mismatch.
dc up -d --no-deps --wait --force-recreate --no-build --pull never app
dc restart ingress
ops smoke
ops status
```

Use a fresh Linux AMD64 Docker Engine with Compose v2+, Python 3, OpenSSL, unzip and GNU sha256sum. Allow two CPUs, 8 GiB RAM and 10 GiB free as planning estimates. Choose an unused project, volume, port and secret directory. In a clean shell unset inherited QUEUENEXUS_* overrides and export COMPOSE_DISABLE_ENV_FILE=1. Check Docker IPAM allocations and host routes before launch. For exhausted pools use two unused private /28 ranges as networks.database.ipam.config and networks.ingress.ipam.config subnet values in a project-only Compose overlay appended to every dc invocation. Keep database internal. See the [verified example](../evidence/07-ship/PROMPT52_8_EXECUTION.md).

Open https://localhost:18498/platform/login in an isolated browser profile trusting only the generated https_certificate for this demo. Its lifetime is three days. Retrieve the platform_bootstrap_username and platform_bootstrap_password privately from the new protected directory. Create a synthetic client, set the permission ceiling, provision the administrator, activate entitlement and lifecycle, change the initial staff password, configure a service, compatible staffed counter and current session with bookable capacity. Use the [role guide](../docs/ROLE_GUIDE.md) and [demo](../docs/DEMO_SCRIPT.md) for a synthetic reservation, reception arrival, Call Next and completion. SMTP stays disabled. A private competition fallback can use these archives offline under the owner-supplied runnable-release rule.

With the same shell and a fresh protected backup destination use `ops backup --output "$release_dir/demo.sql.gz"` and protect its JSON sidecar too. Run `ops stop` to preserve data. Resume with `ops start` using the same keys and project, omitting bootstrap. Keep backups separate from submission assets. See [recovery](#backup-restore-and-rollback).

## Inputs and setup

Prerequisites: Docker Engine with Compose v2, Python 3 with its standard library, OpenSSL, an already reviewed application image, and enough memory/disk for three containers. `compose.production.yaml` plus `compose.production-keys.yaml` use persistent named MySQL storage, a private database network, loopback-only HTTPS, protected file-backed secrets, health checks, resource limits and non-root/read-only app and ingress. The separate keys overlay preserves compatibility with existing owner-managed base Compose inputs. The database has no published port. The optional SMTP overlay stays disabled.

Copy `.env.production.example` to a new ignored project-specific file such as `.env.qn49demo` **only if that destination does not exist**, then select a unique project name, an available loopback port, and an exact application artifact. The pre-existing `.env.example` continues to serve the local development Compose file. The production example points to an inactive local candidate; a clean checkout must build or obtain a separately reviewed application image. The example MySQL/Nginx digests are **not** release-approved while SD-04 is open. Keep actual deployment secrets outside the repository and set the `*_FILE` paths in the project file; never put secret values there. Current Compose refuses missing file variables.

### Provisional Oracle MySQL initialization

For exact Oracle Community Server 8.4.13.1 linux/amd64 `sha256:c01dbe11c31f1a0c417eac202afbfba98b2a6fdbfd023eabe4f50c326f1ff55c`, `ops.py` adds `compose.oracle-private.yaml`. The official entrypoint reads `MYSQL_ROOT_PASSWORD` as a **file path**, but does not implement Docker Library's root/app `_FILE` variables. The overlay sets that path and mounts a reviewed script into the official init directory. On a **fresh volume only**, the script reads the app password file, creates a separate app account and grants it privileges only on `queuenexus.*`. Root uses the local socket for initialization. Neither the image nor V1–V20 migrations are modified.

`ops.py validate` requires 0600 nonempty secret source files, distinct root/app passwords, a nonprivileged app username and one URL-safe 32–128 byte token in each database password file, with **no newline**. The restricted alphabet also protects the official entrypoint's first-start root SQL interpolation. Missing or malformed secrets fail before Docker starts. `start` uses `--pull never`. Direct Compose calls bypass the preflight and can leave a partially initialized volume; inspect an isolated failure and restore from a verified backup or choose a *new* empty volume, without automatic destruction. Existing-volume restarts preserve users/data and do not rerun init. A new Oracle digest needs separate review and tooling update.

For a disposable local test only, `python3 -S deploy/prepare_synthetic.py .local-secrets/qn49` creates a unique 0700 directory with 0600 random passwords, independent 32-byte delivery and platform fingerprint keys, and a three-day localhost self-signed certificate. It refuses an existing directory, prints no values and never handles owner credentials. The ignored `.local-secrets/` directory is not a production secret store. Actual TLS certificate/key and platform credentials require operator provisioning and secure storage.

```sh
test ! -e .env.qn49demo && cp .env.production.example .env.qn49demo
python3 -S deploy/prepare_synthetic.py .local-secrets/qn49
python3 -S deploy/ops.py --project qn49demo --env-file .env.qn49demo validate
python3 -S deploy/ops.py --project qn49demo --env-file .env.qn49demo start
python3 -S deploy/ops.py --project qn49demo --env-file .env.qn49demo status
python3 -S deploy/ops.py --project qn49demo --env-file .env.qn49demo smoke
python3 -S deploy/ops.py --project qn49demo --env-file .env.qn49demo stop
```

`start` uses locally present exact images only and waits at most 180 seconds. `smoke` trusts only the configured synthetic certificate; it checks HTTPS readiness/liveness, home, platform login, a static CSS asset, unknown-tenant 404, HSTS and `nosniff`. It does not disable TLS validation or prove full acceptance. `stop` retains named volumes; no automatic `down -v` exists. The tool rejects `qn441`, non-loopback binding, enabled enquiry and missing/unprotected secret files. Choose a different project and secret directory for every isolated test; do not use owner ports, volumes or credentials.

## One-time platform bootstrap

The base production profile disables bootstrap. For a fresh isolated schema, the separately reviewed `compose.bootstrap.yaml` overlay mounts `queuenexus.platform.bootstrap.enabled=true` and protected username/password files. Start only after reviewing these inputs; the initializer creates a first platform account only when the account table is empty. After success, **remove the overlay** and restart only the isolated app; retain the credential in a protected password manager and rotate it through the authenticated account workflow. Never enable demo bootstrap in a public deployment. The synthetic generator creates disposable bootstrap files but `ops.py` does not turn bootstrap on automatically. Platform fingerprint keys are independent from delivery keys and remain required for protected operations.

For an isolated Oracle project `qn49demo`, use `docker compose --env-file .env.qn49demo -f compose.production.yaml -f compose.production-keys.yaml -f compose.oracle-private.yaml -f compose.bootstrap.yaml -p qn49demo config --quiet`, then the same prefix with `up -d --wait --wait-timeout 120 --no-build --pull never app`. After confirming the one account/audit result, use the same command **without** `compose.bootstrap.yaml` to recreate only the isolated app. Keep `compose.oracle-private.yaml` for every Oracle command. The administrator name/password are in protected files; do not print or paste them into logs. The earlier Prompt 49 bootstrap used the Docker Library path; this Oracle bootstrap overlay was not exercised in Prompt 51.

## Backup, restore and rollback

`backup --output /protected/path/name.sql.gz` uses a consistent `mysqldump --single-transaction` on the explicitly named isolated project. It creates a compressed dump plus a restricted JSON file containing source project, UTC time, size and SHA-256, and refuses overwrite. Store and encrypt off-host backups under the approved retention plan. The dump includes Flyway history; do not log its content. `restore --input ... --confirm-project <project>` verifies the digest and only accepts an **empty** `queuenexus` schema in an explicitly named target project. Start that target's MySQL service first, verify its isolation, then restore and start its app. Restore can be destructive even on a fresh target; the operator is responsible for volume/project selection. Never restore owner data or target `qn441`.

For an application-only rollback, capture the prior immutable image ID/digest, current image, configuration and a verified database backup **before** any change. Check migration compatibility first. Select the prior image in the protected project environment file, recreate only the isolated app, and verify readiness and business smoke. Do not automatically reverse Flyway migrations or restore the database. Configuration rollback is a separately reviewed file reversal. Database disaster recovery requires a fresh target, independent backup integrity check, nonce/key rotation review, schema validation and reconciliation hold before traffic. Do not assume an old application can read a newer schema.

## Test selection and CI

The ordinary Java 21 CI command is `./mvnw -B -ntp clean verify`; Surefire defaults to `*Test`, Failsafe to `*IT`. The Prompt 47.1 duplicate came from a focused command selecting the same `PlatformAuthenticationIT` with **both** `-Dtest` and `-Dit.test`. CI supplies the managed Mockito JAR as a Java agent where the runner cannot attach it dynamically. Use these commands instead (pass `-Dmockito.agent=-javaagent:<managed-mockito-core-jar>` when required by the Java 21 runner):

```sh
./mvnw -B -ntp test
./mvnw -B -ntp -Dtest=TenantRoutingFilterTest test
./mvnw -B -ntp test-compile failsafe:integration-test failsafe:verify
./mvnw -B -ntp -Dit.test=PlatformAuthenticationIT test-compile failsafe:integration-test failsafe:verify
./mvnw -B -ntp clean verify
```

The first two are unit selection; the next two run real MySQL Testcontainers and require Docker. The final command is mandatory complete verification. CI then enforces the **approved combined policy+queue 80% line target** with `python3 -S deploy/check_coverage.py`; overall line and branch results are reported, not substituted as gates. Keep the JaCoCo agent and Mockito JVM argument in both plugins. The separate CI job now builds/scans the exact app, runtime, hardened Oracle and Nginx artifacts and blocks on unresolved SD-04 Critical/High/Unknown rows. It never deploys or publishes. Workflow #32 passed both jobs; its exact identities and limits are in the current section above.

## Artifact identity

`deploy/release_manifest.py --env-file .env.qn49demo --jar target/queuenexus-0.1.0-SNAPSHOT.jar --app-image-id sha256:... --scan-reference <exact-evidence-reference> --output /protected/path/manifest.json` records Git commit and dirty state, Maven version, JAR hash, selected image refs, expected schema version and evidence reference. It refuses overwriting an existing manifest and never equates a dirty tree with a committed release. Supply the image ID and scan reference only after independent verification. Its output is an identity record, not a security approval.

See the [future Google Cloud runbook](../docs/design/GOOGLE_CLOUD_DEPLOYMENT_PLAN.md), [release gates](../docs/design/RELEASE_READINESS.md) and [security assessment](../evidence/04-test/PROMPT45_SD04_ASSESSMENT.md).

## Hardened infrastructure definitions

Permanent infrastructure definitions are available under
`deploy/images/mysql` and `deploy/images/nginx`.

The historical official image references documented above
are assessment inputs, not approved public release images.

Final CI builds and scans hardened infrastructure.
Only the separately approved exact release artifacts
should be published and deployed.

For the published hardened Oracle image, use
`ghcr.io/shailesh3007/queuenexus-mysql@sha256:<approved-digest>`
and the existing Oracle initialization overlay.

Do not reuse historical owner secrets or database volumes.
The synthetic private deployment examples remain private
verification workflows, not public deployment instructions.

See [remediation evidence](../evidence/07-ship/PROMPT52_INFRASTRUCTURE_REMEDIATION.md).

## Source-only evaluator fallback

Use an owner-reviewed clean Linux AMD64 checkout containing the operator updates. Verify that app and infrastructure inputs match PR head c1592701da1d5e1248c0e11d125e0f882598b1cd using Git diff on src, .mvn, mvnw, pom.xml, Dockerfile and deploy/images. This route uses the evaluator's own authorized upstream access. Review Oracle registry terms first. Install the [same prerequisites](#exact-ci-scanned-runnable-package--workflow-32) plus BuildKit and network access for Maven and official package sources. Keep the source tree isolated from any real secrets. On an empty daemon from the repository root run

```sh
set -eu
export COMPOSE_DISABLE_ENV_FILE=1
docker build --platform linux/amd64 --pull -t queuenexus:local-source-demo .
docker build --platform linux/amd64 --pull -t queuenexus/mysql:local-source-demo deploy/images/mysql
docker build --platform linux/amd64 --pull -t queuenexus/nginx:local-source-demo deploy/images/nginx
umask 077
test ! -e .env.qnsourcedemo
sed 's/ci-release-assessment/local-source-demo/g;s/qn52release/qnsourcedemo/g;s/18498/18595/g' .env.ci32.example > .env.qnsourcedemo
python3 -S deploy/prepare_synthetic.py .local-secrets/qnsourcedemo
demo() {
  docker compose --env-file .env.qnsourcedemo -p qnsourcedemo -f compose.production.yaml -f compose.production-keys.yaml -f compose.oracle-private.yaml "$@"
}
demo config --quiet
demo -f compose.bootstrap.yaml up -d --no-build --pull never --wait --wait-timeout 240
demo up -d --no-deps --wait --force-recreate --no-build --pull never app
demo restart ingress
curl -fsS --cacert .local-secrets/qnsourcedemo/https_certificate https://localhost:18595/actuator/health/readiness
```

Use the same synthetic platform steps above at port 18595 with qnsourcedemo credentials. Finish with `demo stop`. Explicit Oracle overlay is essential. This dedicated local procedure depends on fresh generator files, an empty project and the checked source. CI identity validation applies only to the original binary route. Upstream package drift or loss of registry access may prevent local reproduction. Stop if version assertions fail. Local builds need their own scanning and clearance. Prompt 52.9 verified Compose resolution only for this source route. For the verified offline option the owner can operate the RC privately for judges without transferring the image layers.
