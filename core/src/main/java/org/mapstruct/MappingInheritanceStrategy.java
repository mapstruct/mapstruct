/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct;

/**
 * Specifies how mapping methods inherit configuration from prototype methods.
 * <p>
 * Prototypes can be declared in the {@linkplain Mapper#config() mapper configuration} or any of its
 * {@linkplain MapperConfig#config() parent configurations}.
 *
 * @author Andreas Gudian
 */
public enum MappingInheritanceStrategy {
    /**
     * Inherit configuration from a prototype method only if the mapping method is annotated with
     * {@link InheritConfiguration} or {@link InheritInverseConfiguration}.
     */
    EXPLICIT,

    /**
     * Inherit the method-level forward configuration annotations automatically if source and target types of the
     * prototype method are assignable from the types of a given mapping method.
     */
    AUTO_INHERIT_FROM_CONFIG,

    /**
     * Inherit the method-level reverse configuration annotations automatically if source and target types of the
     * prototype method are assignable from the target and source types of a given mapping method.
     */
    AUTO_INHERIT_REVERSE_FROM_CONFIG,

    /**
     * Inherit the method-level forward and reverse configuration annotations automatically if source and target types
     * of the prototype method are assignable from the types of a given mapping method.
     */
    AUTO_INHERIT_ALL_FROM_CONFIG;
}
