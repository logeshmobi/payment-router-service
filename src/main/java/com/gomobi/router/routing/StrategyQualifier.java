package com.gomobi.router.routing;

import com.gomobi.router.common.constants.RoutingStrategy;
import org.springframework.beans.factory.annotation.Qualifier;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Qualifier annotation for routing strategies.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Qualifier
public @interface StrategyQualifier {

    RoutingStrategy value() default RoutingStrategy.SMOOTH_WEIGHTED_ROUND_ROBIN;

}
