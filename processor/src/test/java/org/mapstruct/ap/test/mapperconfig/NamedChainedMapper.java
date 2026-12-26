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

@Mapper(config = NamedChainedMapper.Child.class)
public interface NamedChainedMapper {

    PaymentTarget map(PaymentSource source);

    @MapperConfig(
        implementationName = "Configured<CLASS_NAME>",
        implementationPackage = "<PACKAGE_NAME>.generated"
    )
    interface Parent {
    }

    @MapperConfig(config = Parent.class)
    interface Child {
    }

}
