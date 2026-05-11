package com.gomobi.router.rules;

import com.gomobi.router.common.constants.PaymentMethod;
import com.gomobi.router.common.constants.RoutingFilterStep;
import com.gomobi.router.common.dto.internal.FilterContext;
import com.gomobi.router.common.dto.request.RouterRequest;
import com.gomobi.router.domain.Host;
import com.gomobi.router.properties.RoutingProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Engine for executing routing filters dynamically based on configuration.
 */
@Component
@Slf4j
public class RoutingFilterEngine {

    private final RoutingProperties routingProperties;
    private final Map<RoutingFilterStep, PaymentHostFilter> filtersByStep;

    /**
     * Constructs the engine with properties and filters.
     * @param routingProperties the routing properties
     * @param paymentHostFilters the list of filters
     */
    public RoutingFilterEngine(RoutingProperties routingProperties, List<PaymentHostFilter> paymentHostFilters) {
        this.filtersByStep = paymentHostFilters.stream()
                .collect(Collectors.toMap(
                        PaymentHostFilter::step,
                        Function.identity()
                ));
        this.routingProperties = routingProperties;
    }

    /**
     * Executes the routing filters for the request.
     * @param request the router request
     * @return the filtered list of hosts
     */
    public List<Host> executeRoutingFilters(RouterRequest request) {
        PaymentMethod paymentMethod = request.getPaymentMethod();
        List<RoutingFilterStep> methodRoutingFilterSteps = routingProperties.getMethods()
                .get(paymentMethod)
                .getSteps();

        FilterContext filterContext = new FilterContext(request, new CopyOnWriteArrayList<>());
        for (RoutingFilterStep step : methodRoutingFilterSteps) {
            filtersByStep.get(step).filter(filterContext);
        }

        return filterContext.filteredHosts();
    }

}
