/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class ErroneousMissingConfigMappings {

    @MapperConfig(config = MissingParentConfig.class)
    public interface Child {
    }

    @Mapper(config = Child.class)
    public interface MissingParentMapper {
        PaymentTarget map(PaymentSource source);
    }

}
