/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedTarget;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@Mapper(config = GenericLocaleMapper.Config.class,
    mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
public interface GenericLocaleMapper {

    @SuppressWarnings("VisibilityModifier")
    class Payment extends PaymentSource {
        public double amount;
    }

    @MapperConfig
    interface Parent<T extends PaymentTarget> {
        @Mapping(target = "description", source = "amount", numberFormat = "0.00", locale = " de-DE ")
        T template(Payment source);
    }

    @MapperConfig(config = Parent.class)
    interface Config extends Parent<DetailedTarget> {
    }

    DetailedTarget detailed(Payment source);

    PaymentTarget map(Payment source);
}
