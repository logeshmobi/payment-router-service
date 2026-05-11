package com.gomobi.router.rules;


import com.gomobi.router.common.constants.RoutingFilterStep;
import com.gomobi.router.common.dto.internal.FilterContext;

/**
 * Interface for filters that process payment hosts.
 */
public interface PaymentHostFilter {

    /**
     * Applies the filter to the context.
     * @param filterContext the filter context
     */
    void filter(FilterContext filterContext);
    
    /**
     * Returns the routing step for this filter.
     * @return the step
     */
    RoutingFilterStep step();

}
