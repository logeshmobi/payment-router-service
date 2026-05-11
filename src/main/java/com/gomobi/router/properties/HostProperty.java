package com.gomobi.router.properties;

import com.gomobi.router.domain.Host;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Configuration properties for hosts.
 * Loads the set of hosts from application properties.
 */
@Component
@Data
@ConfigurationProperties(prefix = "app")
public class HostProperty {
    /**
     * The set of configured hosts.
     */
    private final Set<Host> hosts;

}
