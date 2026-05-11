package com.gomobi.router.rules;

import com.gomobi.router.common.constants.RoutingFilterStep;
import com.gomobi.router.common.dto.internal.FilterContext;
import org.springframework.stereotype.Component;

/**
 * Filter that removes hosts with low stability.
 */
@Component
public class StabilityFilter implements PaymentHostFilter {

    private static final double MIN_STABILITY_THRESHOLD = 0.7;

    /**
     * Filters hosts based on stability threshold.
     * @param filterContext the filter context
     */
    @Override
    public void filter(FilterContext filterContext) {
        filterContext.filteredHosts().removeIf(host -> host.getStability() < MIN_STABILITY_THRESHOLD);
    }

    @Override
    public RoutingFilterStep step() {
        return RoutingFilterStep.STABILITY;
    }
}
