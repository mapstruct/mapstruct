/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.itest.mapperconfiginheritance.usage;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.itest.mapperconfiginheritance.base.Payment;
import org.mapstruct.itest.mapperconfiginheritance.base.PaymentDto;

@Mapper(config = DelayedMapper.Config.class)
public interface DelayedMapper {

    PaymentDto map(Payment source);

    @MapperConfig(config = GeneratedParent.class)
    interface Config {
    }

}
