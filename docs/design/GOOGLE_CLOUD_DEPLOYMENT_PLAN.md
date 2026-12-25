# Future Google Cloud deployment plan

**Planning only.** No cloud resource, public endpoint, image replacement or release approval was created in Prompt 49. [SD-04](../../evidence/04-test/PROMPT45_SD04_ASSESSMENT.md), owner manual acceptance, exact final image scans, integrated release verification and current committed CI remain open. The [portable private package](../../deploy/README.md) is the starting point after those gates pass.

## Proposed topology and decisions

One x86 Compute Engine VM would run the reviewed Java app, MySQL 8.4/InnoDB and Nginx through Compose. Nginx alone would accept HTTPS; the application/database would remain on internal networks, with MySQL on persistent disk. The previously discussed **e2-standard-2**, **Ubuntu 24.04 LTS** and **30 GB balanced persistent disk** are sizing candidates, not approved provisioning values. Measure a representative workload, storage growth and backup time before final sizing. Approve the exact official image digests, secret storage, public hostname, region, budget and operating responsibilities before provisioning.

## Prerequisites before any provisioning

1. Obtain explicit owner release authorization and individual SD-04 security dispositions for the exact three-image set. Complete current Java/OS vulnerability intelligence, relevant High/Unknown review, required CI, integrated verification and owner manual acceptance.
2. Verify current Compute Engine machine/disk availability, OS support, firewall/IAM capabilities, domain ownership, TLS certificate issuance and current pricing/trial terms from official Google/CA sources at provisioning time. No current price or free-tier eligibility is assumed here.
3. Select an immutable application registry digest from a clean, reviewed commit. Record JAR, image, schema and scan identity in the release manifest. Review whether the existing MySQL pin must change under separate SA-D69 authorization.
4. Define operator access: least-privilege cloud identity, restricted SSH sources or approved identity-aware access, no public MySQL/Java ports, host patching and audit logging. Decide where encrypted off-host backups and rotation-managed secrets reside. Protect private keys and passwords; avoid shell history, repository files and CI logs.

## Conditional installation and validation sequence

1. Create a private network and one VM in the selected region with adequate disk and a budget alert. Configure only approved inbound HTTPS plus tightly restricted administration. Do not provision broad public ingress or a database firewall rule.
2. Attach durable database storage; document snapshot policy, filesystem mount identity, backup retention and off-host destination. Prepare encrypted, access-restricted secret files and a hostname-matching trusted TLS certificate. Set `QUEUENEXUS_HTTPS_BIND_ADDRESS` only after ingress/firewall review; the bundled operator script intentionally restricts private tests to loopback, so public operations need a separately approved procedure.
3. Install the reviewed Docker Engine/Compose versions, fetch exact approved images and the clean artifact, and validate resolved Compose configuration without printing secrets. Keep SMTP disabled until its protected journal, trusted proxy and owner authorization are reviewed. Perform the one-time platform bootstrap using protected files, then disable the overlay and rotate/administer credentials through authenticated workflows.
4. Start the stack in a maintenance window. Verify MySQL health, Flyway V20 (or then-current approved version), application readiness, trusted HTTPS, headers, tenant routing, staff/platform login, synthetic booking and authorized operations. Check resource limits, time zone, log redaction and rate-limit peer identity. Run the mandatory release smoke and evidence capture on the **exact** final image set.
5. Configure bounded service/log monitoring, disk-space and backup-failure alerts. Avoid logging URLs containing secrets or SMTP credentials. Test an isolated restore into a separate project and record deterministic business record continuity; never use a live database for a restoration drill.

## Operations, rollback and shutdown

Record the previous/current immutable app IDs, Compose/config hashes, schema version and a verified encrypted off-host backup before an update. Application rollback is conditional on schema compatibility; configuration rollback is reviewed separately. Database disaster recovery needs a fresh target, backup validation, key/nonce review and reconciliation hold. Do not auto-undo Flyway or auto-restore a database. During shutdown, drain traffic, confirm a final backup and off-host copy, stop services without deleting volumes, and retain the VM/disk until the owner signs off on retention. Cloud resource cleanup, DNS changes, snapshots and billing closure require explicit owner actions.

This plan is not a claim of production security, availability, recovery time, cost or deployment readiness.

Official planning references checked for this runbook: [Compute Engine networking and firewall overview](https://docs.cloud.google.com/docs/compute-area/network-overview), [Persistent Disk and snapshots](https://docs.cloud.google.com/compute/docs/disks/persistent-disks), [snapshot best practices](https://docs.cloud.google.com/compute/docs/disks/snapshot-best-practices) and [Cloud Billing budgets and alerts](https://docs.cloud.google.com/billing/docs/how-to/budgets). Recheck current product, pricing and regional details before any owner-approved provisioning.
