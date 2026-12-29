> Simplified RC2 path supersedes the two dispatches and manual ticket below. Use one protected main dispatch without inputs. Required reviewers, original CI run/commit, manifest SHA and document SHA remain mandatory. Leave QN_RC2_VERSION unset for first conditional upload, or pin a previously verified version for reuse. The runner verifies the original CI package before staging and passes the checksum-verified VersionId directly to SSM. No workstation artifact transfer.
>
> Install the reviewed helper and corrected verifier once using section 3. Keep the independent root evidence files and replace the old free-text review.receipt with a private JSON review containing approved (true), mode (deploy, drill or return), issued and expires (UTC epoch seconds), manifest_sha256, history_sha256, backup_sha256, summary_sha256 and rc2_summary_sha256. Bind only reviewed evidence and retain the signed review separately. No armed.json. The locked helper creates its own bounded in-memory authorization and exclusive consumed.json before activation. A consumed or ambiguous operation requires independent reconciliation before another approval. No permission change. The existing regional polling scope and shared role limitations still apply.

# Stage 8 · RC1 to RC2 private deployment

**Implemented and tested offline. Live transition and rollback are outstanding.** The owner selected Option B for two schema-compatible application releases. RC1 is the exact [CI32 release](../07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json). RC2 still needs its exact successful CI package and independent owner authorization. Before 55.3C the application inputs matched the recorded CI32 PR head. That head identifies source provenance; the historical ephemeral checkout SHA is unknown.

The [55.3 rehearsal](PROMPT55_3_REHEARSAL.md) is historical. Its registration instructions are superseded below. [55.2](PROMPT55_2_ARTIFACT_TRANSFER.md) established the probe transfer. Neither was an RC2 deployment.

## Evidence and freshness

Owner observed active SSM Agent 3.3.4793.0 (minimum 3.3.2746.0), 14 GB root, 4.3 GB used, 9.3 GB available, 32% utilized, 1905 MB RAM, 1030 MB available and no swap. This resolves the reported agent-version blocker. Capacity, agent connectivity and the health of both hosts require a new observation at execution.

Codex found the exact requested protected file at `.local-secrets/private54.SIbn0BdQ/sd04-refresh/artifacts/summary.json`. SHA-256 `f7d309efe100599953160a97066485a9d4866794ac756c279755969b2f96abd4`. The earlier `.local-secrets/qn542/audit/summary.json` has a different digest and expired earlier. The requested Trivy 0.77.0 report identifies the four CI32 configs, zero Critical/High/Unknown, 87 Medium and 24 Low each for app and runtime, and zero findings for MySQL and Nginx. OS DB updated Dec 28 19:13:12 UTC, next update Dec 29 19:13:12 UTC. Java DB updated Dec 28 01:05:27 UTC, next update Dec 31 01:05:27 UTC. The host gate accepted that report for a 30-minute window starting Dec 29 17:42:46 UTC and rejected a window extending beyond the OS deadline. No scan was rerun. The intended 3–4 hour owner window can cross expiry. Recheck actual UTC and both release sets at arming.

## What can change

The owner-approved RC2 is a small accessibility correction on private visit tracking. Associate the existing cancellation-consequences paragraph with the confirmation checkbox using an ID and `aria-describedby`. Test the accessible description, keyboard confirmation and unchanged cancel/back behavior with a synthetic visit. 55.3C implemented exactly this change and pinned its template bytes.

The [archive verifier](../../deploy/ssm/rc2_artifact.py) checks the exact saved image, Linux AMD64 metadata, unchanged container configuration and RC1 runtime layer chain. It inspects the final application layer and hashes uncompressed JAR entries. All entries outside `templates/tracking.html` must match the exact RC1 inventory, including the twenty V1–V20 migrations, compiled authorization code, configuration and libraries. The template must actually differ and match the independently reviewed candidate commit. This is deliberately scoped to the proposed change. If another application change is selected, review its compatibility contract first. CI nondeterminism that changes protected entries also stops promotion. Rebuilding unchanged source solely for a different digest is insufficient.

The [root verifier](../../deploy/ssm/qn-ci32.py) requires root-only manifest and one-use ticket, exact versioned S3 bytes, both fresh scanner summaries, V20 fingerprint, retained backup and owner review receipts. The document's version parameter is only an equality check on the local ticket. GitHub cannot supply the approval, mode, digest, script, path or target. The Docker import copy changes only outer tag metadata to `queuenexus:approved-rc2`, keeping exact approved blobs and the root descriptor digest. The original CI archive and CI32 tag stay intact. Only the app is recreated, using no build, pull or dependencies. Activation checks the selected image and Compose hash. [Normal split starts](../../deploy/split/split.py) select RC2 only after the root verifier publishes its approved manifest fingerprint following health checks.

The verifier tracks the same healthy ingress container, start time and mounted configuration bytes, secret-file snapshots, DB UUID/hostname/version, uptime continuity and V20 fingerprint. If the app bridge address changes, the static Nginx upstream requires a config test and graceful reload in the existing container. Health checks include trusted HTTPS readiness, platform login, tenant-negative route, identity and stability. qn-app has no Docker access to qn-db. The DB owner independently compares the actual DB container ID, start time, image and volume before and after. Keep the maintenance freeze and existing private topology throughout.

## 1. Select and package a real candidate

Owner actions below require the applicable approvals. Use the reviewed tooling revision on a trusted private workstation. Review its complete source diff, confirm ordinary PR checks, then select the subsequent **push to main** workflow run for that commit. [Existing CI](../../.github/workflows/s00-ci.yml) runs Java/MySQL verification, coverage, and builds, scans and packages the images. Use its immutable artifact ID and ZIP digest; replacing CI with a local build breaks the chain. Review changes to the CI and operator code separately. Proceed only if the applicable tests, exact-artifact SD-04 job and template acceptance pass.

```bash
set -euo pipefail
umask 077
: "${CI_RUN:?exact push run ID}" "${CI_COMMIT:?reviewed full main checkout SHA}"
work=$(mktemp -d)
python3 -ISB deploy/ssm/rc2_package.py "$CI_RUN" "$CI_COMMIT" "$work/candidate"
sha256sum "$work/candidate/rc2.json" "$work/candidate/app.tar"
```

Use an authenticated owner GitHub CLI. The [packager](../../deploy/ssm/rc2_package.py) accepts only the repository's first run attempt, expected workflow, successful verify and release-security jobs, exact commit and nonexpired release ZIP. It checks API provenance, ZIP hash, inner app hash, size, scan config, image identity and packaged template. Authenticate and review the resulting `rc2.json` independently on the owner workstation. Retain the run URL, ZIP, exact manifest and template test evidence privately. No candidate values are prefilled.

## 2. Refresh the exact deployment security sets

On the trusted assessment workstation, use the approved scanner container and verified RC1 archives in protected custody. Include the deployed CI32 MySQL and Nginx even if the candidate CI job built distinct infrastructure. `RC1` below names an absolute directory with the four independently verified tar archives. `RC2` names the verified candidate directory above. Both release sets must cover the whole ticket. Use an empty private scan directory and fresh DBs. Keep Docker access on this workstation separate from owner deployment hosts.

```bash
set -euo pipefail
umask 077
: "${RC1:?verified CI32 archive directory}" "${RC2:?verified RC2 package directory}"
scan=$(mktemp -d)
scanner=ghcr.io/aquasecurity/trivy@sha256:6c905f47039ccead7e05e9c452b9a880e02d5a410d7eb6b70fa71fd9f7f54a36
mkdir -m700 "$scan/cache" "$scan/rc1" "$scan/rc2"
trivy=(docker run --rm --user "$(id -u):$(id -g)" -v "$scan:/scan" "$scanner" image --cache-dir /scan/cache)
"${trivy[@]}" --download-db-only
"${trivy[@]}" --download-java-db-only
for set in rc1 rc2; do
  for name in app runtime mysql nginx; do
    source="$RC1/$name.tar"
    if [[ $set == rc2 && $name == app ]]; then source="$RC2/app.tar"; fi
    cp --reflink=auto "$source" "$scan/$set/$name.tar"
    if [[ $set == rc2 && $name != app ]]; then
      cmp --silent "$scan/rc1/$name.tar" "$scan/rc2/$name.tar"
      cp "$scan/rc1/$name.json" "$scan/rc2/$name.json"
    else
      "${trivy[@]}" --offline-scan --skip-db-update --skip-java-db-update --scanners vuln \
        --format json --input "/scan/$set/$name.tar" --output "/scan/$set/$name.json"
    fi
  done
  cp "$scan/cache/db/metadata.json" "$scan/$set/db-metadata.json"
  cp "$scan/cache/java-db/metadata.json" "$scan/$set/java-db-metadata.json"
  python3 -ISB deploy/security_gate.py --scan-dir "$scan/$set" --summary "$scan/$set/summary.json"
done
sha256sum "$scan/"{rc1,rc2}/summary.json
```

Check both gate exit codes and compare the four config digests with the CI32 manifest and approved RC2 record. Preserve raw evidence privately. A written summary by itself does not prove gate success. Review actual Medium/Low rows and obtain applicable individual dispositions; the [54.2 record](../07-ship/PROMPT54_2_PRIVATE_READINESS.md) documents the earlier review. Never extend timestamps or use an expired set to recover an unapproved release.

## 3. Install the reviewed root helper

Follow the [55.3 operator prerequisites and schema-fingerprint procedure](PROMPT55_3_REHEARSAL.md), including authenticated private transfer, root-controlled operator tree, unused activation state, independently verified current V20 and recoverable backup. No sender has root, Docker, document edit or ticket-write access. Confirm the split configuration is the running non-bootstrap configuration, verify the actual database volume and image on qn-db, and freeze changes. Example read-only DB-owner capture before and after the window:

```bash
sudo docker inspect --type container --format '{{.Id}} {{.Image}} {{.State.StartedAt}} {{range .Mounts}}{{if eq .Destination "/var/lib/mysql"}}{{.Type}} {{.Name}} {{.Source}}{{end}}{{end}}' qn54demodb-mysql-1
```

Use a reviewed, committed operator revision for the installation bundle. Local untracked code is not included by Git. Owner review/merge and independent transfer authentication are prerequisites.

```bash
set -euo pipefail
umask 077
: "${OP_REV:?reviewed operator commit}"
bundle=$(mktemp -d)
files=(deploy/ssm/qn-ci32.py deploy/ssm/rc2_artifact.py deploy/split/split.py deploy/security_gate.py)
git archive "$OP_REV" "${files[@]}" | tar -x -C "$bundle"
(cd "$bundle" && sha256sum "${files[@]}" > SHA256SUMS)
sha256sum "$bundle/SHA256SUMS"
ssh qn-app 'umask 077; mkdir -m700 ~/qn-stage553b'
scp -pr "$bundle/." qn-app:qn-stage553b/
```

As root on qn-app only, before registering sender permissions or arming. Verify the digest over a second authenticated channel. Inspect current installer targets and save prior versions. Require trusted root-owned parents, no unexpected ACLs, symlinks, pending ticket, active command or previous active RC2. Use the authorized host account's home path.

```bash
set -euo pipefail
umask 077
state=/var/lib/qn-ci32
install -d -o root -g root -m0700 "$state"
for f in armed.json consumed.json active-rc2.json transition-pending; do test ! -e "$state/$f"; done
saved=$(mktemp -d "$state/install.XXXXXXXX")
mkdir -m700 "$saved/source"
cp -r --no-dereference /home/ubuntu/qn-stage553b/. "$saved/source/"
cd "$saved/source"
test -z "$(find . ! -type d ! -type f -print -quit)"
read -rp 'Independently verified SHA256SUMS digest: ' pin
[[ $pin =~ ^[0-9a-f]{64}$ ]]
printf '%s  SHA256SUMS\n' "$pin" | sha256sum -c -
sha256sum -c SHA256SUMS
for f in /usr/local/sbin/qn-ci32.py /usr/local/sbin/rc2_artifact.py /opt/qn/deploy/split/split.py /opt/qn/deploy/security_gate.py; do
  if [[ -e $f ]]; then cp --preserve=all "$f" "$saved/$(basename "$f").before"; fi
done
for f in qn-ci32.py rc2_artifact.py; do install -o root -g root -m0600 "deploy/ssm/$f" "/usr/local/sbin/$f"; done
for f in deploy/split/split.py deploy/security_gate.py; do install -o root -g root -m0644 "$f" "/opt/qn/$f"; done
cd /opt/qn
python3 -ISB deploy/split/split.py web qn54demoweb validate
python3 -ISB deploy/split/split.py web qn54demoweb smoke
```

## 4. Register and constrain the sender

Register only command-rc2.json under a new, single-version name. The earlier command.json is a historical test fixture. Never register it or grant its ARN. Stop if the new name exists or any other runnable version or broad SendCommand grant remains. Review effective policies across all workflows sharing this role, bucket, boundaries and instance profile. GetCommandInvocation is regional wildcard and may expose unrelated output. Keep raw output private. Owner administration only after separate approval.

```bash
set -euo pipefail
export AWS_REGION=ap-south-1
doc=QueueNexus-Private-App-RC2
test "$(aws sts get-caller-identity --query Account --output text)" = 889286808064
aws ssm create-document --name "$doc" --document-type Command --document-format JSON --content file://deploy/ssm/command-rc2.json --query 'DocumentDescription.DocumentVersion' --output text | grep -Fx 1
```

After v1 is Active, compare content, status and AWS hash before granting invocation. Review cumulative grants, boundaries and environment rules. Use `aws iam put-role-policy --role-name QueueNexus-GitHub-Deploy-Role --policy-name QueueNexus-Only-RC2 --policy-document file://deploy/ssm/github-policy.json` for the [document/instance policy](../../deploy/ssm/github-policy.json) only if separately authorized and absent. An existing matching policy needs no update. Effective S3 permissions must include GitHub PutObject and GetObjectVersion for the one key `arn:aws:s3:::queuenexus-release-artifacts-mumbai/releases/rc2/app.tar`, plus EC2 GetObjectVersion for it. If the probe grant excluded this key, stop for an owner IAM decision. Keep object deletion, other SSM documents/targets, DB access and policy editing outside the sender role. AWS authorizes SendCommand at document ARN scope; retain independent root gating for every version. [AWS update-document](https://docs.aws.amazon.com/cli/latest/reference/ssm/update-document.html) and [send-command](https://docs.aws.amazon.com/cli/latest/reference/ssm/send-command.html).

```bash
set -euo pipefail
export AWS_REGION=ap-south-1
doc=QueueNexus-Private-App-RC2
aws ssm get-document --name "$doc" --document-version 1 --document-format JSON --query Content --output text |
  python3 -IS -c 'import json,sys; assert json.load(sys.stdin)==json.load(open("deploy/ssm/command-rc2.json"))'
aws ssm describe-document --name "$doc" --document-version 1 --query 'Document.[Status,HashType,Hash,DocumentVersion]' --output text
```

## 5. Stage, arm, deploy and recover

In GitHub Settings → Environments → aws-private, keep required manual reviewers and main-only policy. Set `QN_RC2_COMMIT`, `QN_RC2_CI_RUN`, `QN_RC2_MANIFEST_SHA256` from the independently reviewed package and `QN_RC2_DOCUMENT_SHA256` from the verified AWS v1 description (Active, Sha256). Use the [protected manual workflow](../../.github/workflows/s08-app-release.yml) on reviewed main. Each phase revalidates the original unexpired CI artifact. Allow time before its seven-day retention ends. [GitHub artifact API](https://docs.github.com/en/rest/actions/artifacts).

```bash
gh workflow run s08-app-release.yml --repo shailesh3007/queuenexus --ref main -f phase=stage
```

Approve this job in aws-private. Require successful conditional single-part PUT, exact-version HEAD, checksum, encryption, byte count and expected STS identity. Save VersionId and set `QN_RC2_VERSION` to it. An existing object causes conditional staging to stop. After an uncertain upload, reconcile independent version/provenance before using invoke; do not overwrite or delete the object.

Transfer the independently authenticated manifest, RC1 and RC2 summaries, private CA, backup/restore proof and review receipts to owner-only staging on qn-app. Compare all digests with independent records. Arm only under a private synthetic maintenance freeze with explicit approval for the precise mode, conditional Nginx reload, downtime and recovery. Never send those files through SSM or use a ticket created by the GitHub role. As root, `INPUT` is the independently verified root-owned private staging directory. Install receipts fresh for each window. Preserve prior consumed tickets and receipts in a root-only history directory after reviewing their terminal result; never reuse or restore an old ticket. Keep active-rc2.json and its exact rc2.json in place during a return. Do not replace the manifest on an active RC2.

```bash
set -euo pipefail
umask 077
cd /var/lib/qn-ci32
: "${INPUT:?root-owned independently authenticated input directory}"
for f in armed.json consumed.json transition-pending; do test ! -e "$f"; done
for f in rc2.json summary.json rc2-summary.json db-ca.pem backup.receipt review.receipt; do
  test -s "$INPUT/$f"
  test ! -L "$INPUT/$f"
  if [[ $f == rc2.json && -e rc2.json ]]; then cmp "$INPUT/$f" rc2.json; else install -o root -g root -m0600 "$INPUT/$f" "$f"; fi
done
read -rp 'Approved mode (drill/deploy/return): ' mode
read -rp 'Exact staged VersionId: ' version
read -rp 'Independently verified V20 history TSV digest: ' history
read -rp 'Owner workstation rc2.json digest: ' manifest
python3 -ISB - "$mode" "$version" "$history" "$manifest" <<'PY'
import hashlib,json,os,re,sys,time
from pathlib import Path
mode,version,history,pin=sys.argv[1:]
def digest(path): return hashlib.sha256(Path(path).read_bytes()).hexdigest()
assert mode in ('drill','deploy','return') and bool(Path('active-rc2.json').exists())==(mode=='return')
assert re.fullmatch('[A-Za-z0-9._~+/=-]{1,1024}',version) and version.lower()!='null'
assert pin==digest('rc2.json') and re.fullmatch('[0-9a-f]{64}',history)
now=int(time.time())
ticket=dict(bucket='queuenexus-release-artifacts-mumbai',key='releases/rc2/app.tar',
            project='qn54demoweb',bytes=json.loads(Path('rc2.json').read_bytes())['bytes'],
            approved=True,mode=mode,version=version,issued=now,expires=now+1800,
            history_sha256=history,manifest_sha256=pin,summary_sha256=digest('summary.json'),
            rc2_summary_sha256=digest('rc2-summary.json'),backup_sha256=digest('backup.receipt'),
            review_sha256=digest('review.receipt'))
with open('ticket.ready','x') as f:
    json.dump(ticket,f)
    f.flush()
    os.fsync(f.fileno())
os.link('ticket.ready','armed.json')
os.unlink('ticket.ready')
PY
```

```bash
gh workflow run s08-app-release.yml --repo shailesh3007/queuenexus --ref main -f phase=invoke
```

Approve the exact workflow SHA, version and window. The [sender](../../deploy/ssm/rc2_dispatch.py) polls one command ID for at most 990 seconds, with a 900-second agent deadline and 840-second worker watchdog. It accepts Success, response 0 and the exact success marker on the intended instance. No automatic resend.

|Owner ticket|Expected result|Owner evidence|
|---|---|---|
|drill, from healthy RC1|RC2 passes real image/health checks, then a local synthetic acceptance rejection exercises return to RC1. SSM fails with 30 if recovery passes.|Require the explicit “Owner drill reached healthy RC2 and verified recovery to RC1” line, recovered exact RC1, unchanged DB and ingress. Code 30 alone can also indicate recovery after an ordinary deployment failure. No fault is injected into SQL, TLS, auth or health endpoints.|
|deploy, freshly armed from healthy RC1|0 after healthy RC2 and persistent verified selection|Record source CI/run, image IDs, S3 version, operator commit, command ID, UTC window, private positive/negative smoke and independent DB comparison.|
|return, freshly armed from healthy RC2|0 after healthy RC1 and removal of the RC2 selection|Verify actual RC1, database, secrets and ingress. An unhealthy deployment or ambiguous operation needs operator reconciliation. No DB rollback.|

After each terminal command run the private split `validate` and `smoke` commands above, compare the DB-owner snapshot and observe synthetic tracking/authorization through trusted HTTPS. Capture only sanitized evidence. A skip, 20, unexpected 30, 40, timeout, crash, concurrent operator or missing receipt prevents acceptance. A pending-transition marker blocks ordinary project start, stop and restart during mutation and after interruption. After ambiguity retain both images, freeze operator starts, inspect actual running image and marker together, and reconcile the original command before authorizing further action. Never assume a persisted selector proves live state.

**Window.** Prioritize approval and actual candidate CI first. Package, prepare the host and obtain both fresh security sets while independent work permits. Allow one bounded drill, review, then separately arm a real promotion if the private window and evidence remain valid. If CI, approvals, restore evidence, host checks or freshness will miss the window, retain RC1. Neither public release nor an unexercised rollback is cleared.

## Offline verification

The 14 original rehearsal tests and 11 additional tests passed. The latter cover a synthetic distinct image and both tag indexes, unchanged blob bytes, tampered images/templates/migrations, provenance and ZIP digest, independent manifest/version, both security sets, deployment/drill/explicit-return transitions, DB restart detection, conditional staging and terminal polling. The actual protected RC1 tar (164,437,504 bytes) also passed direct inspection of the config, runtime chain, application layer and JAR inventory. Relabelling a temporary copy preserved all 13 exact OCI blobs and the descriptor digest. YAML policy comparison, shell syntax for all 11 owner blocks, Python/JSON syntax, local links and whitespace checks passed. No RC2 artifact or live Docker, GitHub workflow, AWS, SSM, MySQL or HTTPS promotion result was observed here.

```bash
python3 -BS deploy/ssm/test_rehearsal.py
python3 -ISB deploy/ssm/test_rc2.py
python3 -ISB deploy/validate_docs.py
git diff --check
```

## 55.3C · December 30 submission review

Owner authorized only the existing explanation ID and required confirmation checkbox description. The label, POST form, hidden state, validation, confirmation dialog, back action and backend remain unchanged. The release verifier now pins the reviewed template digest. Offline static parsing checked unique IDs, the description target and required checkbox. Removing those two attributes reproduced the CI32 template byte for byte. A synthetic in-memory copy of the actual RC1 JAR with only that entry replaced passed the inventory comparison. No candidate build was inferred. JavaScript syntax, 14 historical and 11 candidate tests passed. Browser accessibility tree, assistive technology and synthetic cancel/back interaction remain owner checks.

Release review found two callable document versions would share one IAM resource. Registration now uses RC2 alone, version 1, with a matching sender and policy. The helper rejects the legacy no-argument entry. Review actual cumulative grants and required environment reviewers separately. The role can read regional invocation results and other eligible workflows may assume the role. No live permissions or log confidentiality were independently verified. Root-only one-use approval, nonblocking lock, import headroom, exact-version retrieval, offline migration inventory, live V20 history checks, app-only recreation and retained RC1 checks remain mandatory. No live results.

Require both Java verification jobs on PR and main, then package only the exact main push under section 1. Artifact names are verification, release-security-summary, security-cleared-release-images and private-only release-security-raw-private. The packager downloads the ZIP and writes ci.zip, app.tar and rc2.json in protected storage. Require fresh assessments under section 2 for both release sets before arming. Stop if OCI format, runtime, config or packaged inventory differs. Keep the original release on any failure.
