package com.gomobi.router.rules;

import com.gomobi.router.common.constants.RoutingFilterStep;
import com.gomobi.router.common.dto.internal.FilterContext;
import org.springframework.stereotype.Component;

/**
 * Filter for success rate.
 * Not implemented yet.
 */
@Component
public class SuccessRateFilter implements PaymentHostFilter {
    @Override
    public void filter(FilterContext filterContext) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public RoutingFilterStep step() {
        return RoutingFilterStep.SUCCESS_RATE;
    }
}
