package com.gomobi.router.registry;

import com.gomobi.router.common.constants.PaymentMethod;
import com.gomobi.router.common.constants.Region;
import com.gomobi.router.domain.Host;
import com.gomobi.router.properties.HostProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of the payment provider registry.
 * Manages hosts organized by region and payment method.
 */
@Repository
@Slf4j
public class InMemoryPaymentProviderRegistry implements PaymentProviderRegistry {

    private final Map<Region, Set<Host>> hostsByRegion = new ConcurrentHashMap<>();
    private final Map<PaymentMethod, Set<Host>> hostsByPaymentType = new ConcurrentHashMap<>();
    private final Map<Region, Map<PaymentMethod, Set<Host>>> hostsByRegionAndPaymentType = new ConcurrentHashMap<>();
    private final Set<Host> hosts;

    /**
     * Constructs the registry with hosts from properties.
     * @param hostProperty the host properties
     */
    public InMemoryPaymentProviderRegistry(HostProperty hostProperty) {
        this.hosts = hostProperty.getHosts();

        for (Host host : hosts) {
            hostsByRegion.computeIfAbsent(
                            host.getRegion(),
                            k -> new HashSet<>()
                    )
                    .add(host);

            hostsByPaymentType.computeIfAbsent(
                    host.getPaymentMethod(),
                            k -> new HashSet<>()
            ).add(host);
        }

        for (Map.Entry<Region, Set<Host>> entry : hostsByRegion.entrySet()) {
            Region region = entry.getKey();
            Set<Host> hostSet = entry.getValue();

            Map<PaymentMethod, Set<Host>> paymentTypeMap = hostSet.stream()
                    .collect(Collectors.groupingBy(
                            Host::getPaymentMethod,
                            Collectors.toSet()
                    ));

            hostsByRegionAndPaymentType.computeIfAbsent(
                    region,
                    k -> new ConcurrentHashMap<>()
            ).putAll(paymentTypeMap);
        }
    }

    /**
     * Gets all hosts.
     * @return set of all hosts
     */
    @Override
    public Set<Host> getAll() {
        return hosts;
    }

    /**
     * Gets all hosts by region.
     * @param region the region
     * @return set of hosts in the region
     */
    @Override
    public Set<Host> getAllByRegion(Region region) {
        return Optional.ofNullable(hostsByRegion.get(region))
                .orElseThrow(() -> new RuntimeException("No host found for region " + region));
    }

    /**
     * Gets all hosts by payment type.
     * @param paymentMethod the payment method
     * @return set of hosts for the payment method
     */
    @Override
    public Set<Host> getAllByPaymentType(PaymentMethod paymentMethod) {
        return Optional.ofNullable(hostsByPaymentType.get(paymentMethod))
                .orElseThrow(() -> new RuntimeException("No host found for payment type " + paymentMethod));
    }

    /**
     * Gets all hosts by region and payment type.
     * @param region the region
     * @param paymentMethod the payment method
     * @return set of hosts matching both
     */
    @Override
    public Set<Host> getAllByRegionAndPaymentType(Region region, PaymentMethod paymentMethod) {
        Map<PaymentMethod, Set<Host>> byRegion = Optional.ofNullable(hostsByRegionAndPaymentType.get(region))
                .orElseThrow(() -> new RuntimeException("No host found for region " + region));

        return Optional.ofNullable(byRegion.get(paymentMethod))
                .orElseThrow(() -> new RuntimeException("No host found for payment type " + paymentMethod));

    }

    @Override
    public boolean addHost(Host host) {
        return false;
    }

    @Override
    public boolean removeHost(Host host) {
        return false;
    }

    @Override
    public boolean updateHost(Host host) {
        return false;
    }
}
