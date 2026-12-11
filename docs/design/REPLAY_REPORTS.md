# S05 comparative reports

Run from the repository root with Java 21. The report entry point uses the approved fixtures and replay policy without starting Spring, MySQL, or any external service.

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
mvn -o -DskipTests package
out=$(mktemp -d /tmp/queuenexus-metrics.XXXXXX)
jar=target/queuenexus-0.1.0-SNAPSHOT.jar
unzip -q "$jar" -d "$out/package"
cp="$out/package/BOOT-INF/classes:$out/package/BOOT-INF/lib/*"
head=$(git rev-parse HEAD)
dirty=false
if [ -n "$(git status --porcelain --untracked-files=normal)" ]; then dirty=true; fi
jar_sha=$(sha256sum "$jar" | cut -d ' ' -f1)
java -Duser.language=en -Duser.country=US -cp "$cp" io.queuenexus.replay.ReplayReports "$out/forward" "$head" "$dirty" "$jar_sha"
java -Duser.language=tr -Duser.country=TR -cp "$cp" io.queuenexus.replay.ReplayReports "$out/reverse" "$head" "$dirty" "$jar_sha" --reverse
diff -qr --exclude=execution.json "$out/forward" "$out/reverse"
(cd "$out/forward" && sha256sum *-metrics.json comparison.csv visits.csv dispatch.csv report.md manifest.json)
```

The repository holds source, fixtures, expected-value tests and reproduction instructions. The command regenerates 24 JSON metrics files, a comparison CSV, visit CSV, dispatch-attempt CSV, Markdown report and deterministic manifest. The manifest hashes fixture bytes, canonical replay results, metrics and report outputs and records policy settings, horizon and fixture version. Execution metadata records the Java runtime, Git baseline, dirty status and actual packaged JAR hash separately. The baseline identifies the starting commit even when the generated package includes local changes.

See the [synthetic results summary](REPLAY_RESULTS.md) for the observed comparisons and accepted fingerprints. The [canonical suite commands](REPLAY_SUITE.md) also regenerate the event streams and terminal states used to verify these reports.

## Interpretation and units

Use the fixed fixture definition for origin, service and verified administrative priority. The ordinary comparison cohort is non-priority walk-ins. The dynamic first-start reason and recovery participation are separate breakdowns. Durations are integer microseconds, mean rounds to three decimals, median averages the middle values, and P90 is nearest rank. An empty sample or undefined rate is `null` in JSON and N/A in the flat reports. Count customer wait only from observed arrival. For first-start eligible wait, compatible busy capacity counts while open, while called time, absence and loss of compatible dispatchable capacity do not. A released or missed attempt cannot add a second first-start observation.

Completion rates divide unique completions by offered or admitted visits as named. Throughput divides unique completions by observation hours. Reconcile each offered visit to one disposition. Never-started and arrived-unserved are overlapping analytical counts. Rejected admissions, confirmed no-shows and ended visits are excluded from active unfinished work. No-show status requires an expired, unarrived confirmation during observation. A reservation arrival at or after its scheduled preference start and strictly before original expiry is counted within its on-time admission entitlement, including valid grace. Fixture terms carry the deadline and preference start and do not provide a separate window-end timestamp.

For a counter, partition the horizon into active service, held interruption, called, available idle and unavailable, in that precedence. Available idle with compatible waiting demand is recorded separately as a subset. Effective utilization is active divided by active plus interrupted plus called plus idle. Horizon utilization and unavailability use the full observed counter horizon. Aggregate percentages use summed durations. A counter with zero effective time has N/A effective utilization. An occupied interrupted counter retains blocked time even when closed.

Fairness reconstructs compatible ordinary episodes and qualifying overtakes from events. Tests compare the reconstruction with emitted bypass records. The observer counts actual qualifying overtakes beyond the policy limit if they occur. Sequence claims earn preference at check-in. Time-window claims use the later of check-in and preference start. Strict Priority counts threshold crossings without enforcing protection. FIFO has no preferred overtaking. Only Arrival-Aware Fair reports enforced protection violations. Recovery waits run from entry to first start, explicit episode resolution, or the horizon. There are separate counts for recovery episodes, visits, dispatches, genuine starts and completions, and unfinished work.

All results are synthetic. Compare trade-offs within each scenario and use the associated sample and outcome counts. These results do not measure clinical effectiveness, production load or scalability, or statistical significance. Bounded bypass protection is no maximum-wait guarantee.
