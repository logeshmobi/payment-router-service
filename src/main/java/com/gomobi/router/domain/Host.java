package com.gomobi.router.domain;

import com.gomobi.router.common.constants.Currency;
import com.gomobi.router.common.constants.PaymentMethod;
import com.gomobi.router.common.constants.Region;
import lombok.Data;

import java.util.Set;

/**
 * Represents a payment host in the routing system.
 * Contains all relevant information for routing decisions.
 */
@Data
public class Host {
    private String id;
    private Region region;
    private PaymentMethod paymentMethod;
    private String hostName;
    private boolean active;
    private double stability;
    private double availableBalance;
    private double minAmount;
    private double maxAmount;
    private double successRate;
    private double mdrRate;
    private double weight;
    private Set<Currency> supportedCurrencies;
    private int priority;
}
