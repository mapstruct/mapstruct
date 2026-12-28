/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.inheritfromconfig;

import java.time.ZoneId;
import java.util.Locale;

import org.mapstruct.Context;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.ap.test.inheritfromconfig.shared.DetailedSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@Mapper(config = GenericContextMapper.Config.class)
public interface GenericContextMapper {

    @MapperConfig
    interface Parent<S extends PaymentSource, C1, C2> {
        @InheritConfiguration(name = "base")
        @Mapping(target = "paymentId", source = "id")
        PaymentTarget template(S source, @Context C1 locale, @Context C2 zone);
    }

    @MapperConfig(config = Parent.class)
    interface Config extends Parent<DetailedSource, Locale, ZoneId> {
        @Mapping(target = "description", constant = "detail")
        PaymentTarget base(DetailedSource source);
    }

    @InheritConfiguration(name = "template")
    PaymentTarget map(DetailedSource source, @Context Locale locale, @Context ZoneId zone);

    @MapperConfig(config = Parent.class)
    interface OverridingConfig extends Parent<DetailedSource, Locale, ZoneId> {
        @Override
        @Mapping(target = "paymentId", constant = "specialized")
        PaymentTarget template(DetailedSource source, @Context Locale locale, @Context ZoneId zone);
    }

    @Mapper(config = OverridingConfig.class)
    interface OverridingMapper {
        @InheritConfiguration(name = "template")
        PaymentTarget map(DetailedSource source, @Context Locale locale, @Context ZoneId zone);
    }
}
