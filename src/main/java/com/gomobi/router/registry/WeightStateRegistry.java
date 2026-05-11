package com.gomobi.router.registry;

import com.gomobi.router.domain.Host;
import com.gomobi.router.domain.model.VolumeSplitData;
import com.gomobi.router.properties.HostProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Registry for managing weight states of hosts.
 */
@Component
@Slf4j
public class WeightStateRegistry implements AlgorithmRegistry<VolumeSplitData> {

    private final Map<String, VolumeSplitData> registry;

    /**
     * Initializes the registry with hosts from properties.
     * @param hostProperty the host properties
     */
    public WeightStateRegistry(HostProperty hostProperty) {
        Set<Host> hosts = hostProperty.getHosts();
        this.registry = hosts.stream()
                .collect(Collectors.toMap(
                                Host::getId,
                                host -> new VolumeSplitData(host.getId(), host.getWeight(), host.getWeight())
                        )
                );

        log.info("WeightStateRegistry created\n{}", registry);
    }

    @Override
    public void create(VolumeSplitData data) {
        registry.putIfAbsent(data.getHostId(), data);
    }

    @Override
    public VolumeSplitData getWeightState(String hostId) {
        VolumeSplitData data = registry.get(hostId);
        if (data == null) {
            throw new IllegalArgumentException("Host " + hostId + " not found");
        }
        return data;
    }

    @Override
    public void updateDate(VolumeSplitData data) {

    }

    @Override
    public void deleteData(VolumeSplitData data) {

    }
}
