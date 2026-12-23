/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct;

/**
 * Strategy for dealing with automatic {@link String} to {@link Enum} conversions.
 *
 * @since 1.7
 */
public enum StringToEnumMappingStrategy {

    /**
     * Automatic {@link String} to {@link Enum} conversion (using {@link Enum#valueOf(Class, String)}) is allowed.
     */
    ALLOW_MAPPING,

    /**
     * Automatic {@link String} to {@link Enum} conversion is disallowed. A compile-time error is reported unless an
     * explicit mapping method is provided.
     */
    DISALLOW_MAPPING;
}
