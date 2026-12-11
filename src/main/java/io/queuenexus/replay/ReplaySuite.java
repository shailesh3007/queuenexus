package io.queuenexus.replay;

import io.queuenexus.replay.ReplayEngine.EventType;
import io.queuenexus.replay.ReplayEngine.Outcome;
import io.queuenexus.replay.ReplayScenario.Policy;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

/** Runs the approved fixed suite without starting the application. */
public final class ReplaySuite {
    static final List<String> SCENARIOS = IntStream.rangeClosed(1, 8).mapToObj(n -> "S0" + n).toList();

    private ReplaySuite() { }

    public static void main(String[] args) throws IOException {
        if (args.length < 1 || args.length > 2 || (args.length == 2 && !args[1].equals("--reverse"))) {
            throw new IllegalArgumentException("Usage: ReplaySuite OUTPUT_DIRECTORY [--reverse]");
        }
        Path output = Path.of(args[0]);
        Files.createDirectories(output);
        var scenarios = new ArrayList<>(SCENARIOS);
        var policies = new ArrayList<>(List.of(Policy.values()));
        if (args.length == 2) {
            Collections.reverse(scenarios);
            Collections.reverse(policies);
        }
        var engine = new ReplayEngine();
        var rows = new ArrayList<String>();
        for (String scenarioId : scenarios) {
            byte[] fixture;
            try (var stream = fixture(scenarioId)) {
                fixture = stream.readAllBytes();
            }
            var scenario = ReplayJson.read(new ByteArrayInputStream(fixture));
            if (!scenarioId.equals(scenario.scenarioId())) throw new IOException("Unexpected scenario ID: " + scenario.scenarioId());
            for (Policy policy : policies) {
                var result = engine.run(scenario, policy);
                var canonical = ReplayJson.canonical(result);
                Files.write(output.resolve(scenarioId + "-" + policy + ".json"), canonical);
                rows.add(summary(result, fixture, canonical));
            }
        }
        rows.sort(Comparator.naturalOrder());
        rows.addFirst("scenario\tversion\tpolicy\tfixture_sha256\thorizon\tevents\toffered\tarrived\tcompleted\tunfinished"
                + "\tnever_started\tfirst_decisions\toutput_sha256");
        Files.writeString(output.resolve("matrix.tsv"), String.join("\n", rows) + "\n");
    }

    static InputStream fixture(String id) {
        return Objects.requireNonNull(ReplaySuite.class.getResourceAsStream("/replay/scenarios/" + id + ".json"), id);
    }

    private static String summary(ReplayEngine.Result result, byte[] fixture, byte[] canonical) {
        var visits = result.visits();
        long arrived = visits.stream().filter(item -> item.arrivedAt() != null).count();
        long completed = visits.stream().filter(item -> item.outcome() == Outcome.COMPLETED).count();
        long unfinished = visits.stream().filter(item -> switch (item.outcome()) {
            case WAITING, ABSENT, CALLED, MISSED, IN_SERVICE, INTERRUPTED -> true;
            default -> false;
        }).count();
        long neverStarted = visits.stream().filter(item -> item.firstStartedAt() == null).count();
        var decisions = result.events().stream().filter(event -> event.type() == EventType.CALLED).limit(4)
                .map(event -> event.counterId() + ":" + event.visitId() + ":" + event.decisionReason()).toList();
        return "%s\t%d\t%s\t%s\t%s\t%d\t%d\t%d\t%d\t%d\t%d\t%s\t%s".formatted(result.scenarioId(),
                result.version(), result.policy(), sha256(fixture), result.horizon(), result.events().size(),
                visits.size(), arrived, completed, unfinished, neverStarted, String.join(",", decisions), sha256(canonical));
    }

    static String sha256(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
