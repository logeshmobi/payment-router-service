package com.gomobi.router.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Data class representing volume split information for a host.
 */
@Data
@AllArgsConstructor
public class VolumeSplitData {
    /**
     * The ID of the host.
     */
    private String hostId;
    /**
     * The weight of the host.
     */
    private double weight;
    /**
     * The current weight in the algorithm.
     */
    private double currentWeight;
}
