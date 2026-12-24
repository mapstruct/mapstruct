/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedTarget;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@Mapper(config = TwoStepGenericMappings.Config.class)
public interface DetailedFirstMapper {

    @InheritConfiguration(name = "withDescription")
    DetailedTarget mapDetailed(DetailedSource source);

    @InheritConfiguration(name = "withDescription")
    PaymentTarget map(PaymentSource source);
}
