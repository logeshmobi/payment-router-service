package com.gomobi.router.routing;

import com.gomobi.router.common.constants.RoutingStrategy;
import com.gomobi.router.domain.Host;

import java.util.List;

/**
 * Interface for routing algorithms that select hosts from candidates.
 */
public interface RoutingAlgorithm {

    /**
     * Selects a host from the candidates.
     * @param candidates the list of candidate hosts
     * @return the selected host
     */
    Host select(
            List<Host> candidates
    );

    /**
     * Returns the routing strategy of this algorithm.
     * @return the strategy
     */
    RoutingStrategy strategy();

    /**
     * Validates the candidates list.
     * @param candidates the list to validate
     */
    default void validate(
            List<Host> candidates
    ){

        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("candidates must not be null or empty");
        }
    }

}
/*
* RoundRobinStrategy
├── WeightedRoundRobinStrategy
├── SmoothWeightedRoundRobinStrategy
└── WeightedRandomStrategy*/