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
import org.mapstruct.MappingTarget;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

@Mapper(config = GenericContextMapper.Config.class)
public interface ErroneousContextMapper {
    @InheritConfiguration(name = "template")
    PaymentTarget map(PaymentSource source, @Context Locale locale, @Context ZoneId zone);

    @InheritConfiguration(name = "template")
    void update(PaymentSource source, @MappingTarget PaymentTarget target);
}
