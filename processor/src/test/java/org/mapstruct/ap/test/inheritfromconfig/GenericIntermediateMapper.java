/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedTarget;
import org.mapstruct.ap.test.inheritfromconfig.shared.RootConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@Mapper(config = GenericIntermediateMapper.Config.class)
public interface GenericIntermediateMapper {

    @MapperConfig
    interface Parent<S, T> {
        @InheritConfiguration
        @Mapping(target = "description", constant = "detail")
        T withDescription(S source);
    }

    @MapperConfig(config = Parent.class)
    interface Config extends Parent<PaymentSource, PaymentTarget>, RootConfig {
    }

    @InheritConfiguration(name = "withDescription")
    DetailedTarget map(DetailedSource source);
}
