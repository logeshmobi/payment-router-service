package com.gomobi.router.rules;

import com.gomobi.router.common.constants.RoutingFilterStep;
import com.gomobi.router.common.dto.internal.FilterContext;
import org.springframework.stereotype.Component;

/**
 * Filter that removes hosts with insufficient available balance.
 */
@Component
public class AvailableBalanceFilter implements PaymentHostFilter {
    /**
     * Filters hosts based on available balance vs request amount.
     * @param filterContext the filter context
     */
    @Override
    public void filter(FilterContext filterContext) {

        filterContext.filteredHosts().removeIf(host -> filterContext.request().getAmount() > host.getAvailableBalance());

    }

    @Override
    public RoutingFilterStep step() {
        return RoutingFilterStep.AVAILABLE_BALANCE;
    }
}
