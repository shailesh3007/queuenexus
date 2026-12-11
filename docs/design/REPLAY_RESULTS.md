# S05 synthetic replay results

Eight synthetic scenarios were replayed under FIFO, Strict Priority and Arrival-Aware Fair. Each comparison uses identical fixture inputs and a fixed half-open observation horizon. The ordinary comparison cohort consists of non-priority walk-ins. P90 is the nearest-rank physical arrival-to-first-start wait among visits that started. The metrics JSON separately reports fixed booking origin, service and preassigned priority, first-start dispatch reasons, and recovery participation. The fairness ledger measures ordinary eligibility episodes as scheduling state.

| Scenario | FIFO P90 (n) | Strict Priority P90 (n) | Arrival-Aware Fair P90 (n) | Ordinary arrivals never started, FIFO / Strict / Fair |
| --- | ---: | ---: | ---: | ---: |
| S03 Sustained priority | 9 min (2) | 59 min (2) | 29 min (2) | 0 / 0 / 0 |
| S06 Counter disruption | 41 min (4) | 31 min (4) | 31 min (4) | 0 / 0 / 0 |
| S08 Session closing | 30 min (4) | 30 min (3) | 30 min (3) | 2 / 3 / 3 |

In S03, Fair reduced ordinary P90 by 30 minutes (50.85%) relative to Strict Priority and increased it by 20 minutes relative to FIFO. Maximum qualifying bypasses were 0, 5 and 2 respectively. Fair's maximum was 60% below Strict Priority's. In S06, Fair improved on FIFO by 10 minutes and tied Strict Priority. In S08, FIFO started one more ordinary arrival, despite equal P90 among started visits. Within every scenario, total completions, throughput and effective utilization were equal across the three policies.

Fair enforces protected precedence after two qualifying bypasses in an eligible ordinary episode. The independent replay check observed zero Fair protection violations across the eight scenarios. The scenarios illustrate policy trade-offs and leave clinical outcomes, real-world waiting-time effects, statistical significance and production scalability untested. The bounded rule provides no absolute wait or starvation-freedom guarantee.

The final reruns matched the accepted canonical matrix and deterministic report manifest. Execution metadata separately identifies the baseline commit, dirty worktree, actual JAR digest and Java runtime.

| Artifact | SHA-256 |
| --- | --- |
| Canonical matrix | `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85` |
| Deterministic report manifest | `3570f4fe1244041d483b9886d22496821939f494d265a286bca0712b7cd8783d` |

Regenerate the [canonical outputs](REPLAY_SUITE.md) and [reports](REPLAY_REPORTS.md) with Java 21.
