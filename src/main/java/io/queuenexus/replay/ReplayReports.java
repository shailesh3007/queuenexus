package io.queuenexus.replay;

import io.queuenexus.policy.DispatchPolicy;
import io.queuenexus.policy.Recovery;
import io.queuenexus.replay.ReplayMetrics.Metrics;
import io.queuenexus.replay.ReplayScenario.Policy;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Standalone deterministic reports for the approved suite. */
public final class ReplayReports {
    private ReplayReports() { }

    record PolicyConfig(String policy, Integer bypassLimit, Integer missedThreshold, Integer lateThreshold,
                        long callGraceSeconds, long lateLimitSeconds, String counterOrder) { }
    record ManifestRow(String scenario, int fixtureVersion, String fixtureSha256, String canonicalSha256,
                       String metricsSha256, PolicyConfig policy, Instant origin, Instant horizon,
                       Long seed, String randomness) { }
    record Manifest(int version, int metricSchema, List<ManifestRow> runs, Map<String, String> reportSha256) { }
    record Execution(String javaRuntime, String javaVendor, String gitBaseline, boolean dirtyWorktree, String jarSha256) { }

    public static void main(String[] args) throws IOException {
        if ((args.length != 4 && args.length != 5) || !args[1].matches("[0-9a-f]{40}")
                || !List.of("true", "false").contains(args[2]) || !args[3].matches("[0-9a-f]{64}")
                || (args.length == 5 && !args[4].equals("--reverse"))) {
            throw new IllegalArgumentException("Usage: ReplayReports OUTPUT_DIRECTORY GIT_BASELINE DIRTY JAR_SHA256 [--reverse]");
        }
        write(Path.of(args[0]), args.length == 5);
        json(Path.of(args[0]).resolve("execution.json"), new Execution(Runtime.version().toString(),
                System.getProperty("java.vendor"), args[1], Boolean.parseBoolean(args[2]), args[3]));
    }

    static void write(Path directory, boolean reverse) throws IOException {
        Files.createDirectories(directory);
        var ids = new ArrayList<>(ReplaySuite.SCENARIOS);
        var policies = new ArrayList<>(List.of(Policy.values()));
        if (reverse) {
            Collections.reverse(ids);
            Collections.reverse(policies);
        }
        var engine = new ReplayEngine();
        var rows = new ArrayList<ManifestRow>();
        Map<String, Map<Policy, Metrics>> suite = new TreeMap<>();
        for (String id : ids) {
            byte[] fixture;
            try (var input = ReplaySuite.fixture(id)) {
                fixture = input.readAllBytes();
            }
            var scenario = ReplayJson.read(new ByteArrayInputStream(fixture));
            var results = new TreeMap<Policy, Metrics>();
            suite.put(id, results);
            for (Policy policy : policies) {
                var result = engine.run(scenario, policy);
                var metrics = ReplayMetrics.calculate(scenario, result);
                var path = directory.resolve(id + "-" + policy + "-metrics.json");
                json(path, metrics);
                results.put(policy, metrics);
                rows.add(new ManifestRow(id, scenario.version(), ReplaySuite.sha256(fixture),
                        ReplaySuite.sha256(ReplayJson.canonical(result)), hash(path), config(policy),
                        scenario.origin(), scenario.horizon(), scenario.seed(), "none"));
            }
        }
        rows.sort(Comparator.comparing(ManifestRow::scenario).thenComparing(row -> row.policy().policy()));
        writeComparison(directory, suite);
        var hashes = new TreeMap<String, String>();
        for (String name : List.of("comparison.csv", "visits.csv", "dispatch.csv", "report.md")) {
            hashes.put(name, hash(directory.resolve(name)));
        }
        json(directory.resolve("manifest.json"), new Manifest(1, ReplayMetrics.SCHEMA, rows, hashes));
    }

    private static PolicyConfig config(Policy policy) {
        return new PolicyConfig(policy.name(), policy == Policy.ARRIVAL_AWARE_FAIR ? DispatchPolicy.BYPASS_LIMIT : null,
                policy == Policy.FIFO ? null : Recovery.Kind.MISSED.threshold(),
                policy == Policy.FIFO ? null : Recovery.Kind.LATE.threshold(), DispatchPolicy.CALL_GRACE_SECONDS,
                Recovery.LATE_ADMISSION_LIMIT.toSeconds(), "fewest compatible services, then counter ID");
    }

    private static void writeComparison(Path directory, Map<String, Map<Policy, Metrics>> suite) throws IOException {
        var comparison = new StringBuilder("scenario,policy,offered,arrived,admitted,started,completed,arrived_unserved,unfinished,never_started,no_shows,"
                + "completed_per_hour,completed_offered_percent,completed_admitted_percent,ordinary_wait_n,ordinary_wait_p90_us,"
                + "ordinary_unserved_n,max_bypasses,protected_dispatches,violations,effective_utilization_percent,horizon_utilization_percent,"
                + "unavailable_percent,fair_minus_policy_ordinary_p90_us,fair_ordinary_p90_change_percent,"
                + "fair_minus_policy_completion_pp,fair_minus_policy_utilization_pp\n");
        var visits = new StringBuilder("scenario,policy,visit,service,origin,priority,disposition,first_reason,recovery,physical_us,eligible_us,call_to_start_us,unserved_us,outstanding_us\n");
        var dispatch = new StringBuilder("scenario,policy,attempt,visit,counter,reason,called_at,started_at,ended_at,disposition,recovery_use\n");
        var markdown = new StringBuilder("""
                # QueueNexus synthetic replay comparison

                All runs use the same offered cohort, fixture and half-open observation window within each scenario.
                These are synthetic replay results. They do not measure clinical outcomes, production load or scalability,
                or establish statistical significance. Bounded bypass protection does not guarantee a maximum wait.

                Waiting durations use integer microseconds in JSON and CSV. Means use three decimals and median
                averages the middle observations. P90 uses ascending nearest rank. Empty samples and zero denominators
                are N/A. First-start waits exclude never-started visits. Observed unserved wait ends at explicit disposition
                or the observation horizon. Eligible wait excludes called time, voluntary absence and loss of all compatible
                operational capacity. The fixed ordinary cohort consists of non-priority walk-ins.

                Completion rates use offered or admitted visits as named. Throughput uses completed unique visits per
                observation hour. Effective utilization is active time over active + interrupted + called + available idle.
                Horizon utilization divides active time by total observed counter time. Aggregates sum durations before
                dividing. Percentages are rounded to six decimal places. Rate differences use percentage points.

                | Scenario | Policy | Completed / offered | Unfinished | Ordinary P90 µs (n) | Ordinary arrived never started | Max bypass | Effective utilization % |
                | --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
                """);
        for (var entry : suite.entrySet()) {
            String id = entry.getKey();
            var fair = entry.getValue().get(Policy.ARRIVAL_AWARE_FAIR);
            for (Policy policy : Policy.values()) {
                var m = entry.getValue().get(policy);
                var c = m.counts();
                var w = m.waits().get("fixed-ordinary");
                var f = m.fairness();
                var u = m.establishment();
                Long p90 = w.physical().p90();
                Long fairP90 = fair.waits().get("fixed-ordinary").physical().p90();
                csv(comparison, id, policy, c.get("offered"), c.get("arrived"), c.get("admitted"), c.get("started"),
                        c.get("completed"), c.get("arrivedUnserved"), c.get("unfinished"), c.get("neverStarted"),
                        c.get("noShows"), m.completionsPerHour(), m.completedOffered().percent(), m.completedAdmitted().percent(),
                        w.physical().n(), p90, w.unserved().n(), f.maximum(), f.protectedDispatches(), f.violations(),
                        u.utilizationPercent(), u.horizonUtilizationPercent(), u.unavailablePercent(),
                        fairP90 == null || p90 == null ? null : fairP90 - p90, change(fairP90, p90),
                        difference(fair.completedOffered().percent(), m.completedOffered().percent()),
                        difference(fair.establishment().utilizationPercent(), u.utilizationPercent()));
                markdown.append(String.format(Locale.ROOT, "| %s | %s | %d / %d | %d | %s (%d) | %d | %d | %s |\n", id, policy,
                        c.get("completed"), c.get("offered"), c.get("unfinished"), value(p90), w.physical().n(),
                        w.unserved().n(), f.maximum(), value(u.utilizationPercent())));
                for (var v : m.visits()) csv(visits, id, policy, v.id(), v.service(), v.origin(), v.priority(),
                        v.disposition(), v.firstReason(), v.recoveryParticipant(), v.physicalWait(), v.eligibleWait(),
                        v.callToStart(), v.unservedWait(), v.outstandingWait());
                for (var a : m.attempts()) csv(dispatch, id, policy, a.attempt(), a.visit(), a.counter(), a.reason(),
                        a.calledAt(), a.startedAt(), a.endedAt(), a.disposition(), a.recoveryUse());
            }
        }
        markdown.append("\n## Arrival-Aware Fair against both baselines\n\n");
        for (var entry : suite.entrySet()) {
            var fair = entry.getValue().get(Policy.ARRIVAL_AWARE_FAIR);
            for (Policy policy : List.of(Policy.FIFO, Policy.STRICT_PRIORITY)) {
                var base = entry.getValue().get(policy);
                var comparisonWait = fair.waits().get("fixed-ordinary").physical().p90();
                var baseWait = base.waits().get("fixed-ordinary").physical().p90();
                Long delta = comparisonWait == null || baseWait == null ? null : comparisonWait - baseWait;
                markdown.append(String.format(Locale.ROOT,
                        "- %s vs %s — ordinary P90 %s µs, completion %s pp, effective utilization %s pp, maximum bypass %d vs %d.\n",
                        entry.getKey(), policy, value(delta),
                                value(difference(fair.completedOffered().percent(), base.completedOffered().percent())),
                                value(difference(fair.establishment().utilizationPercent(), base.establishment().utilizationPercent())),
                                fair.fairness().maximum(), base.fairness().maximum()));
            }
        }
        markdown.append("\nNegative ordinary P90 differences are shorter observed waits. Positive rate differences are higher rates. "
                + "The table includes unfavorable and neutral outcomes. Compare never-started and unfinished counts alongside served-only waits. "
                + "FIFO and Strict Priority have no enforced bypass guarantee. Keep each scenario's denominators separate.\n");
        Files.writeString(directory.resolve("comparison.csv"), comparison);
        Files.writeString(directory.resolve("visits.csv"), visits);
        Files.writeString(directory.resolve("dispatch.csv"), dispatch);
        Files.writeString(directory.resolve("report.md"), markdown);
    }

    static BigDecimal difference(BigDecimal fair, BigDecimal baseline) {
        return fair == null || baseline == null ? null : fair.subtract(baseline);
    }

    static BigDecimal change(Long fair, Long baseline) {
        return fair == null || baseline == null || baseline == 0 ? null
                : BigDecimal.valueOf(fair).subtract(BigDecimal.valueOf(baseline)).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(baseline), 6, RoundingMode.HALF_UP);
    }

    private static String value(Object value) {
        return value == null ? "N/A" : value instanceof BigDecimal decimal ? decimal.toPlainString() : value.toString();
    }

    private static void csv(StringBuilder output, Object... fields) {
        for (int index = 0; index < fields.length; index++) {
            if (index > 0) output.append(',');
            String text = value(fields[index]);
            if (text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r")) {
                output.append('"').append(text.replace("\"", "\"\"")).append('"');
            } else output.append(text);
        }
        output.append('\n');
    }

    private static void json(Path path, Object object) throws IOException {
        Files.write(path, ReplayJson.canonical(object));
    }

    private static String hash(Path file) throws IOException {
        return ReplaySuite.sha256(Files.readAllBytes(file));
    }
}
