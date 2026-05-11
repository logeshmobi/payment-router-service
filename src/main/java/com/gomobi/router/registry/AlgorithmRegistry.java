package com.gomobi.router.registry;

/**
 * Registry interface for managing algorithm data.
 * @param <T> the type of data
 */
public interface AlgorithmRegistry<T> {

    /**
     * Creates new data.
     * @param data the data to create
     */
    void create(T data);

    /**
     * Gets the weight state for a host.
     * @param hostId the host ID
     * @return the weight state
     */
    T getWeightState(String hostId);

    /**
     * Updates the data.
     * @param data the data to update
     */
    void updateDate(T data);

    /**
     * Deletes the data.
     * @param data the data to delete
     */
    void deleteData(T data);

}
