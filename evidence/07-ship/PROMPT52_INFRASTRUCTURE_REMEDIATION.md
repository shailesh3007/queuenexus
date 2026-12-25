# Prompt 52 — Infrastructure security remediation

## Attribution

ChatGPT-assisted engineering, owner-approved decisions and
owner-executed terminal operations. This campaign did not
consume additional Codex credits and is not represented as
Codex-generated implementation.

## Baseline

Application source baseline: 4b55042.
Historical official infrastructure assessment:
Nginx 19 findings; Oracle MySQL 173 findings.
Combined: 116 High, 69 Medium and 7 Low findings.

## Remediation

Nginx 1.30.9 was retained. Four OS packages were upgraded:
busybox, busybox-binsh, ssl_client and zlib.

MySQL Server 8.4.13 was retained. Twenty-four Oracle Linux
packages were upgraded using official repositories.

The unused mysql-shell RPM was removed after repository
reference inspection, package ownership inspection and an
RPM removal dependency test. The MySQL server, client,
mysqldump and mysqladmin were retained.

Original images and owner database volumes were preserved.

## Security verification

The December 25, 2026 Trivy vulnerability database was used
for comparable intermediate and final assessments.

Database SHA-256:
3e8c65e55d9a5b58b19cd0b43612183d50a0ed0dffebe12617ae53874f4e1be7

Intermediate candidates: zero Critical/High findings,
31 Medium and one Low finding.

Final candidates: zero Critical, High, Medium, Low and
Unknown findings reported for both infrastructure images.

No vulnerability suppression rules were used.

Nginx final image configuration digest:
sha256:988b4576fc3e9ef0f261387b6a16b291956f678212e6c6f49e3eb3ae195f714d

MySQL final image configuration digest:
sha256:01c10804b0a2d4cc52c745aa7f440b7f362b04bd42fa66540a2482cebce70892

Nginx scanned archive SHA-256:
b0927c7f60a755e2abf6a1660fb970fe42603f257619c1395feb085e504ffd65

MySQL scanned archive SHA-256:
e85a1f41839f3377404b2cf63be501195c3f8b6163ffb7f79d4b2c3b0bf85229

Historical and final assessment databases differ.
The intermediate-to-final reduction from 32 to zero used
the same December 25 database.

## Integrated compatibility

Isolated projects qn52compat and qn52restore used fresh
synthetic secrets, separate database volumes and
loopback-only trusted HTTPS.

Docker address-pool exhaustion was resolved using explicit
non-overlapping private subnets without pruning historical
resources.

Verified:

- Fresh hardened MySQL initialization.
- Application privileges restricted to queuenexus schema.
- Twenty successful Flyway migrations, no failed migrations.
- Healthy application, MySQL and Nginx containers.
- Trusted HTTPS, readiness, liveness, home and login page.
- Static CSS, HSTS, nosniff and unknown-tenant rejection.
- Synthetic record persistence after restart.
- Compressed backup with integrity metadata.
- Restore into a separate empty database.
- Matching synthetic record before restart, after restart
  and after restore.
- Successful restored application HTTPS smoke.
- Both isolated environments stopped.
- Protected qn441 database volume retained.

Synthetic record SHA-256:
02c743cbe9a41b0e086cd2e2547c76f8d9abb6cf7dc0586c0a75a47e67082120

## Limitations

Compatibility used the older Prompt 51 application image,
not the final SA-D122 application artifact.

Authenticated business journeys were not re-executed.
Existing manual acceptance gaps remain recorded.

RPM removal establishes effective filesystem removal,
not erasure of historical image-layer contents.

Zero scanner findings do not guarantee absence of all
vulnerabilities or future advisories.

Raw scans, logs, backups, credentials and synthetic
environment files remain private.

Permanent rebuilt release artifacts require their own
committed CI verification and SD-04 clearance.

Public deployment remains unauthorized until clearance.
