# Stage 8 · Prompt 55.2 · private artifact transfer

**Owner-confirmed live transfer and exact-version EC2 verification passed.** [OIDC evidence](PROMPT55_1_OIDC_VERIFICATION.md) confirms the earlier role check. The [new workflow](../../.github/workflows/s08-artifact-transfer-verify.yml) tests one synthetic object. It leaves CI32, the active deployment and the earlier verification workflow untouched. This is not release distribution or a new security clearance.

## Subsequent runtime evidence · owner report in Prompt 55.3

[PR #20](https://github.com/shailesh3007/queuenexus/pull/20) merged to main. The owner reports [run 52569582416](https://github.com/shailesh3007/queuenexus/actions/runs/52569582416), attempt 1, passed with a 19-second job. Object `releases/verification/52569582416/1/probe.txt`, version `VEo.KRwfHrdfEDLPhIQizdtlNd7vJjsV`, 46 bytes, SHA-256 `bb22831f7a83d2bcffc4dddd835c8ba440517ed292deb44eb3f9d1082c8671e4`. The owner confirmed exact-version retrieval on qn-app, the EC2 identity match, encryption, metadata and SHA-256 checks and exit 0. No independent AWS inspection. This proves a synthetic probe only. It does not establish availability of an approved CI32 tar version or authorize SSM.

## Inputs and trust boundary

The owner reports private versioned SSE-S3, HTTPS-only bucket queuenexus-release-artifacts-mumbai in ap-south-1 under 889286808064. The GitHub deploy role now has restricted upload/read access. The app instance profile has GetObject and GetObjectVersion under releases/*. The owner verified the QueueNexus-App-EC2-Role session for i-09b37246d73d250de and installed AWS CLI 2.34.16 on qn-app after GPG and SHA-256 checks. Installer SHA-256 reported by the owner was 9217e2d705deabadefdbc7793d9b9e71d0f9a4c3d025cdc336532d0e8c7e5268. No independent account inspection in this checkpoint.

Main and numeric IDs, protected aws-private approval, GitHub-hosted Ubuntu and job-only id-token write follow 55.1. The same pinned action exchanges OIDC without static keys. STS must return the approved account and exact QueueNexus-GitHub-Deploy-Role session qn-transfer-<run-id>-<attempt> before any S3 call. Only one conditional [PutObject](https://docs.aws.amazon.com/cli/latest/reference/s3api/put-object.html) and a [GetObject](https://docs.aws.amazon.com/cli/latest/reference/s3api/get-object.html) pinned to its returned version are intended. The local SHA-256 is sent as base64 to S3 and reported as hex. The returned digest, AES256 encryption, version, length and independently hashed bytes must agree. A version pins the read but does not establish retention lock or prevent unrelated future writes.

## Local checks · Codex on main at 55b01bb

- Parsed YAML and compared the event, job guard, environment, permission scope, role and full action pin with [55.1](../../.github/workflows/s08-oidc-verify.yml). Bash syntax passed for the workflow and owner block. Inspected AWS CLI 2.34.16 offline input skeleton for PUT and help for GET.
- Executed the transfer block with an isolated synthetic AWS executable. One positive and twenty negative cases passed. Covered malformed run metadata, wrong account, role or session, errors from each CLI operation, bad JSON, absent, null, empty and unsafe version IDs, altered version, wrong encryption, digest and size, and same-size content corruption. Checked exact call order, no S3 request on rejected STS, no GET on invalid PUT, no extra fields or injected diagnostics. Mock success verified 46 bytes and SHA-256 bb22831f7a83d2bcffc4dddd835c8ba440517ed292deb44eb3f9d1082c8671e4.
- Ran the extracted owner logic with synthetic input and a shell CLI stub in place of the metadata-backed CLI. A match passed and wrong role, version, contents, CLI failure and invalid digest all stopped. The initial mock overescaped tab characters. Corrected the fixture and repeated all six. The supplied owner block retains real TTY prompts.
- Local tests cannot validate GitHub scheduling, approvals, live service policy, bucket behavior, EC2 network or IMDS access. No live AWS calls, negative permission probes, delivery, IAM changes or release operations. No model usage or elapsed-time estimate inferred.

## Owner procedure used for the earlier checkpoint

1. Check main, the protected environment reviewers, main-only deployment rule, exact OIDC trust and effective policies including s3:PutObject and s3:GetObjectVersion for the probe prefix. Keep debugging off. The CLI must support conditional PUT and checksum mode. No checkout, saved keys or deployment input.
2. Open shailesh3007/queuenexus → Actions → Stage 8 AWS artifact transfer verification → Run workflow → main → Run workflow. Inspect the selected commit and approve aws-private manually.
3. Require a successful verify job and the single final JSON evidence line. A skip, missing line or partial upload is inconclusive. Compare run_id, run_attempt and commit against the protected run. Expected key is releases/verification/<run-id>/<run-attempt>/probe.txt. Keep only key, version_id, sha256, size_bytes, commit and run identity including the run URL. Do not copy the job environment, HTTP traces, session material, raw responses or file contents.
4. Run the following from an existing approved SSH shell on qn-app as a normal operator. Use the same successful attempt throughout. Paste individual values at prompts. The fixed synthetic bytes include a single trailing LF. The isolated shell ignores profiles and environment credentials and uses the instance role via metadata. Stop on any failure. The temporary download disappears at shell exit.

```bash
bash --noprofile --norc <<'VERIFY'
set -euo pipefail
umask 077
read -rp 'Run ID: ' run </dev/tty
read -rp 'Run attempt: ' attempt </dev/tty
read -rp 'Version ID: ' version </dev/tty
read -rp 'SHA256 hex: ' digest </dev/tty
read -rp 'Size in bytes: ' size </dev/tty
[[ $run =~ ^[1-9][0-9]*$ && $attempt =~ ^[1-9][0-9]*$ ]]
[[ $version =~ ^[a-zA-Z0-9._~+/=-]{1,1024}$ && ${version,,} != null ]]
[[ $digest =~ ^[0-9a-f]{64}$ && $size == 46 ]]
[[ $(printf 'QueueNexus synthetic artifact verification v1\n' | sha256sum | cut -d' ' -f1) == "$digest" ]]
dir=$(mktemp -d)
trap 'rm -f -- "$dir/probe.txt"; rmdir -- "$dir"' EXIT
cli(){ env -i PATH=/usr/local/bin:/usr/bin:/bin HOME="$dir" AWS_CONFIG_FILE=/dev/null AWS_SHARED_CREDENTIALS_FILE=/dev/null AWS_IGNORE_CONFIGURED_ENDPOINT_URLS=true aws --no-cli-pager --region ap-south-1 "$@"; }
[[ $(cli --version) == aws-cli/2.34.16* ]]
identity=$(cli sts get-caller-identity --query '[Account,Arn]' --output text)
[[ "$identity" == $'889286808064\tarn:aws:sts::889286808064:assumed-role/QueueNexus-App-EC2-Role/i-09b37246d73d250de' ]]
key="releases/verification/$run/$attempt/probe.txt"
metadata=$(cli s3api get-object --bucket queuenexus-release-artifacts-mumbai --expected-bucket-owner 889286808064 --key "$key" --version-id="$version" --checksum-mode ENABLED --query '[VersionId,ServerSideEncryption,ContentLength,ChecksumSHA256]' --output text "$dir/probe.txt")
b64=$(openssl dgst -sha256 -binary "$dir/probe.txt" | openssl base64 -A)
[[ "$metadata" == "$version"$'\tAES256\t'"$size"$'\t'"$b64" ]]
[[ $(stat -c %s "$dir/probe.txt") == "$size" ]]
[[ $(sha256sum "$dir/probe.txt" | cut -d' ' -f1) == "$digest" ]]
printf 'Verified %s version %s SHA256 %s bytes %s\n' "$key" "$version" "$digest" "$size"
VERIFY
```

Check the exit status immediately. Require zero and the final Verified line. Associate that result with the same reviewed commit and run. If the CLI check fails, confirm its trusted installation path and approved version. If identity fails, stop before download. Do not change instance metadata protections or supply access keys.

## Negative permission review · separate, not performed

Owner may review the effective policy documents and existing access analysis offline. Check implicit or explicit denial for GitHub writes outside releases/*, app writes anywhere, bucket listing, deletion, ACL changes, cross-account access and non-TLS requests. Review object-version permissions independently of ordinary reads. Where approved for private testing, a single authenticated head-object using the app role against a known synthetic object outside releases/* should give 403 if policy denies it. Do not enumerate, read foreign content, use unsigned HTTP, test a write or issue a delete. A missing key or generic transport failure cannot establish policy denial. A version checksum alone cannot prove privacy.

## Stop and review

A failed role check blocks all S3 operations. For upload failure review AWS CLI feature support, conditional write, matching owner, versioning, encryption and restricted prefix. A conflict or precondition failure must not fall back to an unconditional write. Never retry against latest or delete a partial probe. Fail closed on missing, empty, null or unsafe version text, unexpected server metadata, corrupt bytes or CLI error. Check version-specific grant, TLS connectivity and policy with owner. Preserve the run identity, keep debugging off and quarantine unexplained mismatches. A reviewed GitHub rerun gets a new attempt path. Every successful write leaves a small versioned artifact subject to owner lifecycle and storage controls.
