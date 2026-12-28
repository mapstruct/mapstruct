/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig.shared;

import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@MapperConfig
public interface BoundedConfig<S extends PaymentSource, T extends PaymentTarget> {
    @Mapping(target = "paymentId", source = "id")
    T template(S source);
}
