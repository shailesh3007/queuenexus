# Prompt 52.6 — Permanent release integration

Attribution: ChatGPT-assisted, owner-executed engineering.

Permanent infrastructure definitions use the reviewed
official base digests and targeted package upgrades.
The MySQL package inventory check fails on unexpected
versions of the 24 selected packages.

The final CI workflow retains Java verification, the
approved core coverage gate and SD-04 enforcement.

CI builds and scans exact application, runtime, hardened
MySQL and hardened Nginx artifacts.

Deployment archives and fingerprints are retained after
successful security enforcement for subsequent release
promotion. CI does not deploy automatically.

Deployment automation recognizes the hardened Oracle
digest-pinned registry namespace while preserving the
Oracle initialization overlay and secret checks.

## Verification status

- Historical candidate infrastructure scans: passed.
- Historical isolated compatibility campaign: passed.
- Permanent committed release verification: pending.
- Final SD-04 clearance: pending.
- Public deployment: pending.

See [infrastructure remediation evidence](../07-ship/PROMPT52_INFRASTRUCTURE_REMEDIATION.md).
