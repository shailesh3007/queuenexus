package io.queuenexus.policy;

import java.time.Duration;
import java.util.Set;

/** Per-service recovery projection shared by persistence and replay. */
public final class Recovery {
    public static final Duration LATE_ADMISSION_LIMIT = Duration.ofHours(1);
    private Recovery() { }

    public enum Kind {
        MISSED(2), LATE(5);

        private final int threshold;

        Kind(int threshold) {
            this.threshold = threshold;
        }

        public int threshold() {
            return threshold;
        }
    }

    public record Demand(boolean operational, Set<Kind> eligible, Set<Kind> retained, boolean temporarilyAbsent) {
        public Demand {
            eligible = Set.copyOf(eligible);
            retained = Set.copyOf(retained);
        }

        public Demand(boolean operational, Set<Kind> eligible, Set<Kind> retained) {
            this(operational, eligible, retained, false);
        }
    }

    public record State(int missed, int late, boolean gateOpen, boolean frozen) {
        public static final State INITIAL = new State(0, 0, true, false);

        public State normalize(Demand demand) {
            if (!demand.operational()) {
                return new State(missed, late, gateOpen, true);
            }
            boolean keepsMissed = demand.retained().contains(Kind.MISSED) || demand.eligible().contains(Kind.MISSED);
            boolean keepsLate = demand.retained().contains(Kind.LATE) || demand.eligible().contains(Kind.LATE);
            return new State(keepsMissed ? missed : 0, keepsLate ? late : 0,
                    gateOpen || (!keepsMissed && !keepsLate && !demand.temporarilyAbsent()), false);
        }

        public boolean qualifies(Kind kind) {
            return !frozen && gateOpen && (kind == Kind.MISSED ? missed : late) >= kind.threshold();
        }

        public State ordinary(Demand demand) {
            State current = normalize(demand);
            if (current.frozen || demand.eligible().isEmpty()) {
                return current;
            }
            return new State(advance(current.missed, Kind.MISSED, demand),
                    advance(current.late, Kind.LATE, demand), true, false);
        }

        public State used(Kind kind) {
            return new State(kind == Kind.MISSED ? 0 : missed, kind == Kind.LATE ? 0 : late, false, frozen);
        }

        private static int advance(int value, Kind kind, Demand demand) {
            return demand.eligible().contains(kind) ? Math.min(kind.threshold(), value + 1) : value;
        }
    }

    public record Service(State state, Demand demand) {
        public State effective() {
            return state.normalize(demand);
        }

        public State afterDispatch(DispatchPolicy.Decision decision) {
            if (decision.ticketId() == null) return state;
            if (decision.recoveryUse() != null) return state.used(decision.recoveryUse().kind());
            return switch (decision.reason()) {
                case FIFO_ORDER, FAIRNESS_PROTECTION -> state.ordinary(demand);
                default -> state;
            };
        }
    }
}
