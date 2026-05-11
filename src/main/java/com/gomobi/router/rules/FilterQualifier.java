package com.gomobi.router.rules;

import com.gomobi.router.common.constants.RoutingFilterStep;
import org.springframework.beans.factory.annotation.Qualifier;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Qualifier annotation for payment host filters.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Qualifier
public @interface FilterQualifier {

    RoutingFilterStep value() default RoutingFilterStep.MANDATE;

}
