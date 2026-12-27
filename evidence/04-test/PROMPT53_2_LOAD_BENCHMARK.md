# QueueNexus · Prompt 53.2 · isolated synthetic benchmark

**Capacity limit identified for this client mix.** Four independent synthetic businesses sustained a 10 GET/s target for one minute (601 scoped successes, p95 28.75 ms) and again after cooldown (600/600). A 25/s target delivered 1,500 responses with 208 rate rejections. Immediate recovery still hit the limiter. This establishes a measured operating point for this fixture, with no evidence of a saturated application server.

## Environment and method

December 26, 2026 UTC. Clean main 4bde6fd576c93343ddbea0a2bfd9de4149debe33. Owner-authorized isolated test, new Codex work. Synthetic data only. Reused [CI32 identities](../07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json) under SA-D57. The manifest validator confirmed local tags before startup. No builds. Java 21, Oracle MySQL 8.4.13.1 and Nginx 1.30.9. The [operator instructions](../../performance/README.md) and [aggregate results](performance/measurements.csv) accompany this record.

- Host i5-1135G7, eight logical CPUs, 15 GiB RAM, roughly 4.1 GiB available and 213 GiB disk free in workspace at preflight. Docker Desktop Engine 29.10.1 AMD64 reported eight CPUs and 3,943,723,008 bytes. Enforced CPU and memory limits were app 0.9 / 1280 MiB, MySQL 0.9 / 1536 MiB and ingress 0.2 / 160 MiB. Combined 2 CPUs and 2976 MiB, unequal to an 8 GB VM. The client shared host resources outside these quotas. No cloud resource involved.
- Fresh qn532, fresh volume, generated keys and bootstrap, loopback 18532, non-overlapping Docker IPAM 10.208.32.0/28 and 10.208.32.16/28. Manifest checks, configuration and six trusted smoke probes passed. No SMTP. Official Grafana k6 v1.5.0+dirty, commit 7961cefa12-dirty, linux/amd64, binary copied directly from official Docker Hub grafana/k6 pinned in the instructions. No insecure TLS option. Local certificates were trusted only by these clients. Tooling stayed external.
- Platform bootstrap, activation, login, mandatory password change, CSRF and session preparation were outside timings. Synthetic SQL provided scoped staff roles, counters, inventory, time-window sessions and service compatibility. Production security and inventory limits applied. The read cohort used four active FIFO tenants, one service and staffed counter per tenant, three ordinary synthetic bookings per tenant, 12 customer contexts and 12 staff sessions across four principals. Alternating 50/50 customer booking tracker and authenticated dashboard requests checked the expected booking or counter ID in every 200. All traffic shared one loopback source.
- Open-loop constant arrivals, one GET per iteration, 40 preallocated and 80 maximum VUs, 5 s HTTP timeout. The 30 s warm and 60 s baseline were followed by a 60 s bounded 25/s stage. Intermediate durations were shortened to conserve deadline and fixture windows. Escalation stopped at the failed threshold. No 50/100/200 campaign. HTTP durations below include rejected responses and omit initial connection setup. VUs represent generator lanes.

| Read stage | Target/s | Achieved/s | Scoped / completed | HTTP 429 | p50 / p95 / p99 ms | Decision |
| --- | ---: | ---: | ---: | ---: | --- | --- |
| Warm 30 s | 5 | 5.000 | 150 / 150 | 0 | 14.74 / 36.47 / 63.87 | Pass |
| Baseline 60 s | 10 | 10.016 | 601 / 601 | 0 | 12.52 / 28.75 / 40.67 | Pass |
| Normal 60 s | 25 | 25.000 | 1292 / 1500 | 208 | 8.54 / 22.01 / 30.06 | Fail, 13.87% |
| Immediate 60 s | 10 | 10.000 | 475 / 600 | 125 | 7.62 / 18.98 / 29.84 | Fail, 20.83% |
| Later repeat 60 s | 10 | 10.000 | 600 / 600 | 0 | 8.47 / 18.80 / 24.83 | Pass |

All stages had zero drops. k6 marked 333 failed read responses. Safe ingress GET aggregates independently showed 333 HTTP 429s, matching the 208 and 125 failures across these stages. No other unexpected transport or application failures observed. 429s are expected policy responses and counted against useful service. 3,118 of 3,451 measured reads passed ID checks. No per-route error breakdown was retained. The shared IP and small identity pool encounter the production 30 status checks per customer context per 60-second window. Bucket windows span stage boundaries. Fast rejections can depress the aggregate percentile. Successful-only percentiles are unavailable. The later repeat passed after elapsed time and separate isolation checks. Its invocation overlapped the tail of the immediate recovery sampler, so both resource series are pooled and immediate boundary snapshots unavailable. The reproduction script uses a fixed quiet minute and separates those filenames.

## Concurrent command experiment

The initial pilot on the read fixture recorded three successful bookings with three matching replays, then three invalid-transition conflicts. Three subsequent bookings hit quota. Those six HTTP 409s are fixture failures for the intended flow. They are retained separately. Fresh synthetic businesses with a later open inventory, 48 nominal units each and sufficient staffed time resolved both setup limits. No application or throttle change. Across both fixture sets there were eight tenants, eight services, ten counters, eight principals plus the platform account.

Three concurrent k6 lanes each ran one customer booking, identical key replay, staff verification of early arrival, consented conversion into a waiting ticket, Call Next, start and completion. Each used separate customer and staff sessions with current CSRF and fresh operation keys. One tenant used three compatible staffed counters with independent sessions for the same staff identity. The comparison used one counter per tenant across three tenants. One 250 ms pause per journey. Closed bursts have a concurrency target of three, with no fixed request-rate target or arrival drops. Sequence was single then multi. No warmup correction for command paths.

| Stage | Requests | Successful effects + replay | Rejected | Observed HTTP/s | p50 / p95 / p99 ms |
| --- | ---: | --- | ---: | ---: | --- |
| Pilot one | 9 | 3 + 3 | 3 | 52.68 | 44.61 / 80.26 / 80.84 |
| Pilot several | 3 | 0 + 0 | 3 | 58.39 | 34.87 / 44.31 / 45.15 |
| One tenant | 21 | 18 + 3 | 0 | 24.10 | 71.79 / 200.12 / 205.78 |
| Three tenants | 21 | 18 + 3 | 0 | 29.44 | 47.35 / 116.26 / 163.88 |

The matched bursts each completed three journeys with zero unexpected errors. They met read/write-specific p95 (500/1000 ms), p99 2000 ms, error below 1% and zero-drop limits within the tested assertions. These subsecond rates have very small samples. They cannot establish sustained write capacity. Counter sharing, principal reuse and execution order limit causal inference. MySQL global InnoDB row wait deltas were 21 waits / 369 ms versus 4 / 32 ms, consistent with serialized establishment commands. Read phases showed no net waits over the read campaign. No profiler identified a single causal code path.

## Resource and integrity checks

CSV contains sampled maxima by stage. Docker CPU uses 100% per core. App/MySQL/ingress sampled 39.73/15.66/6.23% at 25/s. Highest sampled memory across stages was 370.5/535.1/15.41 MiB respectively. CPU samples roughly every two seconds can miss bursts. Each mutation burst had only one sample. Generator peak observed process lifetime average was 12% of one CPU and peak RSS about 54 MiB. Mutation generator samples caught startup only. MySQL global snapshots showed 11 connections and two running including monitoring. No new OOM or restart observed. JVM heap, GC time, pool wait, peak threads, lock holders and production VM behavior remain unmeasured.

[Post-run SQL](../../performance/invariants.sql) reported zero duplicate commit keys, duplicate context/inventory reservations, overlapping assignments, invalid quota counts, incorrect assignment/ticket scope or timing, missing matched audit targets and invalid bypass events. 21 reservations (12 setup, three pilot, six final), six distinct completed tickets, six completed assignments, six FIFO dispatches across four tenants. 51 distinct persisted outcomes, with 21 BOOK and six each VERIFY_EARLY, CONVERT, CALL, START and COMPLETE. Every measured replay returned its original booking ID. No duplicate persistent effect observed. The FIFO mix produced zero bypass events. This run cannot establish priority protection under contention. Historical bounded-bypass evidence remains in the [replay study](../../docs/design/REPLAY_RESULTS.md).

Twelve separate foreign-tenant booking reads using a different tenant path returned 401 and omitted the requested booking identifier. No scoped 200 mismatch occurred. These are targeted checks. Role revocation, exhaustive field disclosure, every audit attribute and all negative lifecycle steps remain outside this sample.

## Business interpretation and closure

At the passing 10/s mix, four businesses each with three visitors and three staff tabs refreshing every 2.4 seconds would generate 24 / 2.4 = 10 reads/s. This is a demand illustration for 24 sessions, not a customer or registration limit. Six completed synthetic visits illustrate coordinated work only. Larger populations, realistic service lengths, peak arrivals, long-run behavior and independent cloud measurements need separate evidence.

Only qn532 task services were stopped and verified exited. Its database volume, synthetic files and logs remain protected. Historical stacks were excluded. No pruning, public binding or source changes. Changes are confined to the benchmark harness, aggregate CSV, this report and competition supplement.

## Prompt 53.2.1 · December 27 UTC · rate-aware follow-up

**50/s passed for 30 seconds. Sustained 50/s remains unproven.** The original campaign above is preserved in [previous53_2](performance/previous53_2/). The updated CSV appends four aware stages. See [runner](../../performance/followup/) for the measured request paths and gates.

[BookingThrottle](../../src/main/java/io/queuenexus/web/api/BookingThrottle.java) charges STATUS to the resolved context UUID for 60 seconds starting on first use. The prior 12 contexts allowed 360 checks per window. At 25/s half tracking, roughly 750 were offered per minute. Window timing and immediate reuse explain why 208 and then 125 requests hit HTTP 429. This was a policy boundary. The authenticated staff dashboard does not charge STATUS. No IP rotation, forwarded address override or limit changes. Context creation and booking each retain 30/min per IP. Setup used 18 each per cohort outside timing.

Same CI32 manifest and qn532 quotas above, eight logical host CPUs, 15 GiB RAM with about 8.6 GiB available at preflight. One loopback source, trusted HTTPS. Six active synthetic tenants per cohort, three customer contexts and three staff sessions per tenant (six staff principals). Round-robin booking reads target 5/s total or 16.7 per context per minute. Authenticated dashboards take the balance. Thus the dashboard share increases with target. No mutation replay. One GET per arrival, 40 to 80 k6 workers. Every 200 must match the expected counter or booking. Successful HTTP duration excludes connection setup. No 429 samples in measured stages. Blank percentiles indicate absent samples.

| Target/s | Seconds | Verified / HTTP attempts | Drops | Success median / p95 / p99 ms | Result |
|---|---:|---:|---:|---|---|
|25|30|751/751|0|13 / 23 / 47|Pass|
|50|30|1500/1500|0|8 / 26 / 74|Pass|
|100|30|2795/2795|205|310 / 1301 / 1772|Fail, skip 200|
|50 hold|~26 of 300|633/682|566|2536 / 4462 / 4866|Stopped, 49 timeouts (p95 5002 ms)|

The 100/s stage delivered 93.17/s, missed the 500 ms p95 and zero-drop gates and reached the worker ceiling. App CPU approached its 0.9-core quota for three consecutive samples. The generator and server shared a host. Neither isolated server maximum nor production capacity follows from this result.

A readiness guard exited before the hold and cleanup restarted the benchmark environment on resume. Stale staff sessions caused 1,125 failed checks in 1,250 attempts (125 passed). This interrupted setup is excluded from capacity rows. Fresh synthetic logins and bookings on six new tenants restored access. The cold hold averaged 94.09% of one CPU for the app with persistent quota pressure. It was interrupted for safety. Different warmup and retained data prevent a direct comparison. No further escalation.

CSV CPU is percent of one core (peaks and sample averages), memory peaks in MiB, k6 CPU is peak sampled lifetime average. DB high water 11 connections, zero new InnoDB row waits or wait milliseconds. Samples can miss spikes. No evidence of a database lock bottleneck here. Only qn532 was stopped. Raw logs and synthetic credentials remain private.
