package com.gomobi.router.common.dto.internal;
import com.gomobi.router.common.dto.request.RouterRequest;
import com.gomobi.router.domain.Host;

import java.util.List;

/**
 * Record representing the context for filtering hosts during routing.
 * @param request the router request
 * @param filteredHosts the list of filtered hosts
 */
public record FilterContext(RouterRequest request, List<Host> filteredHosts) {
}