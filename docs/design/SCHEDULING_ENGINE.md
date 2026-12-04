# Deterministic scheduling engine

Pure Java policy design for FR-006/012 and BR-003/004/009/010. Live policies are FIFO and ARRIVAL_AWARE_FAIR. STRICT_PRIORITY is replay-only. [Approved C-02](../planning/APPROVED_CONFLICT_RESOLUTIONS.md) · [Dispatch transaction](TRANSACTION_PROTOCOL.md)

## Inputs and outputs

`PolicyInput` includes evaluation UTC instant, approved policy/configuration, target counter ID, operation/occupancy and compatible service set, all relevant operational counters, active session and hold facts, waiting ticket facts and any verified very-early opportunities for the command. Ticket facts include visit/session/service, presence and live attempt state, booking mode/sequence, admission and ordinary order, earned reservation and priority category-entry keys, common age, capped ordinary entitlement, recovery kind/allowance and stable sequence. Include per-service missed/late progress, shared gate, and compatibility availability, derived from the same snapshot before ranking.

`Decision` contains selected visit or no selection, reason, effective rank, preferential or spare recovery classification, ordered bypass recipients, threshold crossings, selected recovery allowance, recovery/gate projection changes and deterministic explanation fields. All returned effects are data. Persistence and clocks are owned by the caller.

A valid waiting ticket is admitted, WAITING, PRESENT, has a current valid eligibility episode, belongs to a non-finalized session, and has neither a held interruption nor active assignment. Preserve valid admitted entitlement after cutoff and through establishment disruption. A claim must already have passed admission checks. Revalidate category entitlements independently. Absence, skipped state, invalid claim or expired preference does not make an otherwise unauthorized ticket dispatchable. Apply reconciliation hold and effective session constraints. Counter dispatch also requires OPEN/idle, configured compatibility and a valid session/counter service path. A recovery ticket can be present without qualifying preferentially. Under approved conditions it remains a spare candidate. Very early candidates are verified same-date/session reservation opportunities with valid claims still possible, never ordinary waiting demand.

## Deterministic ordering

Compare tuples left to right ascending. Category entry keys include their allocated stable sequence at entry. Use stable queue sequence for remaining ties. No randomly generated UUID can substitute for episode or queue order.

| Rank or policy | Ordering |
| --- | --- |
| Protected | Common valid `(episodeStartedAt, episodeSequence)`, then queue sequence. Earned protection beats preferred rank even after preference activation. |
| Verified priority | Priority-entry instant and stable category-entry sequence. |
| Earned reservation | For each service, pick a head by original booking sequence in sequence mode, preference entry time in window mode, then deterministic sequence. If concurrently eligible session groups use different modes, select the head of each service-session first. Compare resulting service heads across modes on preference-entry instant and stable sequence. |
| Preferential recovery | Applicable allowance, reached threshold and gate, then recovery-entry instant and stable sequence across both kinds and services. |
| Ordinary | Valid ordinary queue episode entry and stable sequence. Voluntary re-entry goes to the end of applicable ordinary order. |
| Opportunistic | Valid spare recovery or early claim by verified arrival, then stable verified-arrival sequence. Select only when higher-ranked eligible demand is absent. Verify early assignment's no-displacement guard. |
| Live FIFO and standard replay FIFO | Use earliest valid ordinary admission among compatible service heads. For a sequence service-session preserve initial eligible reservation order within its sequence candidate lane. Compare the sequence head and independent ordinary head by valid admission and stable sequence, then compare resulting compatible service-session heads. A voluntary re-entry uses its new ordinary order. No preferred overtaking. Standard replay FIFO disables preferential recovery; ordinary recovery re-entry remains. |
| Strict priority | Apply verified, earned reservation, qualifying recovery and ordinary order without an effective protected rank. Preserve applicable spare opportunities and maintain a separate observation of qualifying overtakes for comparisons. |

## Accounting pseudocode

```text
evaluate(input):
    rederive availability, eligible waiting and recovery demand
    rank compatible candidates according to selected policy
    if no candidate return NO_ELIGIBLE_CUSTOMER
    if rank is qualifying preferred and recovery is preferential when applicable:
        recipients = each compatible WAITING eligible ordinary ticket
                     whose common AgeKey precedes selected AgeKey
                     and whose effective ordinary entitlement is not protected
        report recipients in age order
        in advanced policy project increments and protection at threshold
    project own-service recovery changes using the selected effective category
    return selection and proposed effects without mutating input
```

The four approved preferred cases are VERIFIED_PRIORITY, RESERVATION_PREFERENCE, and preferential MISSED_TURN_RECOVERY or LATE_ARRIVAL_RECOVERY. FIFO_ORDER, FAIRNESS_PROTECTION, EARLY_SERVICE_AVAILABLE_CAPACITY, spare recovery and NO_ELIGIBLE_CUSTOMER contribute no bypasses. In strict replay, observe qualifying recipients against the same age and compatibility conditions. Track observed tallies without granting effective protection so repeated pressure is measurable. In advanced mode, compare the still-valid ordinary episode, exclude already protected targets, cap at threshold and record each event against dispatch and episode. Never apply rolled-back or duplicate events.

Common episode age begins on genuine eligibility (normal/early admission, walk-in, voluntary absence or missed return, late recovery, genuine service change). Preference and administrative category changes retain common age. Archive partial ordinary tallies on reservation activation, accrue no ordinary bypass while preferred, and carry earned protection. Preserve or restore recorded entitlement on involuntary requeue/correction/restart. A compensating correction links verifiable prior state and audit. It does not recompute historical events or create hypothetical bypasses.

## Recovery state

1. Track two counters per establishment/service, missed and late, with thresholds two and five, and one shared gate. Only valid present waiting recovery demands contribute. Demand includes valid recovery candidates waiting for the threshold, regardless of whether preferentially dispatchable yet.
2. If no compatible operational counter exists, freeze earned counters, gate and entitlement until service can operate. Busy OPEN counters keep service operational. No increments during freeze. Reset unused progress for a category only when its eligible demand genuinely ends and no approved preserved entitlement remains. Higher-ranked choices leave valid progress intact unless their effects end that demand. An overlapping session opening, closing or finalizing is not a reset by itself.
3. A committed own-service ordinary selection, including effective FAIRNESS_PROTECTION, advances each demanded category to its cap and opens the gate before a later preferential recovery. Preferred choices, failure and retries contribute nothing. An ordinary dispatch on a flexible counter advances its selected service only.
4. A selected recovery requires valid unused allowance, and for preferential rank the threshold and gate. Consume applicable allowance, reset that category, close the shared gate, and retain the other progress if valid demand remains. A spare recovery can proceed without higher-ranked eligible demand even if the gate is closed. It still consumes allowance and closes the gate. Do not interrupt physical work. No recovery automatic escalation or guaranteed service. Assign explicit unserved outcome at finalization.

**Example:** Registration missed progress = 2, late = 5, gate open. Late entered at 10:12, missed at 10:14. No protected, verified, or reserved demand exists. Dispatch late recovery, reset late to zero and close the gate. Preserve missed = 2. If ordinary registration is waiting, serve at least one compatible registration ordinary before missed preferential recovery. Ordinary collection on C1 does not reopen the registration gate. Without any higher eligible demand, missed may proceed as spare and still consumes its allowance.

When both categories have genuinely ended across the establishment/service and no entitlement remains preserved, clear unused progress and initialize an open gate for the next independent demand period. This is an empty-period reset under ED-14, not an ordinary dispatch credit and not an exception while either category still has demand. Temporary absence does not qualify as genuine exhaustion by itself, and absent visits cannot accrue or use credit. Disruption preserves valid progress and the gate. Shared accounting never transfers admission or tickets between sessions. Test a draining session beside a newly opened one, loss of only one category, a closed gate with temporarily absent demand, and a genuine end followed by new demand.

## Coordinated dispatch

Order requested OPEN idle counters by configured compatible service count and stable counter code. For each, evaluate the projection after previous tentative assignments, include new protection and gate updates, and exclude already-selected visits. Commit the whole operation or none. A normal Call Next progresses immediately for its target. No speculative batch delay or global matching claim. Test C1 serving both services and C2 registration only. For example, if C2 serves a preferred registration and a compatible ordinary registration reaches two bypasses, an available C1 in the same coordinated operation must see that protection before selecting the next customer. [Replay design](REPLAY_DESIGN.md) · [Verification](TEST_STRATEGY.md)
