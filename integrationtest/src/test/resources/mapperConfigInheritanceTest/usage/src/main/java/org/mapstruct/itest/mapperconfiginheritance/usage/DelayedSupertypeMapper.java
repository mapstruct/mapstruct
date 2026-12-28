/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.itest.mapperconfiginheritance.usage;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.itest.mapperconfiginheritance.base.Payment;
import org.mapstruct.itest.mapperconfiginheritance.base.PaymentDto;

@Mapper(config = DelayedSupertypeMapper.Config.class)
public interface DelayedSupertypeMapper {

    PaymentDto map(Payment source);

    @MapperConfig(config = Parent.class)
    abstract class Config extends GeneratedBase {
    }

    @MapperConfig(mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    interface Parent {
    }
}
