package com.gomobi.router.orchestration;

import com.gomobi.router.common.dto.request.RouterRequest;
import com.gomobi.router.common.constants.Region;
import com.gomobi.router.domain.Host;
import com.gomobi.router.routing.RoutingAlgorithmSelector;
import com.gomobi.router.rules.RoutingFilterEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.gomobi.router.common.constants.PaymentMethod.*;
import com.gomobi.router.common.constants.PaymentMethod;

/**
 * Orchestrator for payment routing.
 * Handles the execution of filters and selection of hosts.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentRoutingOrchestrator implements Orchestrator{

    private final RoutingFilterEngine routingFilterEngine;
    private final RoutingAlgorithmSelector routingAlgorithmSelector;

    /**
     * Executes the payment routing process.
     * @param request the router request
     * @return the selected host
     */
    @Override
    public Object execute(RouterRequest request) {
        validateRequest(request);
        List<Host> candidateHosts = routingFilterEngine.executeRoutingFilters(request);

        if (candidateHosts.isEmpty()) {
            throw new IllegalArgumentException("No matching hosts found");
        }

        Host selectedHost = routingAlgorithmSelector.selectHost(request, candidateHosts);

        if (selectedHost != null && request.getPaymentMethod() == PAYOUT) {
            double availableBalance = selectedHost.getAvailableBalance();
            double requestAmount = request.getAmount();
            double revisedBalance = availableBalance - requestAmount;
            log.info(
                    "Host : {}, Available balance : {}, Request amount : {}, Revised Balance : {}",
                    selectedHost.getHostName(),
                    availableBalance,
                    requestAmount,
                    revisedBalance
            );
            selectedHost.setAvailableBalance(revisedBalance);
        }

        return selectedHost;
    }

    /**
     * Validates the router request.
     * @param request the request to validate
     */
    private void validateRequest(RouterRequest request) {
        PaymentMethod paymentMethod = request.getPaymentMethod();
        Region region = request.getRegion();
        double amount = request.getAmount();

        if (paymentMethod == null) {
            throw new NullPointerException("paymentMethod is null");
        }

        if (PAYOUT == paymentMethod &&  (region == null || amount <= 0)) {
            throw new NullPointerException("Invalid paymentMethod or region or amount");
        }

    }
}
