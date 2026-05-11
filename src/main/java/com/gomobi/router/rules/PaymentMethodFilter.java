package com.gomobi.router.rules;

import com.gomobi.router.common.constants.PaymentMethod;
import com.gomobi.router.common.constants.Region;
import com.gomobi.router.common.constants.RoutingFilterStep;
import com.gomobi.router.common.dto.internal.FilterContext;
import com.gomobi.router.common.dto.request.RouterRequest;
import com.gomobi.router.domain.Host;
import com.gomobi.router.registry.PaymentProviderRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

import static com.gomobi.router.common.constants.PaymentMethod.PAYOUT;

/**
 * Filter that populates hosts based on payment method and region.
 */
@Component
@RequiredArgsConstructor
public class PaymentMethodFilter implements PaymentHostFilter{

    private final PaymentProviderRegistry paymentProviderRegistry;

    /**
     * Filters and populates hosts matching the payment method.
     * @param filterContext the filter context
     */
    @Override
    public void filter(FilterContext filterContext) {
        RouterRequest request = filterContext.request();
        PaymentMethod paymentMethod = request.getPaymentMethod();
        Region region = request.getRegion();

        List<Host> hostList = filterContext.filteredHosts();
        if (PAYOUT ==  paymentMethod) {
            Set<Host> allByRegionAndPaymentType = paymentProviderRegistry.getAllByRegionAndPaymentType(region, paymentMethod);
            hostList.addAll(allByRegionAndPaymentType);
        }
        else {
            hostList.addAll(paymentProviderRegistry.getAllByPaymentType(paymentMethod));
        }

    }

    @Override
    public RoutingFilterStep step() {
        return RoutingFilterStep.MANDATE;
    }
}
