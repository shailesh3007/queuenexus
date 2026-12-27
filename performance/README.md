# Isolated CI32 benchmark

[Measured campaign](../evidence/04-test/PROMPT53_2_LOAD_BENCHMARK.md) · [CSV](../evidence/04-test/performance/measurements.csv)

Use a fresh dedicated Linux AMD64 Docker host with the three [verified CI32 tags](../deploy/README.md) already loaded. Stop after image loading in that guide. Check host/VPN routes for both subnets in limits.yaml, Docker memory, disk, available project, volume and port. Start from the repository top level, with a clean shell and Python 3 with requests. Allow at least 4 GiB for Docker and a free loopback port 18532. Keep all generated inputs protected. No automated volume deletion. The fixture targets exactly qn532 on a new volume. It refuses a collision. Repeating on this host requires a separate daemon or changing every project, subnet, volume and port reference consistently. Run well away from UTC midnight on an otherwise idle machine.

Use Bash and run one stage group at a time. Observe Docker memory/health. Abort on OOM, restarts, sustained saturation, isolation failures or newly unhealthy services. Finish with the explicit stop even on failure.

```bash
set -eu
umask 077
bash performance/prepare.sh
. performance/sample.sh
trap 'ops stop' EXIT
ref=grafana/k6@sha256:2072ea9eafa596532d9aee0cc0e0a50cfb0e7fb703981a46179af5f4f22c5ea4
docker pull "$ref"
helper=$(docker create --network none "$ref" version)
docker cp "$helper:/usr/bin/k6" "$w/k6"
docker rm "$helper"
"$w/k6" version
python3 performance/setup.py --runtime "$w"
bash performance/read.sh
python3 performance/isolation.py
python3 performance/setup.py --runtime "$w" --commands
bash performance/commands.sh
bash performance/invariants.sh
ops stop
trap - EXIT
```

The sampler uses bash brace expansion. Auth, inventory and staff provisioning are outside the timed intervals. The operator APIs create each tenant, ceiling, account, lifecycle and entitlement. Local database inserts only supply synthetic configuration and role/counter associations before login. Every measured action goes through trusted loopback Nginx, normal cookies, CSRF and idempotency. Cookies, keys, fixture identifiers and K6 output belong exclusively under the private work directory. Run inside a restricted shell with no shell tracing or inherited environment overrides. Retain the stack volume and operator files separately.

The runner above uses the corrected eligible fixtures. The historical pilot combined the original read users with additional staff grants and early commands. Its 409s remain in the results. For forensic reproduction only, on disposable original read state run pilot.py before --commands, record both mutation stages under pilot-single and pilot-multi filenames, and retain the logs separately. Re-running writes against the completed project changes inventory and the admission window. Fresh subnets and secrets are mandatory for another run.

Use the report script with the original protected directory for the recorded pilot-inclusive CSV. A fresh run may omit pilots and escalation stages. Compare only stages with matching fixtures and duration. The script never publishes raw logs. The competition supplement uses ReportLab externally.

## Rate-aware follow-up (53.2.1)

On a fresh, dedicated setup above, after k6 version and before setup.py, substitute
`python3 performance/followup/fixture.py --runtime "$w"` then
`bash performance/followup/run.sh`. Keep the stop trap active. Review health,
sessions and samples before a separate hold. Use the same stage body with
stage=stable, rate set to the highest passing target and sec=300. Store that
numeric target in "$w/aware/hold-rate". Stop on sustained resource pressure
or invalid sessions. Export with `python3 -S performance/followup/aggregate.py`.
Keep raw data private. The earlier report and supplement generators are for
the original campaign only.
