/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.test.mapperconfig;

import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MapperConfig;
import org.mapstruct.Mapping;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentRootConfig;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentSource;
import org.mapstruct.ap.test.mapperconfig.shared.PaymentTarget;

public class DirectConfigMappings {

    public interface FurtherPrototypes {
        @InheritConfiguration(name = "template")
        @Mapping(target = "description", constant = "detail")
        PaymentTarget detailed(PaymentSource source);
    }

    @MapperConfig
    public interface JavaChildConfig extends PaymentRootConfig, FurtherPrototypes {
    }

    @Mapper(config = PaymentRootConfig.class)
    public interface DirectMapper {
        @InheritConfiguration(name = "template")
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = JavaChildConfig.class)
    public interface JavaChildMapper {
        @InheritConfiguration(name = "detailed")
        PaymentTarget map(PaymentSource source);
    }

    @Mapper
    public interface PlainMapper {
        PaymentTarget map(PaymentSource source);
    }

    @Mapper(config = void.class)
    public interface VoidConfigMapper {
        PaymentTarget map(PaymentSource source);
    }

}
