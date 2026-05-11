package com.gomobi.router.api;

import com.gomobi.router.common.dto.request.RouterRequest;
import com.gomobi.router.orchestration.PaymentRoutingOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for payment routing operations.
 * Handles requests to route payments to appropriate hosts.
 */
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v1/payment-routing")
public class PaymentRoutingController {

    private final PaymentRoutingOrchestrator paymentRoutingOrchestrator;

    /**
     * Routes a payment based on the provided request.
     * @param request the router request containing payment details
     * @return ResponseEntity with the selected host
     */
    @PostMapping("/route")
    public ResponseEntity<?> routePayment(
            @RequestBody RouterRequest request
    ) {
        long initiateAt = System.currentTimeMillis();
        Object selectedHost = paymentRoutingOrchestrator.execute(request);
        log.info("Payment routing executed in {} ms", System.currentTimeMillis() - initiateAt);
        return ResponseEntity.ok(selectedHost);
    }

}
