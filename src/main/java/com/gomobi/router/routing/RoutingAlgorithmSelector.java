package com.gomobi.router.routing;

import com.gomobi.router.common.dto.request.RouterRequest;
import com.gomobi.router.common.constants.PaymentMethod;
import com.gomobi.router.common.constants.RoutingStrategy;
import com.gomobi.router.properties.RoutingProperties;
import com.gomobi.router.domain.Host;
import com.gomobi.router.domain.model.RoutingMethodConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Selector for routing algorithms based on payment method configuration.
 */
@Component
@Slf4j
public class RoutingAlgorithmSelector {

    private final Map<RoutingStrategy, RoutingAlgorithm> routingAlgorithmRegistry;
    private final RoutingProperties routingProperties;

    /**
     * Constructs the selector with properties and algorithms.
     *
     * @param routingProperties the routing properties
     * @param routingAlgorithms the list of algorithms
     */
    public RoutingAlgorithmSelector(RoutingProperties routingProperties, List<RoutingAlgorithm> routingAlgorithms) {
        this.routingProperties = routingProperties;
        this.routingAlgorithmRegistry = routingAlgorithms.stream()
                .collect(
                        Collectors.toMap(
                                RoutingAlgorithm::strategy,
                                Function.identity()
                        )
                );
    }

    /**
     * Selects a host using the appropriate algorithm for the request.
     *
     * @param request the router request
     * @param hosts   the candidate hosts
     * @return the selected host
     */
    public Host selectHost(RouterRequest request, List<Host> hosts) {
        PaymentMethod paymentMethod = request.getPaymentMethod();

        RoutingMethodConfig routingMethodConfig = routingProperties.getMethods().get(paymentMethod);
        if (routingMethodConfig == null) {
            throw new IllegalArgumentException("RoutingMethodConfig is null");
        }

        return routingAlgorithmRegistry.get(routingMethodConfig.getStrategy()).select(hosts);
    }
}
