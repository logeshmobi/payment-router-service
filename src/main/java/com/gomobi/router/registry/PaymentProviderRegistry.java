package com.gomobi.router.registry;

import com.gomobi.router.common.constants.PaymentMethod;
import com.gomobi.router.common.constants.Region;
import com.gomobi.router.domain.Host;

import java.util.Set;

/**
 * Interface for managing payment provider hosts.
 */
public interface PaymentProviderRegistry {

    /**
     * Retrieves all hosts.
     * @return set of all hosts
     */
    Set<Host> getAll();

    /**
     * Retrieves hosts by region.
     * @param region the region
     * @return set of hosts in the region
     */
    Set<Host> getAllByRegion(Region region);

    /**
     * Retrieves hosts by payment type.
     * @param paymentMethod the payment method
     * @return set of hosts for the payment method
     */
    Set<Host> getAllByPaymentType(PaymentMethod paymentMethod);

    /**
     * Retrieves hosts by region and payment type.
     * @param region the region
     * @param paymentMethod the payment method
     * @return set of hosts matching both
     */
    Set<Host> getAllByRegionAndPaymentType(Region region, PaymentMethod paymentMethod);
    
    boolean addHost(Host host);
    boolean removeHost(Host host);
    boolean updateHost(Host host);
    
}
