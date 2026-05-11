package com.gomobi.router.properties;

import com.gomobi.router.common.constants.PaymentMethod;
import com.gomobi.router.domain.model.RoutingMethodConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Configuration properties for routing methods.
 * Maps payment methods to their routing configurations.
 */
@Component
@Data
@ConfigurationProperties(prefix = "routing")
public class RoutingProperties {

    /**
     * Map of payment methods to routing method configs.
     */
    private final Map<PaymentMethod, RoutingMethodConfig> methods;

}