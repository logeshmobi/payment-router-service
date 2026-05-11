package com.gomobi.router.rules;

import com.gomobi.router.common.constants.RoutingFilterStep;
import com.gomobi.router.common.dto.internal.FilterContext;
import com.gomobi.router.domain.Host;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Filter that removes inactive hosts.
 */
@Component
public class ActiveHostFilter implements PaymentHostFilter {
    /**
     * Filters out inactive hosts.
     * @param filterContext the filter context
     */
    @Override
    public void filter(FilterContext filterContext) {
        List<Host> hostList = filterContext.filteredHosts();

        if (hostList == null || hostList.isEmpty()){
            return;
        }

        hostList.removeIf(host -> !host.isActive());
    }

    /**
     * Returns the routing step for this filter.
     * @return ACTIVE_HOST
     */
    @Override
    public RoutingFilterStep step() {
        return RoutingFilterStep.ACTIVE_HOST;
    }
}
