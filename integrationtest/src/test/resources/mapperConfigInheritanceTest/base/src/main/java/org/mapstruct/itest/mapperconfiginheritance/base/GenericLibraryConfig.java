/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.itest.mapperconfiginheritance.base;

import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;

@MapperConfig(config = GenericLibraryConfig.Parent.class)
public interface GenericLibraryConfig {

    @MapperConfig(mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    interface Parent<S extends Payment, T extends PaymentDto> {
        @Mapping(target = "paymentId", source = "id")
        T template(S source);
    }
}
