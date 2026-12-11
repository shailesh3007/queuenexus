# Reproduce the S05 synthetic suite

Use Java 21 from the repository root. The runner loads the eight version 1 JSON fixtures packaged under `replay/scenarios` and starts no Spring context or database.

```sh
mvn -o -DskipTests package
out=$(mktemp -d /tmp/queuenexus-replay.XXXXXX)
unzip -q target/queuenexus-0.1.0-SNAPSHOT.jar -d "$out/package"
cp="$out/package/BOOT-INF/classes:$out/package/BOOT-INF/lib/*"
java -Duser.language=en -Duser.country=US -cp "$cp" io.queuenexus.replay.ReplaySuite "$out/forward"
java -Duser.language=tr -Duser.country=TR -cp "$cp" io.queuenexus.replay.ReplaySuite "$out/reverse" --reverse
diff -qr "$out/forward" "$out/reverse"
(cd "$out/forward" && sha256sum *.json matrix.tsv)
```

The sorted matrix includes fixture and canonical output SHA-256, version, policy, horizon, event and visit counts, and the first four dispatch decisions. Each JSON result contains the canonical event stream and final visit and counter state. Unfinished counts admitted visits still waiting, absent, called, missed, in service or interrupted at the half-open horizon. Never-started includes no-shows, rejected admissions and admitted visits awaiting first service. These counts overlap. Reservation flags show one nominal unit consumed on confirmation and whether it was released. Fixtures start with fixed confirmations and do not simulate inventory sales or transactional quota contention.

The three policies use the same fixture bytes. FIFO uses ordinary and sequence heads. Strict Priority uses the preferred hierarchy without enforcing two-bypass protection. Arrival-Aware Fair enforces it. The latter two use the shared per-service missed/late thresholds of two and five with one gate. The call cutoff is 120 seconds, and the late-admission limit is one hour after expiry, further bounded by session and staffing. No workload generator or random seed is needed to reproduce the suite.

All dates are synthetic, in Asia/Kolkata, with explicit UTC instants on January 2, 2050. Counters C1 and C2 staff 09:00–17:00 and the observation horizon is 17:30. C1 supports both services, and C2 supports registration. Registration takes five minutes and collection takes ten. Unless scripted otherwise, responses start immediately. The cases follow the approved numbering.

| Fixture | Offered | Synthetic assumptions |
| --- | ---: | --- |
| S01 normal mixed | 100 | 60 registration and 40 collection, nominal 700 service minutes and 960 staffed counter minutes. Registration arrives every eight minutes and collection every twelve with a local burst at 09:24. Every fourth noninitial offer is a confirmed reservation, with selected check-ins before preference activation. |
| S02 no-shows | 4 | Two confirmed absences, one present reservation and one walk-in. |
| S03 priority pressure | 7 | An initial service, one older ordinary visit, and five overlapping verified administrative-priority visits. |
| S04 missed turn | 7 | A response at the exclusive deadline, one subsequent unanswered call, zero-delay verified returns and six ordinary competitors. |
| S05 late arrival | 9 | Admission at expiry, a separate spare-capacity admission, six ordinary competitors and a rejection at the one-hour limit. |
| S06 disruption | 5 | Close during a delayed call, restore, close during service, and explicitly resume the original attempt. An additional closure interrupts ordinary work while late recovery demand has earned progress. |
| S07 sequence clinic | 5 | The lowest booking number is absent. Two later numbers arrive in reverse order behind an active service. Another booking reaches the exact cutoff. |
| S08 closing | 8 | A closing burst, valid confirmed grace, rejection at the ordinary and grace cutoffs, and outstanding work at the fixed horizon. |

The fixture assumptions are synthetic. See the [report methodology and commands](REPLAY_REPORTS.md) and [observed results](REPLAY_RESULTS.md).
