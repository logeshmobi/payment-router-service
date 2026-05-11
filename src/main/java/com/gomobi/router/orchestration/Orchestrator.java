package com.gomobi.router.orchestration;

import com.gomobi.router.common.dto.request.RouterRequest;

/**
 * Interface for orchestrating routing operations.
 */
public interface Orchestrator {

    /**
     * Executes the routing process for the given request.
     * @param request the router request
     * @return the result of the routing
     */
    Object execute(RouterRequest request);

}
