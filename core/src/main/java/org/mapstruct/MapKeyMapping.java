/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Configures an explicit key mapping for a map-to-map mapping method.
 * The source and target constants refer to the respective map key types.
 * Keys without an explicit mapping are mapped using the normal key conversion.
 */
@Repeatable(MapKeyMappings.class)
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.METHOD)
public @interface MapKeyMapping {

    /**
     * @return The source map key.
     */
    String source();

    /**
     * @return The replacement target map key.
     */
    String target();
}
