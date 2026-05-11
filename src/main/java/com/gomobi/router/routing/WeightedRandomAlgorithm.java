package com.gomobi.router.routing;

import com.gomobi.router.common.constants.RoutingStrategy;
import com.gomobi.router.domain.Host;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Weighted random routing algorithm.
 * Currently not implemented.
 */
@Component
public class WeightedRandomAlgorithm implements RoutingAlgorithm {

    @Override
    public RoutingStrategy strategy() {
        return RoutingStrategy.WEIGHTED_RANDOM;
    }

    @Override
    public Host select(List<Host> candidates) {
        return null;
    }
}
