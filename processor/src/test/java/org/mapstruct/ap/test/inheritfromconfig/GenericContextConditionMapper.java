/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import org.mapstruct.Condition;
import org.mapstruct.Context;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.SourcePropertyName;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@Mapper(config = GenericContextConditionMapper.Config.class)
public interface GenericContextConditionMapper {

    interface PropertyCheck<N> {
        @Condition
        boolean isPresent(String value, @SourcePropertyName N name);
    }

    interface PaymentCheck extends PropertyCheck<String> {
    }

    @MapperConfig
    interface Parent<A extends PropertyCheck<String>, B extends PropertyCheck<String>> {
        @Mapping(target = "paymentId", source = "id")
        PaymentTarget template(PaymentSource source, @Context A first, @Context B second);
    }

    @MapperConfig(config = Parent.class)
    interface Config extends Parent<PropertyCheck<String>, PaymentCheck> {
    }

    @InheritConfiguration(name = "template")
    PaymentTarget map(PaymentSource source);

    @MapperConfig
    interface SingleContextParent<S extends PaymentSource, C extends PropertyCheck<String>> {
        @Mapping(target = "paymentId", source = "id")
        PaymentTarget template(S source, @Context C check);
    }

    @MapperConfig(config = SingleContextParent.class)
    interface SingleContextConfig extends SingleContextParent<DetailedSource, PropertyCheck<String>> {
        @Override
        @Mapping(target = "paymentId", constant = "specialized")
        PaymentTarget template(DetailedSource source, @Context PropertyCheck<String> check);
    }

    @Mapper(config = SingleContextConfig.class,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
    interface SingleContextMapper {
        PaymentTarget map(DetailedSource source);

        @InheritConfiguration(name = "template")
        PaymentTarget named(DetailedSource source);
    }
}
