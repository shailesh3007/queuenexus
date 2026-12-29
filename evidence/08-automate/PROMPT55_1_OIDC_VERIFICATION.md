# Stage 8 · Prompt 55.1 · private AWS identity check

**Runtime pass confirmed by the owner in Prompt 55.2.** This extends the [automation handoff](PROMPT52_8_HANDOFF.md) with a [manual verification workflow](../../.github/workflows/s08-oidc-verify.yml). No checkout, repository read grant, static AWS key, application operation or deployment. SA-D149 still requires separate private and public approvals.

## Runtime evidence · supplied by owner

[PR #19](https://github.com/shailesh3007/queuenexus/pull/19) merged to main at [55b01bb](https://github.com/shailesh3007/queuenexus/commit/55b01bb). The owner confirmed manual approval of the protected aws-private job and a successful [OIDC run 52522955222](https://github.com/shailesh3007/queuenexus/actions/runs/52522955222). All six expected claims below matched. Role assumption and the exact STS account, role and session assertion passed. The local merge commit was checked separately. No independent authenticated retrieval of that run or AWS policy was performed. This closes the identity checkpoint only. [S3 transfer](PROMPT55_2_ARTIFACT_TRANSFER.md) requires its own run.

## Exact compatibility check

Owner prerequisites, to confirm in the protected repository and AWS trust policy before dispatch:

- Default branch main, environment aws-private already protected. Restrict deployment branches to main only, exclude tags, require independent review where available and prevent self-approval. Inspect the selected main commit before releasing the job. Do not dispatch if the environment is missing: GitHub may create it without protection.
- GitHub issuer https://token.actions.githubusercontent.com, federation action sts:AssumeRoleWithWebIdentity, exact StringEquals for the issuer-prefixed aud, sub and ref keys. Use sts.amazonaws.com, the subject below and refs/heads/main, respectively. No wildcard. Environment-based sub replaces the branch suffix. Keep the separate [AWS ref condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_iam-condition-keys.html). An environment subject alone does not distinguish different workflows using the same environment.
- Expected sub, case sensitive:

```text
repo:shailesh3007@75566261/queuenexus@1481787132:environment:aws-private
```

The [public repository record](https://api.github.com/repos/shailesh3007/queuenexus) returned owner ID 75566261 and repository ID 1481787132, created December 3, 2026. The [GitHub subject rules](https://docs.github.com/en/actions/reference/security/oidc) indicate immutable defaults for this creation date. The legacy name-only subject repo:shailesh3007/queuenexus:environment:aws-private and custom templates do not match. Metadata alone cannot prove the token format or IAM trust deployed. An owner or repository rename, transfer or replacement requires re-verification. Compare exact IDs, separators, case, environment and ref. Never widen trust to make a run pass.

## Owner run after review and merge

1. On GitHub open shailesh3007/queuenexus → Actions → Stage 8 AWS OIDC verification. Confirm the reviewed file exists on main and verify the environment restrictions above. Leave debug logging disabled.
2. Select Run workflow → branch main → Run workflow. No parameters or stored AWS keys. Complete the aws-private approval if prompted. A skipped job is not success.
3. Open verify. Expect only six reported OIDC fields: aud, sub, ref, repository_id, repository_owner_id and environment (aws-private). All must match. This first token is decoded for diagnostics only. The pinned action requests its own token with the same audience. AWS STS performs authentication.
4. Expect the role arn:aws:iam::889286808064:role/QueueNexus-GitHub-Deploy-Role in ap-south-1. The final AWS CLI call compares both account and the complete assumed-role ARN with session qn-verify-<run ID>-<attempt>. Require the message “Verified approved AWS account and assumed-role session.” [GetCallerIdentity](https://docs.aws.amazon.com/STS/latest/APIReference/API_GetCallerIdentity.html) needs no resource permissions. Success establishes only identity. Keep the role without attached resource policies.
5. Record reviewed merge SHA, run URL, attempt, UTC date, environment approval, six permitted values and pass/fail summary only. Never attach JWTs, runner environment dumps, credential values or full CLI responses.

If skipped, check the branch and repository IDs. If waiting, check environment protection. On claim failure compare the six fields to expected, stop before STS and reconcile any custom subject with the owner. On token failure inspect Actions policy and job permission. On assumption failure ask the owner to compare the OIDC provider, exact trust conditions, role ARN and session limits. On identity mismatch stop and investigate the selected account and session. No retry via static keys, bypass or IAM edits. Re-dispatch on reviewed main only after resolving the cause.

## Original Prompt 55.1 local evidence · before owner dispatch

Official [immutable v6.3.3 release](https://github.com/aws-actions/configure-aws-credentials/releases/tag/v6.3.3). Anonymous git ls-remote resolved the exact tag to [789683517d297d8e6dae7a179e3ab5483a61a739](https://github.com/aws-actions/configure-aws-credentials/commit/789683517d297d8e6dae7a179e3ab5483a61a739). Independent GitHub commit API lookup matched the full SHA and reported verified signature. Checked upstream action metadata. The original local checks made no AWS request or dispatch. See the subsequent owner record above for runtime results.

Codex reviewed both additions against clean main. Local YAML parsing and event, permission and environment checks passed. Bash syntax passed for both scripts. Nine synthetic OIDC cases covered a match with an unreported extra claim, each of six mismatches, malformed input and request failure. Five mocked CLI identities covered success, wrong account, wrong role, wrong session and incomplete output. These tests used local stubs with no real credentials or STS requests. Local YAML parsing cannot validate the GitHub service's execution of job expressions.
