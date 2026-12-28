/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.SubclassMapping;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedTarget;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@Mapper(config = GenericSubclassMapper.Config.class,
    mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
public interface GenericSubclassMapper {

    @MapperConfig
    interface Parent<S, T> {
        @SubclassMapping(source = DetailedSource.class, target = DetailedTarget.class)
        T template(S source);
    }

    @MapperConfig(config = Parent.class)
    interface Config extends Parent<PaymentSource, PaymentTarget> {
    }

    PaymentTarget map(PaymentSource source);
}
