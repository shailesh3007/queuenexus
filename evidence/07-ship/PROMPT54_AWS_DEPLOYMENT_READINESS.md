# Prompt 54 · private release review and public hold

27 Dec 2026 UTC. Main 394ff49bc5369287316466df4cf7684ecf65d27c matched local origin/main with clean status. [Architecture, cost, patch scope and runbook](../../docs/design/AWS_DEPLOYMENT_PLAN.md). This review replaces GCP as the **proposed** first route only. Preserve Google planning, billing hold and SA-D136–141. No AWS account inspection, deployment, scanning, build or workload execution.

## Evidence boundary

- Recomputed protected queuenexus-0.1.0-rc.1-linux-amd64.zip via its SHA-256 sidecar, OK against historical 65af4b0734eae3ab69ea181a5bef57253e8f845f8fb34349fcbc37fe93baa623. Rehashed 20 internal entries and compared embedded parsed manifest with [CI32](PROMPT52_7_CI32_RELEASE_MANIFEST.json), matched. Retain run 32 rather than main rebuild. Historical [216 passes and 96.34% core](PROMPT52_7_RELEASE_VERIFICATION.md), [private install and restore](PROMPT52_8_EXECUTION.md) and [performance](../04-test/PROMPT53_2_LOAD_BENCHMARK.md) do not verify split hosting. Short 50 reads/s pass, failed hold. Ten sessions are a demonstration goal.
- Anonymous GET followed redirects and returned 200 for [report](https://github.com/shailesh3007/queuenexus/blob/main/evidence/04-test/PROMPT53_2_LOAD_BENCHMARK.md), [CSV](https://github.com/shailesh3007/queuenexus/blob/main/evidence/04-test/performance/measurements.csv) and [scripts](https://github.com/shailesh3007/queuenexus/tree/main/performance). Publication completed. Keep prepared 15-page PDF unchanged and advise reviewers the pending labels are historical.
- Retain [source route](../../deploy/README.md). Independent evaluator still needs clean checkout with stock prerequisites, no local image cache, protected inputs or operator help, build from source and verify startup and synthetic journey. Distinguish new artifact identities. Never distribute private image archives. Confirm competition accepts that route, manual gaps and notices before relying on it. For live submission capture URL, timestamp, trusted HTTPS, release identity, redacted walkthrough, scope and availability window, restore outcome and signed clearance. No accounts, credentials or protected logs in evidence.

## Owner register · all pending

[Assessment](../../docs/design/RELEASE_SECURITY_ASSESSMENT.md) and [individual ledger](PROMPT52_8_SHARED_ROWS.tsv) control. Group by exact package below, including every ID and installed/fix pair in those rows. 111 package rows per app and runtime, identical across images, 56 IDs each. 87 Medium and 24 Low, of which 48 Medium and 4 Low have listed fixes. Other 39 Medium and 20 Low need intelligence refresh. Existing SD-04 automation passed with no Critical, High or Unknown and zero reported MySQL and ingress rows. Historical inventory does not establish reachability or acceptance.

|Packages and rows per image|Potential use, mitigation and uncertainty|Owner action requested for each linked row|
|---|---|---|
|libc6, libc-bin, locales (15)|Native JVM conversion and DNS, including CVE-2026-146838 and 148716. Synthetic UTF-8 reduces conversion exposure. DB resolution remains important.|Hold for caller and resolver review. Prioritize listed 2.35-0ubuntu3.20 fixes.|
|libssl3, openssl, libgnutls30 (12)|Native TLS consumers possible even with Java and separate ingress. CVE-2026-121481 lacks listed fix. Fixed destinations limit inputs.|Require caller inventory and vendor check before disposition. Reject reachable uncontrolled paths.|
|curl, libcurl4, wget, librtmp1 (11)|CVE-2026-111951 fixed local probe discards body. Remote downloads and media handling unnecessary but present.|Verify commands and outbound restrictions. Consider bounded monitoring for probe only. curl .32 and wget .6 per ledger.|
|libexpat1, libsqlite3-0, libpcre2-8-0, libzstd1 (8)|Native parsers may process attacker data indirectly. No demo imports intended. CVE-2026-154165 needs XML path check.|Require native call evidence. Prioritize Expat 2.4.7-1ubuntu0.14, recheck pending versions.|
|Four Kerberos packages (28), libtirpc-common and libtirpc3 (8)|No planned GSS, NFS or RPC service. Linked dependencies may still initialize.|Verify listeners, authentication and mounts. Consider time-bound non-use rationale only if confirmed. Kerberos .13 where listed.|
|Remaining 29 including GPG tools, dpkg, dash, perl-base, login, passwd, compiler runtimes, libsystemd0 and libudev1|Package processing, local execution, startup scripts or shared libraries. No in-place upgrades, interactive users or untrusted packages planned. Presence alone cannot exclude runtime paths.|Check entrypoints, privileges and linked paths. Review dpkg and Perl fixes per row. Defer only with documented controls and expiry.|

Use the December 26 Prompt 52.9 refresh as historical intelligence only. The OS database next-update marker was December 27 13:10 UTC. Recheck current vendor advisories before relying on any listed version.

For every row record scanner ID, package/version, affected artifact, severity, path evidence, control test, remaining risk, owner/date, accept with expiry or reject and block, and reassessment trigger. Count shared rows once analytically, retain both artifacts. No global exception. Any required base change needs separate build authorization, new identities, complete gate and focused compatibility checks.

Before private promotion refresh pinned scanner databases in isolated cache, verify timestamps, integrity and freshness and scan checked app, runtime, MySQL and ingress archives across all severities per SA-D137. Record hashes, config identities, scanner version, DB times and per-package delta privately. Fail closed on stale or incomplete results, unresolved gate findings or unreviewed changes. Before public opening repeat if inputs, intelligence or validity change. Review Ubuntu AMI, kernel, Docker, Compose, SSH, proxy and renewal tools against vendor advisories, apply signed fixes and verify reboot, effective firewall and patch status. Repeat on advisory or change. No host assessed yet.

## Proposed decisions only

No approval inferred from provider availability or previous alternatives. Preserve SA-D136 selection, SA-D137 review and SA-D140 redistribution hold. Defer prior Google proposal and single-VM preferences without authorizing either. SD-04 remains mandatory.

- SA-D142 Choose AWS Mumbai Free plan only, no upgrade.
- SA-D143 Choose B subject to separate host limits, secure transport and private recovery. C requires revised funding.
- SA-D144 Cap gross hosting at $100, reserve $100, retain $90 monthly account budget. Require live quote and separate spend consent.
- SA-D145 Ten simultaneous synthetic demo users only, no capacity warranty.
- SA-D146 Keep private RC1 and CI32 hashes fixed, document overlay separately.
- SA-D147 Authorize only the deployment patch boundary in the plan for offline validation first.
- SA-D148 Require individual dispositions above and fresh SD-04. No finding accepted here.
- SA-D149 Separate private rehearsal authorization from public 443 approval after DNS, TLS, host, restore, manual scope and security signoff.
- SA-D150 Approve encrypted daily copies, seven days, 24h loss and four-hour recovery targets subject to proof.
- SA-D151 End February 28 2027 IST, remove cost-bearing resources and verify billing. No automatic extension.

**Next checkpoint · 54.1** Owner selects topology, confirms eligibility, remaining credits, hostname and reserve, and approves offline overlay work. Implement role projections and validation only, review rendered isolation and secret boundaries. Hold provisioning until quote, security refresh and spend approval. Hold publication until actual split acceptance, restart, recovery, trusted certificate renewal and residual decisions. Preserve source fallback in parallel.
