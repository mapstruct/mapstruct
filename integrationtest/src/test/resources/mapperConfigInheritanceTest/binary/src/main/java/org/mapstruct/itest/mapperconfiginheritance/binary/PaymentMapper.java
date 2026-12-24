/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.itest.mapperconfiginheritance.binary;

import org.mapstruct.Mapper;
import org.mapstruct.itest.mapperconfiginheritance.base.GenericLibraryConfig;
import org.mapstruct.itest.mapperconfiginheritance.base.Payment;
import org.mapstruct.itest.mapperconfiginheritance.base.PaymentDto;

@Mapper(config = GenericLibraryConfig.class)
public interface PaymentMapper {

    PaymentDto map(Payment source);
}
