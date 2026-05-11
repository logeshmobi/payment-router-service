package com.gomobi.router.service;

import com.gomobi.router.domain.Host;
import com.gomobi.router.registry.PaymentProviderRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service for managing host data operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HostDataService {

    private final PaymentProviderRegistry hostRegistry;

    /**
     * Updates the host information.
     * @param host the host to update
     */
    public void update(Host host){
        hostRegistry.updateHost(host);
    }

}
