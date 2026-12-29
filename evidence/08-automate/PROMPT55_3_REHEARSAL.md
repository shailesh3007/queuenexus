> Historical only. Prompt 55.3C supersedes registration and dispatch. Use only the [RC2 procedure](PROMPT55_3B_RELEASE.md).

# Stage 8 · Prompt 55.3 · owner-armed app-only verification

**Local implementation. Launch blocked.** No independent AWS inspection, SSM invocation, S3 release read, container deployment, owner acceptance or actual rollback. Owner reports that both hosts are already running. [Private readiness](../07-ship/PROMPT54_2_PRIVATE_READINESS.md) is historical pre-provisioning evidence. Retain the [owner register](../07-ship/PROMPT54_2_OWNER_REVIEW.tsv), SA-D142–155 and separate private, residual-risk and exposure approvals. [55.2](PROMPT55_2_ARTIFACT_TRANSFER.md) is evidence for a probe only.

## Boundary and source of authority

The only candidate is the **already installed, currently healthy CI32 application**, recreated once under the same verified code and app configuration. No distinct candidate or other migration chain is approved. This is deliberate: [CI32](../07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json) establishes one exact identity, and [startup](../../src/main/java/io/queuenexus/tenant/TenantSchemaStartup.java) validates a completed history but can migrate an earlier schema. No Docker load is needed. The bounded S3 download must prove byte-for-byte equivalence to that exact Docker save archive, including the single-platform config. No arbitrary archive extraction, builds, pulls, unverified imports, pruning, volume operation or database Compose call. A new application digest requires another decision and migration compatibility review. No different Java version or Flyway setting is offered.

- [Root verifier](../../deploy/ssm/qn-ci32.py) pins the reviewed release manifest by SHA-256 in installed code. Trust originates with an independent owner authenticating the original restricted CI32 run, ZIP, internal checks, app tar, Java hash, manifest and installer out of band per the [handoff](PROMPT52_8_HANDOFF.md). The merged baseline and private ZIP alone do not prove an ephemeral PR checkout SHA. No ticket, script, manifest, Compose, scanner result or trust key comes from the GitHub writer's S3 prefix. A checksum stored beside untrusted bytes is not an authenticator. Root is the approval authority. Do not delegate root, local file editing, Docker control, agent update or ticket creation to the GitHub role.
- [Existing operator](../../deploy/split/split.py) exposes its existing validated context as a helper. Original CLI keeps role actions, private env checks, keys overlay, release checks, trusted hostname smoke and separate DB recovery. [Base operator](../../deploy/ops.py) supplies env and release validation. The usual project-wide start/restart is unsuitable for this request. The new command is fixed to the web project and app only. It retains a new local reference to the exact previous image before consuming a single-use approval. Current tag, running image and manifest must agree even on recovery. No image bytes are executed from the download. Both attempts reuse the existing verified immutable image. The preserved reference must resolve to the previous ID. Drift blocks recovery instead of retagging an ambiguous release.
- Keep backups, restore test, isolated demo, memory and host gates from the [private runbook](../../docs/design/AWS_PRIVATE_CHECKLIST.md). Web and DB owners enforce exclusive maintenance: quiesce users, freeze migrations, operators, deployments, certificate renewal, timer jobs and configuration changes for the whole window. A local flock only coordinates this helper. No application change stops normal background writes. If zero incidental app writes must be guaranteed, do not arm until a separate isolated maintenance plan exists.
- Remote SQL is restricted to existing web-to-DB TLS, trusted private hostname and a read-only transaction selecting all Flyway history. A reviewed fingerprint must match 20 consecutive successful versions through V20 before mutation, during verification and before rollback. The shared schema credential already has migration rights. The script does not grant privileges, run SQL against business tables, run Flyway directly or control the DB machine. This is not a guarantee against concurrent external DDL. Preserve the reviewed history and schema freeze. The private CA and application config must refer to the same database.
- [Nginx proxy](../../deploy/nginx/snippets/queuenexus-proxy.conf) uses a static service name. Docker DNS changes alone need not update the worker's existing address. Compare app bridge IPs. Only on a change run nginx -t and graceful nginx -s reload against the captured ingress ID. Require independent authorization for that conditional reload before arming. Keep the same ingress image, container, start time, mounted config and TLS. No restart. No reload if the IP stays put. Existing readiness includes db. Smoke also checks trusted platform login and unknown tenant status. An IP change with failed config test means failure.
- Rejection before recreation returns 20. Exit 0 requires healthy app, exact identity, Compose hash, trusted smoke, V20, unchanged secrets and proxy and no detected restarts or OOM. After failure repeat safety checks and recreate only app once with the retained identity. Exit 30 means recovery verified but deployment failed. Exit 40 means unproven recovery or unsafe drift, including ambiguous mutation timeout. All nonzero outcomes fail the job. Agent cancellation, timeout, terminal disconnect, process loss or missing final status are unproven. Do not rearm, automatically resend or clear state. Keep private access restricted, stop unrelated automation and ask owner for isolated recovery using the [recovery contract](../../deploy/README.md). Inspect consumed marker, exact running IDs, schema, resources and private health. Never use an automatic database rollback. Timeouts and abrupt termination may leave partial state. Preserve the rollback anchor indefinitely pending explicit review.

## Frozen release values

The approved operator hard-codes the manifest pin `6c66b3eebc1b6d9e158b31256fec6e3fefe18a880b66ef682b5728c046cef053`. The independent app.tar SHA-256 is `9f0de292c992e2b4aea1df90acb4bc1cdb48a5ac34f66cee9da5ae7330c4cf90`. The image tag is `queuenexus:ci-release-assessment`, and the single-platform Linux AMD64 config is `sha256:879d39e159668e6ec34573e4b6b4297b5abc26337dd04a59341d6dfa31da1da4`. Keep the separately recorded Docker ID from that same manifest. Neither a matching name nor a different release from main suffices. The trust boundary includes all local files and keys, Compose version, approved JAR and template hashes. Operator root must verify the reviewed operator revision before installing. GitHub cannot issue an approval, select the version, or write those paths. Verify exact installed script SHA-256 directly against the reviewed index. Only the manifest is pinned inside the verifier.

## Before installation · currently blocked

The owner confirmed agent connectivity only. This workspace has no qn-app agent inventory. Require Linux [SSM Agent at least 3.3.2746.0](https://docs.aws.amazon.com/systems-manager/latest/userguide/documents-schemas-features.html) for ENV_VAR. Older agents ignore it. Never use direct template substitution as fallback. Owner on qn-app verifies the running executable via the actual service PID, not the AWS CLI version. Match with Managed nodes → qn-app → agent version, OS Linux and Online. Stop for an unavailable, lower or mismatched version. No remote discovery or version upgrade was executed.

```bash
set -euo pipefail
agent_pid=$(pgrep -xo amazon-ssm-agent)
agent_bin=$(sudo readlink -e "/proc/$agent_pid/exe")
agent_version=$(sudo "$agent_bin" -version | grep -Eo '[0-9]+(\.[0-9]+){3}' | head -1)
test -n "$agent_version"
dpkg --compare-versions "$agent_version" ge 3.3.2746.0
printf 'Agent %s meets the version floor\n' "$agent_version"
```

Other gates: ensure correct account, region, instance, instance profile and project. Compare web and DB IPs to owner inventory. Verify trusted local Docker API, no competing project or active bootstrap, known healthy exact images including retained app tag, unmodified CI32 split layout, root ownership, no remote daemon or registry. Require working /usr/local/bin/aws v2 via IMDSv2, /usr/bin/mysql supporting --ssl-mode=VERIFY_IDENTITY and no local credential defaults, docker compose config --hash app matching the live label, GNU curl trusted system CA and Python 3.12. Confirm bounded disk and memory, trusted UTC and an owner maintenance window. A private CA not in host trust is a blocker. Never disable verification. No access to another project.

## Exact proposed installation · instructions only

After explicit review and approval, use the owner's authenticated private channel. Owner workstation in reviewed checkout. Require clean reviewed source, no executable files from an Actions artifact. Select the full reviewed revision, transfer only these files and independently compare SHA256SUMS digest over a second trusted channel.

```bash
set -euo pipefail
umask 077
rev=$(git rev-parse HEAD)
git diff --quiet
git diff --cached --quiet
bundle=$(mktemp -d)
git archive "$rev" deploy/ssm/qn-ci32.py deploy/split/split.py deploy/security_gate.py | tar -xf - -C "$bundle"
(cd "$bundle" && sha256sum deploy/ssm/qn-ci32.py deploy/split/split.py deploy/security_gate.py >SHA256SUMS)
sha256sum "$bundle/SHA256SUMS"
ssh qn-app 'umask 077; mkdir -m700 ~/qn-stage553'
scp -pr "$bundle/." qn-app:qn-stage553/
```

On qn-app only, before granting SendCommand, verify the displayed index fingerprint and all existing operator files against the reviewed checkout. Require no other writer to the tree, including any group/ACL, operator import path, Python bytecode, Docker config, Compose plugin, daemon, settings or bootstrap mounts. Protect parents too. Do not blindly change owner-managed file modes, touch secrets or replace an unreviewed file. The following assumes first installation only, no existing ticket or script, /opt/qn root-owned as in 54.2, encrypted dedicated storage and the original non-bootstrap keys overlay. Stop on differences and preserve the prior operator for reversion. Files already present must be byte-identical except for the reviewed context extraction.

```bash
sudo -i
set -euo pipefail
umask 077
cd /home/ubuntu/qn-stage553
sha256sum SHA256SUMS
# Compare with the separate trusted fingerprint before continuing
sha256sum -c SHA256SUMS
test ! -e /var/lib/qn-ci32
test ! -e /usr/local/sbin/qn-ci32.py
install -d -m 0700 /var/lib/qn-ci32
install -m 0600 /opt/qn/deploy/split/split.py /var/lib/qn-ci32/prior-operator.py
install -o root -g root -m 0644 deploy/security_gate.py /opt/qn/deploy/security_gate.py
install -o root -g root -m 0644 deploy/split/split.py /opt/qn/deploy/split/split.py
install -o root -g root -m 0600 deploy/ssm/qn-ci32.py /usr/local/sbin/qn-ci32.py
cd /opt/qn
python3 -ISB deploy/split/split.py web qn54demoweb validate
python3 -ISB deploy/split/split.py web qn54demoweb smoke
```

The document runs the 0600 file through an isolated interpreter. Do not execute the verifier as a diagnostic. Review the primary root-controlled directory, volume, SAN, clock, bootstrap state and limits before issuing an authorization. No ticket in source control. Restore previous operator only under a separate owner operation with all command grants suspended and no active command.

Do not place production application data in the stage directory. The role settings directory and every source must still pass the existing Linux access rules. Keep /opt/qn and operator parents root-controlled. All directly enumerated role inputs must be regular, single-purpose 0600 files with approved service UID read access. The gate helper and complete deploy/nginx, deploy/split and key overlays need a reviewed, non-symlink path. No writable code or unattended edits during the window. Verify the image archive is under 256 MiB, available staging and Docker filesystems stay above both 3 GiB and 25%, free inode checks pass, /var/lib/docker is the actual Docker root and MemAvailable exceeds the scripted minimum. Capacity on EC2 has not been checked here.

## Private inputs · never supplied by GitHub

1. Owner privately obtains the reviewed CI32 app.tar from verified ZIP custody. Independently compute stat -c %s and sha256sum against the pinned manifest. Owner alone uploads a single-part SSE-S3 object at releases/ci32/app.tar with expected bucket owner, HTTPS, SHA256 checksum and conditional creation. Record the actual returned VersionId privately. No such upload is reported. Do not reuse the 55.2 probe, multipart transfer or mutable latest. The instance needs versioned read only. If the existing deploy role can overwrite versions, that is not release authorization. A competing writer can deny availability but cannot select a new trusted digest or authorize a version.
2. On trusted owner equipment refresh both pinned scanner DBs, recheck exact app/runtime/mysql/nginx tars against manifest and runtime baseline, and run unchanged [gate](../../deploy/security_gate.py) with a **new** output file. Require zero exit independently before taking summary.json. The gate writes a summary even when blocked. Compare all row IDs with [pending review](../07-ship/PROMPT54_2_OWNER_REVIEW.tsv) and obtain individual dispositions and authorized rehearsal scope first. Do not reuse 54.2 beyond freshness. Require gate timestamps within 24 h, DB next updates covering the authorization and no blockers. Preserve the raw reports privately. No automatic acceptance.
3. Owner independently validates current V20 history against reviewed CI32 migration checksums and verifies a separate recoverable encrypted backup and matching key sets. Use a trusted MySQL 8 client via existing app host and authorized secret injection, no password on argv. Capture canonical rows privately with the same flags, connection, read-only statement and ordering as Host.schema below. The ticket's history hash must come from independently verified records, not an automatic hash of whatever happens to be live. Check all versions, success, scripts and checksums. Abort if Flyway ranks, JDBC DNS, client output or TLS cannot be verified.
4. Owner supplies root-only /var/lib/qn-ci32/summary.json, db-ca.pem (DB trust anchor only), backup.receipt and review.receipt via authenticated private transfer. The latter two are nonempty protected records for this exact version, image, project and window. Backup record contains recovery reference, date and restore proof. Review record contains reviewed provenance, approved V20 hash, ticket scope, exact security and risk dispositions, freeze, private rollback and nginx approval and reviewer identity. Their hashes are checked, not a machine interpretation of the review. The trust anchor is independently authenticated root placement plus the compiled manifest fingerprint. It is not a signature provided by an S3 writer. These files must never be provisioned by the deployment role.
5. Only after a separate go decision, as root under a reviewed freeze, prepare the following. Supply actual operator-verified single-version ID and size by prompt. Keep terminal records private. The app archive hash and config digest are fixed inside the approved manifest. Docker images must already be installed. No artifact load occurs. An invalid, missing or consumed authorization stops the rehearsal.

```bash
set -euo pipefail
umask 077
cd /var/lib/qn-ci32
test ! -e consumed.json
test ! -e armed.json
for f in db-ca.pem summary.json backup.receipt review.receipt; do
  test -s "$f" && test ! -L "$f" || exit 1
  chown root:root "$f"
  chmod 0600 "$f"
done
read -rp 'Reviewed app.tar VersionId: ' ver
read -rp 'Verified CI32 archive bytes: ' bytes
read -rp 'Independent Flyway TSV SHA256: ' history
python3 -ISB - "$ver" "$bytes" "$history" <<'PY'
import hashlib,json,sys,time
from pathlib import Path
def digest(name):
    return hashlib.sha256(Path(name).read_bytes()).hexdigest()
now=int(time.time())
ticket=dict(bucket='queuenexus-release-artifacts-mumbai', key='releases/ci32/app.tar',
            project='qn54demoweb',version=sys.argv[1],bytes=int(sys.argv[2]),
            issued=now,expires=now+1800,approved=True,history_sha256=sys.argv[3],
            summary_sha256=digest('summary.json'),backup_sha256=digest('backup.receipt'),
            review_sha256=digest('review.receipt'))
with open('armed.json','x') as out:
    json.dump(ticket,out)
PY
```

There must be at least ten minutes remaining at activation. Keep this approval one-use. On rejection disarm immediately by moving armed.json into a root-only incident directory outside the active path. After consumption do not reset or replay. A later window requires a distinct review. An authorized sender could trigger the owner-armed window independently of GitHub if the same role is available elsewhere.

## IAM and owner registration after separate review

The [document](../../deploy/ssm/command.json) has one fixed enum, no shell text supplied by GitHub, no URL, path, tag, version, Compose flags or targets as input. Agent 3.3.2746.0 or newer is mandatory for [environment interpolation](https://docs.aws.amazon.com/systems-manager/latest/userguide/documents-schemas-features.html). The command fails without the environment value and never uses legacy substitution. Agent deadline 900 seconds, operator watchdog 840 seconds, child deadlines and status-only output. Do not enable shell tracing, external output buckets, CloudWatch forwarding or debug. A watchdog interruption requires manual investigation.

The [incremental role policy](../../deploy/ssm/github-policy.json) authorizes only SendCommand on the exact regional private document and application instance. [AWS action reference](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awssystemsmanager.html) provides no resource type for GetCommandInvocation. Its region-limited wildcard can read other known command IDs and results in that region. This is not a per-command confidentiality boundary. No list, cancellation, PassRole, IAM editing, DB instance, AWS-RunShellScript, session or document-edit grant. No new S3 rights for GitHub. No ListBucket, S3 writes or SSM permission expansion for EC2. Review both callers' inline, attached and inherited policies, permission boundaries, SCPs, environment reviewers, exact OIDC conditions, bucket policy, key access, instance profile, agent connectivity and access to other command output. An Allow here does not narrow another grant. Remove or isolate broader access before attaching. Do not assume previous S3 evidence proves policy exclusivity. Keep other workflows from using the same environment without review.

**Offline proposed commands, not executed.** In the reviewed repository using authorized owner administration only, region ap-south-1. Require the owner account and explicit change approval. Require a new name, immutable published version 1 and no broader effective grants. If the name exists, stop and review its complete version history. Document permission is by ARN, not the hash of a particular version. Pin both in every dispatch. Do not share the document. Never grant update rights to the sender.

```bash
set -euo pipefail
region=ap-south-1
doc=QueueNexus-Private-App-CI32
test "$(aws sts get-caller-identity --query Account --output text)" = 889286808064
aws ssm create-document --region "$region" --name "$doc" --document-type Command --document-format JSON --content file://deploy/ssm/command.json --query 'DocumentDescription.[Name,DocumentVersion,Status]' --output text
aws ssm describe-document --region "$region" --name "$doc" --document-version 1 --query 'Document.[Name,DocumentVersion,Status,HashType,Hash]' --output text
```

Require Active and Sha256. Independently retrieve and compare content with the reviewed JSON before attaching (owner only). Confirm trust subject, branch, exact GitHub role name and correct instance above. Only after owner policy review:

```bash
set -euo pipefail
aws ssm get-document --region ap-south-1 --name QueueNexus-Private-App-CI32 --document-version 1 --document-format JSON --query Content --output text | python3 -S -c 'import json,sys; assert json.load(sys.stdin)==json.load(open("deploy/ssm/command.json"))'
aws iam put-role-policy --role-name QueueNexus-GitHub-Deploy-Role --policy-name QueueNexus-Only-Private-App-CI32 --policy-document file://deploy/ssm/github-policy.json
```

This last IAM command is an owner action, not a grant to GitHub. First verify the inline policy name is unused to avoid overwriting anything. No automatic dispatch workflow added. A future separate protected main job must use the earlier SHA-pinned credentials, manual aws-private approval, exact STS session, exact reviewed document hash and a single hard-coded instance. Do not assume a branch workflow condition alone protects SendCommand. Review-only command contract after separate authorization:

```bash
set -euo pipefail
: "${REVIEWED_DOCUMENT_SHA256:?owner verified version 1 SHA256 required}"
[[ $REVIEWED_DOCUMENT_SHA256 =~ ^[0-9a-f]{64}$ ]]
id=$(aws ssm send-command --region ap-south-1 --document-name QueueNexus-Private-App-CI32 --document-version 1 --document-hash "$REVIEWED_DOCUMENT_SHA256" --document-hash-type Sha256 --instance-ids i-09b37246d73d250de --parameters 'Release=ci32-rehearsal' --timeout-seconds 60 --max-concurrency 1 --max-errors 0 --query Command.CommandId --output text)
aws ssm get-command-invocation --region ap-south-1 --command-id "$id" --instance-id i-09b37246d73d250de --query '[Status,ResponseCode]' --output text
```

Delivery timeout differs from execution timeout. Poll the same ID with bounded backoff for eventual consistency. Do not issue another send. Require Success with response 0 and independent owner health review. Status 20 means preflight rejected, 30 means failed activation and verified rollback, 40 means rollback unsafe or failed. For any timeout, mixed response, process interruption or absent terminal status, freeze and reconcile manually. Never use project-wide restart or recovery commands against the live database. Capture only approved run/attempt, main SHA, approval, command ID, reviewed version, immutable identities, timestamps, final status and redacted result.


## Schema fingerprint and status reference

Only after private approval, use this **read-only** owner check with the trusted database DNS hostname defined in settings, not its IP. Run as root, no command tracing or environment capture. Validate that the same internal DNS name resolves on the host to the approved private DB ENI. The container extra_hosts entry does not configure the Ubuntu resolver. Validate an independent schema record before using this fingerprint. No SSM free text.

```bash
set -euo pipefail
cd /opt/qn
umask 077
dir=.local-secrets/qn54demoweb
dns=$(sed -n 's/^DB_NAME=//p' "$dir/settings")
[[ $dns =~ ^[a-z0-9.-]+$ ]]
getent ahostsv4 "$dns" | awk '{print $1}' | sort -u | grep -Fxq 10.20.2.155
MYSQL_PWD="$(cat "$dir/mysql_db_password")" /usr/bin/mysql --no-defaults --protocol=TCP --ssl-mode=VERIFY_IDENTITY --ssl-ca=/var/lib/qn-ci32/db-ca.pem --connect-timeout=5 --host="$dns" --user=qn_app --database=queuenexus --batch --skip-column-names --execute='START TRANSACTION READ ONLY; SELECT version,success,script,checksum FROM flyway_schema_history ORDER BY installed_rank; ROLLBACK;' | sha256sum
```

## Prompt 55.3 local evidence

The owner confirmed [Prompt 55.1](PROMPT55_1_OIDC_VERIFICATION.md) and the Prompt 55.2 result above. Codex reviewed AGENTS, the Stage 7 and 8 handoff, CI workflow and manifest, host worksheet, root operator, Compose and security policy. Offline Python standard-library mocks exercise execution plans and failures only. Run from a clean reviewed checkout:

```bash
python3 -BS deploy/ssm/test_rehearsal.py
python3 -S deploy/validate_docs.py
git diff --check
```

No deployment-time logs in Git. Tests made no STS, S3, SSM, Docker or MySQL call. No new GitHub workflow, deployment permission or scan clearance.

**Actual verification results:** 14 focused offline test methods passed. They include fixed document shape, invalid parameter rejection without reaching the root helper, exact policy resources, ticket paths and expiry, wrong role, version, digest, size, encryption, platform and architecture, missing and stale findings, SD-04 severity failures, inadequate disk, competing lock, V20 drift, preflight hold, successful recreation, health failure, rollback success and failure, refusal of an ambiguous operation and conditional proxy refresh. The mocks exercise state transitions, not real Docker rollback or SSM interpolation. A direct compatibility check against the protected historical 54.2 summary initially exposed Python 3.10 nanosecond timestamp handling. After correction the same report matched the exact manifest at the original assessment time and was rejected as stale at local review time. No findings were changed. Nine Bash blocks parsed without executing installation or AWS steps. Split CLI help, local Markdown validation and whitespace review passed. No cloud evidence exists for 55.3.

[Prompt 55.3B](PROMPT55_3B_RELEASE.md) records the later owner-observed agent version, RC1 security summary, two-release workflow, installation and recovery procedure. The original same-image results above remain historical.
