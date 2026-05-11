package com.gomobi.router.domain.model;

import com.gomobi.router.common.constants.RoutingFilterStep;
import com.gomobi.router.common.constants.RoutingStrategy;
import lombok.Data;

import java.util.List;

/**
 * Configuration for routing methods, including the strategy and steps.
 */
@Data
public class RoutingMethodConfig {

    /**
     * The routing strategy to use.
     */
    private RoutingStrategy strategy;

    /**
     * The list of routing steps to execute.
     */
    private List<RoutingFilterStep> steps;

}