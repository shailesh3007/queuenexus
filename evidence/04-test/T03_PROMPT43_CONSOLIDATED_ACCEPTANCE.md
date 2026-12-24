# Prompt 43 consolidated T01–T03 acceptance

SA-D81 is recorded in the canonical owner decision register. The verified fix4 image and retained `qn41t01` volume were reused. The task-owned application started with the existing protected platform fingerprint overlay and the new protected `fix4-app.yaml` override under `prompt41/runtime`; this persists the proven startup configuration outside `/tmp`.

The shared Prompt 42 T01/T02 checks remain valid. In Prompt 43, the tenant administrator used the normal authenticated API to create a new `t01-bravo` SEQUENCE_BASED session for **December 19, 2026, 09:00–13:00 Asia/Kolkata**. Session ID `3f79e25e-62de-4116-8b71-7ce2f3c920ab`, existing Bravo Registration service, C1 counter, and one inventory row were returned with HTTP 201. The first attempt received connection refused because the stack was stopped. Starting it with the persisted three-file Compose configuration resolved that routine precondition. No direct SQL write or clock change occurred.

This session makes owner AC-10/AC-11 preparation concrete for that window. It does not itself pass manual acceptance. The receptionist login is `https://127.0.0.1:18474/t/t01-bravo/staff/login`, username `t01bravoreception`, password in protected `prompt41/runtime/bravo_reception_password`. The reception page is `/t/t01-bravo/staff/reception`; C1 is accessible from `/staff/counters`. For AC-10, the owner admits a synthetic walk-in without a phone, retains a private token, calls it at C1 and observes service start/completion with `t01bravooperator` (protected `bravo_operator_password`). For AC-11, begin timing when the already signed-in receptionist initiates the walk-in form and stop when the token is issued. Record the conditions, result and actual time against the provisional 30-second target. Do not record private credentials in screenshots or reports. A fresh isolated NSS browser profile is required to trust the task certificate; the checksum-verified helper is protected under `ag06/nss_trust_init.py`. Desktop clipboard and ordinary/private print previews remain owner observations.

Prompt 43 did not execute the full remaining customer, tenant administration, entitlement, configuration, reporting, audit, lifecycle or MT case matrix. The newly created session proves only authorized tenant configuration and future session availability. MT statuses remain unchanged: MT-06/07 verified, MT-08/23A/25 partial, and 28 executable entries not verified. T01, T02 and T03 are each incomplete, and SD-04/final CI/release gates remain open. No owner acceptance is claimed.

Startup command from the repository root:

```sh
docker compose -f /home/stpl/.local/share/queuenexus/protected-evidence/stage-04-test/prompt41/runtime/compose.yaml -f /home/stpl/.local/share/queuenexus/protected-evidence/stage-04-test/prompt41/runtime/platform-bootstrap.yaml -f /home/stpl/.local/share/queuenexus/protected-evidence/stage-04-test/prompt41/runtime/fix4-app.yaml up -d mysql app ingress
```

Stop after owner work with the same three `-f` arguments followed by `stop`, preserving the synthetic volume. Verify session eligibility and C1 availability at execution time.
