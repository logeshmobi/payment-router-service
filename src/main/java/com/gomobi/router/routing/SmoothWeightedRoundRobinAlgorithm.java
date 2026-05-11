package com.gomobi.router.routing;

import com.gomobi.router.common.constants.RoutingStrategy;
import com.gomobi.router.domain.Host;
import com.gomobi.router.domain.model.VolumeSplitData;
import com.gomobi.router.registry.WeightStateRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Smooth Weighted Round-Robin (SWRR) routing algorithm implementation.
 *
 * <p>This algorithm distributes traffic across hosts proportionally to their configured
 * weights, while ensuring the selection sequence is as evenly spread as possible —
 * avoiding the bursty behaviour of naive weighted round-robin where a high-weight host
 * would be selected many times in a row before moving to the next.
 *
 * <h2>Algorithm</h2>
 * <p>Each host maintains a <em>current weight</em> that is adjusted on every selection
 * cycle using the following three steps:
 * <ol>
 *   <li><strong>Increase</strong> — every host's current weight is incremented by its
 *       configured (effective) weight.</li>
 *   <li><strong>Select</strong> — the host with the highest current weight is chosen.</li>
 *   <li><strong>Penalise</strong> — the selected host's current weight is reduced by the
 *       sum of all effective weights (total weight), so it does not dominate the next
 *       round.</li>
 * </ol>
 *
 * <h2>Example</h2>
 * <p>Given three hosts A(w=5), B(w=1), C(w=1), total weight = 7:
 * <pre>
 * Round | Before increase       | After increase        | Selected | After penalise
 * ------+-----------------------+-----------------------+----------+---------------
 *   1   | A=0,  B=0,  C=0      | A=5,  B=1,  C=1      | A        | A=-2, B=1,  C=1
 *   2   | A=-2, B=1,  C=1      | A=3,  B=2,  C=2      | A        | A=-4, B=2,  C=2
 *   3   | A=-4, B=2,  C=2      | A=1,  B=3,  C=3      | B        | A=1,  B=-4, C=3
 *   4   | A=1,  B=-4, C=3      | A=6,  B=-3, C=4      | A        | A=-1, B=-3, C=4
 *   5   | A=-1, B=-3, C=4      | A=4,  B=-2, C=5      | C        | A=4,  B=-2, C=-2
 *   6   | A=4,  B=-2, C=-2     | A=9,  B=-1, C=-1     | A        | A=2,  B=-1, C=-1
 *   7   | A=2,  B=-1, C=-1     | A=7,  B=0,  C=0      | A        | A=0,  B=0,  C=0
 * </pre>
 * <p>Over 7 rounds, A is selected 5 times and B, C once each — exactly matching
 * weights 5:1:1, without any consecutive burst longer than 2.
 *
 * <h2>State management</h2>
 * <p>Current weights are stored externally in {@link WeightStateRegistry} so they
 * survive across multiple calls and are shared if this bean is used concurrently.
 * Callers are responsible for ensuring thread safety of the registry if needed.
 *
 * <h2>Complexity</h2>
 * <ul>
 *   <li>Time: O(n) per selection where n = number of candidates.</li>
 *   <li>Space: O(n) for the per-call {@code hostVolumeSplitData} snapshot array.</li>
 * </ul>
 *
 * @see RoutingAlgorithm
 * @see WeightStateRegistry
 * @see VolumeSplitData
 */
@Component
@RequiredArgsConstructor
public class SmoothWeightedRoundRobinAlgorithm implements RoutingAlgorithm {

    /**
     * Registry that holds the mutable current-weight state for each host.
     *
     * <p>State is keyed by host ID and persists across invocations, which is what
     * gives the algorithm its "memory" of prior selections. The registry must be
     * pre-populated with a {@link VolumeSplitData} entry for every host that can
     * appear as a candidate; a missing entry will cause a runtime failure inside
     * {@link #select(List)}.
     */
    private final WeightStateRegistry weightStateRegistry;

    /**
     * Returns the routing strategy identifier for this algorithm.
     *
     * <p>Used by {@code DynamicRouterRuleEngine} to look up the correct algorithm
     * from the strategy map at route time, matching the {@code strategy} field
     * declared in {@code routing.yaml}.
     *
     * @return {@link RoutingStrategy#SMOOTH_WEIGHTED_ROUND_ROBIN}
     */
    @Override
    public RoutingStrategy strategy() {
        return RoutingStrategy.SMOOTH_WEIGHTED_ROUND_ROBIN;
    }

    /**
     * Selects one host from {@code candidates} using the smooth weighted round-robin
     * algorithm.
     *
     * <p>The method mutates the {@link VolumeSplitData} entries held in
     * {@link WeightStateRegistry} as a side effect — specifically the
     * {@code currentWeight} field of every candidate and the selected host.
     * This side effect is intentional: it is what makes subsequent calls produce a
     * smoothly distributed sequence rather than always picking the highest-weight host.
     *
     * <p><strong>Selection steps executed per call:</strong>
     * <ol>
     *   <li>For each candidate, fetch its {@link VolumeSplitData} from the registry.</li>
     *   <li>Add the host's effective {@code weight} to its {@code currentWeight}
     *       (the "increase" step).</li>
     *   <li>Accumulate {@code totalWeight} as the sum of all effective weights.</li>
     *   <li>Track which host has the highest {@code currentWeight} after the increase
     *       (the "select" step).</li>
     *   <li>Subtract {@code totalWeight} from the selected host's {@code currentWeight}
     *       (the "penalise" step), preventing it from monopolising future rounds.</li>
     *   <li>Return the candidate at the index of the selected host.</li>
     * </ol>
     *
     * @param candidates the non-null, non-empty list of hosts that have already passed
     *                   the filter chain; the list must not be modified by the caller
     *                   during this method's execution
     * @return the selected {@link Host}; never {@code null}
     * @throws IllegalArgumentException if {@code candidates} is null or empty
     *                                  (enforced by {@link RoutingAlgorithm#validate})
     * @throws IllegalStateException    if the registry has no weight state entry for
     *                                  any host in {@code candidates}
     */
    @Override
    public Host select(List<Host> candidates) {
        validate(candidates);

        /*
         * Snapshot array: holds the VolumeSplitData reference for each candidate in
         * index-aligned order. Avoids repeated registry lookups inside the single-pass
         * loop and makes the maxWeightIndex → candidate mapping straightforward.
         */
        VolumeSplitData[] hostVolumeSplitData = new VolumeSplitData[candidates.size()];

        double totalWeight = 0;      // sum of all effective weights — used in the penalise step
        double maxWeight = 0;        // highest currentWeight seen after the increase step
        int maxWeightIndex = 0;      // index of the host with the highest currentWeight

        for (int i = 0; i < candidates.size(); i++) {
            Host host = candidates.get(i);

            // Step 1 — fetch mutable state from the registry (shared across calls)
            VolumeSplitData data = weightStateRegistry.getWeightState(host.getId());

            // Step 2 — increase: add this host's effective weight to its running current weight
            double revisedWeight = data.getCurrentWeight() + data.getWeight();
            data.setCurrentWeight(revisedWeight);

            // Accumulate total weight for the penalise step after the loop
            totalWeight += data.getWeight();

            hostVolumeSplitData[i] = data;

            // Step 3 — track the candidate with the highest current weight so far
            if (maxWeight < revisedWeight) {
                maxWeight = revisedWeight;
                maxWeightIndex = i;
            }
        }

        // Step 4 — penalise: reduce the winner's current weight by the total weight.
        // This "drags" it back toward the centre so it does not dominate future rounds,
        // while still remaining ahead of hosts that were not selected.
        VolumeSplitData selectedHostData = hostVolumeSplitData[maxWeightIndex];
        selectedHostData.setCurrentWeight(selectedHostData.getCurrentWeight() - totalWeight);

        return candidates.get(maxWeightIndex);
    }
}